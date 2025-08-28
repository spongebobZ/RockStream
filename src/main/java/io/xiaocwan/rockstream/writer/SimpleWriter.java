package io.xiaocwan.rockstream.writer;


import io.xiaocwan.rockstream.output.StarRocksOutputFormat;
import io.xiaocwan.rockstream.output.StarRocksPipeOutputFormat;
import io.xiaocwan.rockstream.output.StreamLoadHeaderBuilder;

import java.util.Collection;
import java.util.Map;

/**
 * author: xiaocwan
 */
public class SimpleWriter {
    private final StarRocksOutputFormat outputFormat;
    private final String db;
    private final String table;

    /**
     * 把一批数据直接写入StarRocks，主键相同时将替换表中原数据行
     *
     * @param feHost   FE节点地址
     * @param loadPort LOAD端口
     * @param username 用户名
     * @param password 密码
     * @param zoneId   时区
     */
    private SimpleWriter(Builder builder) {
        StreamLoadHeaderBuilder streamLoadHeaderBuilder = StreamLoadHeaderBuilder.builder()
                .setBatchOutput()
                .setTimezone(builder().zoneId)
                .setIgnoreSize();
        if (builder.columnExpression != null && !builder.columnExpression.trim().isEmpty()) {
            streamLoadHeaderBuilder.setColumns(builder.columnExpression);
        }
        this.outputFormat = new StarRocksPipeOutputFormat(builder.feHost, builder.loadPort, builder.username, builder.password,
                streamLoadHeaderBuilder.build(), builder.zoneId);
        this.db = builder.db;
        this.table = builder.table;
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
        /** 列表达式，多个表达式用英文逗号分隔，如：update_time=unix_timestamp()*1000 */
        private String columnExpression;

        public SimpleWriter build() {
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
            return new SimpleWriter(this);
        }
    }

    /**
     *
     * @param rows  数据行，可以为Map列表，也可以为对象列表，对象要求可通过objectMapper转换成json string
     */
    public void invoke(Collection<?> rows) {
        outputFormat.write(db, table, rows);
    }
}
