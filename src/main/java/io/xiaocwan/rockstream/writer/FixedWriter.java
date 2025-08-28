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
    public FixedWriter( String db, String table, String feHost, int loadPort, String username, String password, String zoneId, Set<String> partialColumns) {
        this.db = db;
        this.table = table;
        this.outputFormat = new StarRocksPipeOutputFormat(feHost, loadPort, username, password,
                StreamLoadHeaderBuilder.builder()
                        .setBatchOutput()
                        .setTimezone(zoneId)
                        .setIgnoreSize()
                        .setPartialUpdate()
                        .setColumns(String.join(",", partialColumns))
                        .build(), zoneId);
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
