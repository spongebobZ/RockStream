package io.xiaocwan.rockstream.writer;


import io.xiaocwan.rockstream.output.StarRocksOutputFormat;
import io.xiaocwan.rockstream.output.StarRocksPipeOutputFormat;
import io.xiaocwan.rockstream.output.StreamLoadHeaderBuilder;

import java.util.Collection;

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
     * @param feHost FE节点地址
     * @param loadPort LOAD端口
     * @param username 用户名
     * @param password 密码
     * @param zoneId 时区
     */
    public SimpleWriter(String db, String table, String feHost, int loadPort, String username, String password, String zoneId) {
        this.outputFormat = new StarRocksPipeOutputFormat(feHost, loadPort, username, password,
                StreamLoadHeaderBuilder.builder()
                        .setBatchOutput()
                        .setTimezone(zoneId)
                        .setIgnoreSize()
                        .build(), zoneId);
        this.db = db;
        this.table = table;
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
