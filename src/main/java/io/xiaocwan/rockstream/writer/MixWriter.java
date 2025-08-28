package io.xiaocwan.rockstream.writer;

import com.google.common.annotations.VisibleForTesting;
import io.xiaocwan.rockstream.connection.ConnectionConfig;
import io.xiaocwan.rockstream.connection.SimpleConnectionProvider;
import com.xiaocwan.filler.*;
import io.xiaocwan.filler.*;
import io.xiaocwan.rockstream.filler.*;
import io.xiaocwan.rockstream.output.StarRocksOutputFormat;
import io.xiaocwan.rockstream.output.StarRocksPipeOutputFormat;
import io.xiaocwan.rockstream.output.StreamLoadHeaderBuilder;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * author: xiaocwan
 */
public class MixWriter {
    private final String db;
    private final String table;
    private final String feHost;
    private final int loadPort;
    private final String username;
    private final String password;
    private final String zoneId;
    private final GroupDeliver groupDeliver;
    private final GroupFiller filler;

    private MixWriter(Builder builder) {
        this.db = builder.db;
        this.table = builder.table;
        this.feHost = builder.feHost;
        this.loadPort = builder.loadPort;
        this.username = builder.username;
        this.password = builder.password;
        this.zoneId = builder.zoneId;
        this.groupDeliver = new GroupDeliver(builder.sizeThreshold);
        SimpleConnectionProvider connectionProvider = createConnectionProvider(feHost, builder.jdbcPort, db, username, password);
        if (builder.enableCache && builder.primaryKeys.size() == 1) {
            this.filler = new SingleKeyCacheFiller(db, table, builder.primaryKeys.iterator().next(), builder.cacheTtl, connectionProvider);
        } else if (builder.enableCache) {
            this.filler = new MultiKeyCacheFiller(db, table, builder.primaryKeys, builder.cacheTtl, connectionProvider);
        } else if (builder.primaryKeys.size() == 1) {
            this.filler = new SingleKeyFiller(db, table, builder.primaryKeys.iterator().next(), connectionProvider);
        } else {
            this.filler = new MultiKeyFiller(db, table, builder.primaryKeys, connectionProvider);
        }
    }


    public void invoke(Collection<Map<String, Object>> rows) throws SQLException {
        groupDeliver.deliver(rows);
        List<Collection<Map<String, Object>>> sameGroups = groupDeliver.getSameGroups();
        writeSameGroup(sameGroups);
        Collection<Map<String, Object>> diffGroup = groupDeliver.getDiffGroup();
        writeDiffGroup(diffGroup);
    }

    @VisibleForTesting
    public List<Collection<Map<String, Object>>> testInvoke(Collection<Map<String, Object>> rows) throws SQLException {
        groupDeliver.deliver(rows);
        List<Collection<Map<String, Object>>> sameGroups = groupDeliver.getSameGroups();
        Collection<Map<String, Object>> diffGroup = groupDeliver.getDiffGroup();
        filler.doFill(diffGroup);
        sameGroups.add(diffGroup);
        return sameGroups;
    }

    /**
     * 适用于通过streamload在非固定更新字段的场景批量更新主键表数据
     *
     * @return Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }

    @lombok.Setter
    @lombok.experimental.Accessors(fluent = true, chain = true)
    public static class Builder {
        private String db;
        private String table;
        private Set<String> primaryKeys;
        private String feHost;
        // 默认端口
        private int loadPort = 8030;
        private int jdbcPort = 9030;
        private String username;
        private String password;
        private String zoneId;
        // 默认不启用缓存
        private boolean enableCache = false;
        // 默认缓存TTL为5分钟
        private int cacheTtl = 300;
        private float sizeThreshold = 0.02f;

        public MixWriter build() {
            // 参数验证
            if (feHost == null || feHost.trim().isEmpty()) {
                throw new IllegalArgumentException("FE主机地址不能为空");
            }
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }
            if (password == null) {
                throw new IllegalArgumentException("密码不能为null");
            }
            if (loadPort <= 0 || loadPort > 65535) {
                throw new IllegalArgumentException("加载端口必须在1-65535之间");
            }
            if (enableCache && cacheTtl <= 0) {
                throw new IllegalArgumentException("启用缓存时，cacheTtl必须大于0");
            }
            if (db == null || db.trim().isEmpty()) {
                throw new IllegalArgumentException("数据库名不能为空");
            }
            if (table == null || table.trim().isEmpty()) {
                throw new IllegalArgumentException("表名不能为空");
            }
            if (primaryKeys == null || primaryKeys.isEmpty()) {
                throw new IllegalArgumentException("主键集合不能为空");
            }

            return new MixWriter(this);
        }
    }

    /**
     * 把一批固定key的数据更新到主键表
     *
     */
    private void writeSameGroup(List<Collection<Map<String, Object>>> sameGroups) {
        for (Collection<Map<String, Object>> sameGroup : sameGroups) {
            writeGroup(sameGroup);
        }
    }

    /**
     * 把一批不固定key的数据更新到主键表
     *
     */
    private void writeDiffGroup(Collection<Map<String, Object>> diffGroup) throws SQLException {
        filler.doFill(diffGroup);
        writeGroup(diffGroup);
    }

    private void writeGroup(Collection<Map<String, Object>> group) {
        if (group.isEmpty()) {
            return;
        }
        Set<String> partialColumns = group.iterator().next().keySet();
        StarRocksOutputFormat outputFormat = new StarRocksPipeOutputFormat(feHost, loadPort, username, password,
                StreamLoadHeaderBuilder.builder()
                        .setBatchOutput()
                        .setTimezone(zoneId)
                        .setIgnoreSize()
                        .setPartialUpdate()
                        .setColumns(String.join(",", partialColumns))
                        .build(), zoneId);
        outputFormat.write(db, table, group);
    }

    private SimpleConnectionProvider createConnectionProvider(String host, int port, String database, String username, String password) {
        ConnectionConfig config = ConnectionConfig.builder()
                .host(host)
                .port(port)
                .database(database)
                .username(username)
                .password(password)
                .connectionTimeout(30000)
                .readTimeout(60000)
                .build();
        return new SimpleConnectionProvider(config);
    }
}
