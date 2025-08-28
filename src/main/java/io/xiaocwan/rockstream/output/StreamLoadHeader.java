package io.xiaocwan.rockstream.output;

/**
 * starrocks streamload http headers
 */
public final class StreamLoadHeader {
    public static final String EXPECT = "Expect"; // 固定
    public static final String AUTHORIZATION = "Authorization"; // 固定
    public static final String FORMAT = "format"; // 固定
    public static final String STRIP_OUTER_ARRAY = "strip_outer_array"; // 批量写入时，声明为true，默认false
    public static final String TIMEZONE = "timezone"; // 利用columns中的时间函数生成字段值时，可通过timezone来指定对应时区
    public static final String COLUMNS = "columns"; // 1. 指定某些字段的计算表达式 2. 部分更新时指定需要参与更新的字段
    public static final String PARTIAL_UPDATE = "partial_update"; // 需要部分更新时，声明为true，并配合columns header使用，默认为false
    public static final String IGNORE_SIZE = "ignore_json_size"; // 声明时，将不校验json大小
}
