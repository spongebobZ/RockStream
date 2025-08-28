package io.xiaocwan.rockstream.output;

import java.util.HashMap;
import java.util.Map;

public class StreamLoadHeaderBuilder {
    private final Map<String, String> headers;

    private StreamLoadHeaderBuilder() {
        this.headers = new HashMap<>();
    }

    public static StreamLoadHeaderBuilder builder() {
        return new StreamLoadHeaderBuilder();
    }

    public StreamLoadHeaderBuilder setBatchOutput() {
        this.headers.put(StreamLoadHeader.STRIP_OUTER_ARRAY, "true");
        return this;
    }

    public StreamLoadHeaderBuilder setTimezone(String zoneId) {
        this.headers.put(StreamLoadHeader.TIMEZONE, zoneId);
        return this;
    }

    public StreamLoadHeaderBuilder setColumns(String columnsExpression) {
        this.headers.put(StreamLoadHeader.COLUMNS, columnsExpression);
        return this;
    }

    public StreamLoadHeaderBuilder setPartialUpdate() {
        this.headers.put(StreamLoadHeader.PARTIAL_UPDATE, "true");
        return this;
    }


    public StreamLoadHeaderBuilder setIgnoreSize() {
        this.headers.put(StreamLoadHeader.IGNORE_SIZE, "true");
        return this;
    }

    public Map<String, String> build() {
        return new HashMap<>(headers); // 防止外部修改内部状态
    }
}
