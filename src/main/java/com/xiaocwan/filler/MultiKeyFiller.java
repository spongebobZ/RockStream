package com.xiaocwan.filler;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.xiaocwan.connection.SimpleConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class MultiKeyFiller implements GroupFiller {
    private final String database;
    private final String tableName;
    private final Set<String> keys;
    private final SimpleConnectionProvider connectionProvider;

    public MultiKeyFiller(String database, String tableName, Set<String> keys, SimpleConnectionProvider connectionProvider) {
        this.database = database;
        this.tableName = tableName;
        this.keys = keys;
        this.connectionProvider = connectionProvider;
    }

    @Override
    public void doFill(Collection<Map<String, Object>> rows) throws SQLException {
        Set<String> unionColumns = getUnionColumns(rows);
        List<List<Object>> allPkValues = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            List<Object> pkValues = getPkObjectValues(row);
            allPkValues.add(pkValues);
        }
        Map<String, Map<String, Object>> rowsInDb = batchFindRowsInDb(allPkValues, unionColumns);
        for (Map<String, Object> row : rows) {
            fillRow(row, rowsInDb.get(getPkValues(row)), unionColumns);
        }
    }

    private Set<String> getUnionColumns(Collection<Map<String, Object>> rows) {
        Set<String> unionColumns = new HashSet<>();
        for (Map<String, Object> row : rows) {
            unionColumns.addAll(row.keySet());
        }
        return unionColumns;
    }

    private void fillRow(Map<String, Object> row, Map<String, Object> fullColumnRow, Set<String> unionColumns) {
        for (String column : unionColumns) {
            if (!row.containsKey(column)) {
                row.put(column, fullColumnRow.get(column));
            }
        }
    }

    private List<Object> getPkObjectValues(Map<String, Object> row) {
        List<Object> pkValues = new ArrayList<>(keys.size());
        for (String key : keys) {
            pkValues.add(row.get(key));
        }
        return pkValues;
    }

    private String getPkValues(Map<String, Object> row) {
        List<Object> pkValues = new ArrayList<>(keys.size());
        for (String key : keys) {
            pkValues.add(row.get(key));
        }
        return concatPkValues(pkValues);
    }

    private String concatPkValues(List<Object> pkValues) {
        StringJoiner joiner = new StringJoiner("^");
        for (Object value : pkValues) {
            joiner.add(value.toString());
        }
        return joiner.toString();
    }

    /**
     * 批量从数据库查询，每批最多500个key
     *
     * @param pkValues     要查询的主键值列表
     * @param unionColumns 需要查询的列集合
     * @return key到行数据的映射
     */
    private Map<String, Map<String, Object>> batchFindRowsInDb(List<List<Object>> pkValues, Set<String> unionColumns) throws SQLException {
        Map<String, Map<String, Object>> result = new HashMap<>(pkValues.size());

        // 分批处理，每批最多500个key
        final int BATCH_SIZE = 500;
        for (int i = 0; i < pkValues.size(); i += BATCH_SIZE) {
            int endIndex = Math.min(i + BATCH_SIZE, pkValues.size());
            List<List<Object>> batch = pkValues.subList(i, endIndex);
            Map<String, Map<String, Object>> batchResults = findRowsInDb(batch, unionColumns);
            result.putAll(batchResults);
        }

        return result;
    }

    /**
     * 从数据库查询一批key对应的行
     *
     * @param pkValues
     * @return
     */
    private Map<String, Map<String, Object>> findRowsInDb(List<List<Object>> pkValues, Set<String> unionColumns) throws SQLException {
        StringJoiner whereClause = new StringJoiner(" OR ");
        StringJoiner andClause = new StringJoiner(" AND ", "(", ")");
        for (String key : keys) {
            andClause.add(key + " = ?");
        }
        String andClauseString = andClause.toString();
        for (List<Object> ignored : pkValues) {
            whereClause.add(andClauseString);
        }
        Connection connection = connectionProvider.getConnection();
        String sql = "SELECT " + String.join(",", unionColumns) + " FROM " + database + "." + tableName +
                " WHERE " + whereClause;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            for (List<Object> subPkValues : pkValues) {
                for (Object pkValue : subPkValues) {
                    statement.setObject(i++, pkValue);
                }
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                Map<String, Map<String, Object>> rows = new HashMap<>(pkValues.size());
                while (resultSet.next()) {
                    Map<String, Object> row = new HashMap<>(unionColumns.size());
                    for (String column : unionColumns) {
                        row.put(column, resultSet.getObject(column));
                    }
                    rows.put(getPkValues(row), row);
                }
                return rows;
            }
        }
    }
}
