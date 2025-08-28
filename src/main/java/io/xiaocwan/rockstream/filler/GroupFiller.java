package io.xiaocwan.rockstream.filler;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

public interface GroupFiller {
    void doFill(Collection<Map<String, Object>> rows) throws SQLException;
}
