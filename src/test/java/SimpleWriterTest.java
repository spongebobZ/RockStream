import io.xiaocwan.rockstream.writer.SimpleWriter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimpleWriterTest {
    public static void main(String[] args) {
        SimpleWriter simpleWriter = SimpleWriter.builder()
                .db("beidou_8035")
                .table("test_sl")
                .feHost("10.0.0.4")
                .loadPort(8030)
                .username("root")
                .password("password")
                .build();

        Map<String, Object> row1 = new HashMap<>();
        row1.put("id", 10);
        row1.put("subject", "history");

        Map<String, Object> row2 = new HashMap<>();
        row2.put("id", 11);
        row2.put("subject", "sport");

        Map<String, Map<String, Object>> rows = new HashMap<>();
        rows.put("1", row1);
        rows.put("2", row2);

        simpleWriter.invoke(rows.values());
    }
}
