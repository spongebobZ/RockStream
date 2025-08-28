import io.xiaocwan.rockstream.writer.MixWriter;

import java.sql.SQLException;
import java.util.*;

public class MixWriterTest {
    public static void main(String[] args) throws SQLException {
        MixWriter mixWriter = MixWriter.builder()
                .db("db")
                .table("table")
                .feHost("10.0.0.1")
                .jdbcPort(9030)
                .loadPort(8030)
                .username("root")
                .password("password")
                .zoneId("UTC")
                .enableCache(true)
                .cacheTtl(60)
                .primaryKeys(new HashSet<>(Collections.singletonList("id")))
                .build();

        List<Map<String, Object>> rows = new ArrayList<>();

        Map<String, Object> row1 = new HashMap<>();
        row1.put("id", 1);
        row1.put("subject", "history");
        rows.add(row1);

        Map<String, Object> row2 = new HashMap<>();
        row2.put("id", 2);
        row2.put("score", "81");
        rows.add(row2);

        Map<String, Object> row3 = new HashMap<>();
        row3.put("id", 3);
        row3.put("ts", 130);
        rows.add(row3);

        Map<String, Object> row4 = new HashMap<>();
        row4.put("id", 4);
        row4.put("ts", 140);
        rows.add(row4);

        mixWriter.invoke( rows);
    }

}
