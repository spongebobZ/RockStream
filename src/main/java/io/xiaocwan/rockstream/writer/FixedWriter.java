package io.xiaocwan.rockstream.writer;


import io.xiaocwan.rockstream.output.StarRocksOutputFormat;
import io.xiaocwan.rockstream.output.StarRocksPipeOutputFormat;
import io.xiaocwan.rockstream.output.StreamLoadHeaderBuilder;

import java.util.Collection;
import java.util.Set;

/**
 * author: xiaocwan
 */
public class FixedWriter {
    private final StarRocksOutputFormat outputFormat;
    private final String db;
    private final String table;

    /**
     * 把一批数据按主键更新StarRocks表中partialColumns字段，要求主键列表需要配置在partialColumns中，如按主键id更新name属性时，partialColumns为{id,name}
     *
     * @param feHost FE节点地址
     * @param loadPort LOAD端口
     * @param username 用户名
     * @param password 密码
     * @param zoneId 时区
     */
    private FixedWriter(Builder builder) {
        this.db = builder.db;
        this.table = builder.table;
        String finalColumnExpression = String.join(",", builder.partialColumns);
        if (builder.columnExpression != null && !builder.columnExpression.trim().isEmpty()) {
            finalColumnExpression = finalColumnExpression + "," + builder.columnExpression;
        }
        this.outputFormat = new StarRocksPipeOutputFormat(builder.feHost, builder.loadPort, builder.username, builder.password,
                StreamLoadHeaderBuilder.builder()
                        .setBatchOutput()
                        .setTimezone(builder.zoneId)
                        .setIgnoreSize()
                        .setPartialUpdate()
                        .setColumns(finalColumnExpression)
                        .build(), builder.zoneId);
    }

    public static Builder builder() {
        return new Builder();
    }

    @lombok.Setter
    @lombok.experimental.Accessors(fluent = true, chain = true)
    public static class Builder {
        private String db;
        private String table;
        private String feHost;
        /** 默认端口  */
        private int loadPort = 8030;
        private String username;
        private String password;
        private String zoneId = "Asia/Shanghai";
        private Set<String> partialColumns;
        /** 列表达式，多个表达式用英文逗号分隔，如：update_time=unix_timestamp()*1000 */
        private String columnExpression;

        public FixedWriter build() {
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
            if (db == null || db.trim().isEmpty()) {
                throw new IllegalArgumentException("数据库名不能为空");
            }
            if (table == null || table.trim().isEmpty()) {
                throw new IllegalArgumentException("表名不能为空");
            }
            if (partialColumns == null || partialColumns.isEmpty()) {
                throw new IllegalArgumentException("参与更新的字段不能为空");
            }
            return new FixedWriter(this);
        }
    }

    /**
     *
     * @param db 数据库
     * @param table 表
     * @param rows 数据行，可以为Map列表，也可以为对象列表，对象要求可通过objectMapper转换成json string
     */
    public void invoke(Collection<Object> rows) {
        outputFormat.write(db, table, rows);
    }
}
