package io.xiaocwan.rockstream.output;

//import org.apache.hc.client5.http.utils.Base64;

import org.apache.commons.codec.binary.Base64;

import java.nio.charset.StandardCharsets;

public interface StarRocksOutputFormat {
    void write(String db, String table, String rows);
    void write(String db, String table, Object rows);

    default String basicAuthHeader(String username, String password) {
        final String tobeEncode = username + ":" + password;
        byte[] encoded = Base64.encodeBase64(tobeEncode.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encoded);
    }

    void close();
}
