package io.xiaocwan.rockstream.filler;

import io.xiaocwan.rockstream.connection.SimpleConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SingleKeyFiller implements GroupFiller {
    private final String database;
    private final String tableName;
    private final String key;
    private final SimpleConnectionProvider connectionProvider;

    public SingleKeyFiller(String database, String tableName, String key, SimpleConnectionProvider connectionProvider) {
        this.database = database;
        this.tableName = tableName;
        this.key = key;
        this.connectionProvider = connectionProvider;
    }

    @Override
    public void doFill(Collection<Map<String, Object>> rows) throws SQLException {
        Set<String> unionColumns = getUnionColumns(rows);
        Map<Object, Map<String, Object>> rowsInDb = batchFindRowsInDb(getPkValues(rows), unionColumns);
        for (Map<String, Object> row : rows) {
            fillRow(row, rowsInDb.get(row.get(key)), unionColumns);
        }
    }

    private Set<String> getUnionColumns(Collection<Map<String, Object>> rows) {
        Set<String> unionColumns = new HashSet<>();
        for (Map<String, Object> row : rows) {
            unionColumns.addAll(row.keySet());
        }
        return unionColumns;
    }

    private List<Object> getPkValues(Collection<Map<String, Object>> rows) {
        List<Object> pkValues = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            pkValues.add(row.get(key));
        }
        return pkValues;
    }

    private void fillRow(Map<String, Object> row, Map<String, Object> fullColumnRow, Set<String> unionColumns) {
        for (String column : unionColumns) {
            if (!row.containsKey(column)) {
                row.put(column, fullColumnRow.get(column));
            }
        }
    }


    /**
     * 批量从数据库查询，每批最多500个key
     *
     * @param pkValues 要查询的主键值列表
     * @param unionColumns 需要查询的列集合
     * @return key到行数据的映射
     */
    private Map<Object, Map<String, Object>> batchFindRowsInDb(List<Object> pkValues, Set<String> unionColumns) throws SQLException {
        Map<Object, Map<String, Object>> result = new HashMap<>(pkValues.size());

        // 分批处理，每批最多500个key
        final int BATCH_SIZE = 500;
        for (int i = 0; i < pkValues.size(); i += BATCH_SIZE) {
            int endIndex = Math.min(i + BATCH_SIZE, pkValues.size());
            List<Object> batch = pkValues.subList(i, endIndex);
            Map<Object, Map<String, Object>> batchResults = findRowsInDb(batch, unionColumns);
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
    private Map<Object, Map<String, Object>> findRowsInDb(List<Object> pkValues,  Set<String> unionColumns) throws SQLException {
        Connection connection = connectionProvider.getConnection();
        String sql = "SELECT " + String.join(",", unionColumns) + " FROM " + database +"."+ tableName +
                " WHERE " + key + " IN (" + String.join(",", Collections.nCopies(pkValues.size(), "?")) + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < pkValues.size(); i++) {
                statement.setObject(i + 1, pkValues.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                Map<Object, Map<String, Object>> rows = new HashMap<>(pkValues.size());
                while (resultSet.next()) {
                    Map<String, Object> row = new HashMap<>(unionColumns.size());
                    for (String column : unionColumns) {
                        row.put(column, resultSet.getObject(column));
                    }
                    rows.put(row.get(key), row);
                }
                return rows;
            }
        }
    }
}
