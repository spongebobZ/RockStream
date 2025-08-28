package io.xiaocwan.rockstream.output;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.xiaocwan.rockstream.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.ParseException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.EntityTemplate;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultRedirectStrategy;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
public class StarRocksPipeOutputFormat implements StarRocksOutputFormat, Serializable {
    private final HttpClientBuilder httpClientBuilder;
    private final Header[] headers;
    private final String streamLoadUrlPrefix;
    private final ObjectMapper jsonMapper;
    private String lastFailedMsg;

    public StarRocksPipeOutputFormat(String feHost, int loadPort, String username, String password, Map<String, String> headers,
                                     String zoneId) {
        this.streamLoadUrlPrefix = String.format("http://%s:%d/api/", feHost, loadPort);
        this.headers = new BasicHeader[3 + headers.size()];
        this.headers[0] = new BasicHeader(StreamLoadHeader.EXPECT, "100-continue");
        this.headers[1] = new BasicHeader(StreamLoadHeader.FORMAT, "json");
        this.headers[2] = new BasicHeader(StreamLoadHeader.AUTHORIZATION, basicAuthHeader(username, password));
        int headerIndex = 3;
        for (Map.Entry<String, String> entry: headers.entrySet()) {
            this.headers[headerIndex++] = new BasicHeader(entry.getKey(), entry.getValue());
        }
        RequestConfig rc = RequestConfig.custom()
                .setConnectTimeout(10_000)
                .setConnectionRequestTimeout(10_000)
                .setSocketTimeout(3_600_000)
                .build();
        this.httpClientBuilder = HttpClients
                .custom()
                .setDefaultRequestConfig(rc)
                .setRedirectStrategy(new DefaultRedirectStrategy() {
                    @Override
                    protected boolean isRedirectable(String method) {
                        return true;
                    }
                });

        this.jsonMapper = JsonUtil.getJavaTimeSupportedMapper(zoneId);
    }

    @Override
    public void write(String db, String table, String rows) {

    }

    @Override
    public void write(String db, String table, Object record) {
        int i = 3;
        try {
            write(db, table, record, i);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void write(String db, String table, Object record, int i) throws IOException {
        if (i < 0) {
            exitExceptionally(String.format("Stream load into table %s.%s failed time exceeded limit times, " +
                    "exit etl app now. reason: %s", db, table, lastFailedMsg));
        }
        String fullLoadUrl = streamLoadUrlPrefix + db + "/" + table + "/_stream_load";
        HttpPut httpPut = new HttpPut(fullLoadUrl);
        httpPut.setHeaders(headers);

        EntityTemplate entity = new EntityTemplate(out -> {
            OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
            JsonGenerator g = jsonMapper.getFactory().createGenerator(writer);
            jsonMapper.writeValue(g, record);
            g.flush();
            writer.flush();
        });
        entity.setChunked(true);
        entity.setContentType(ContentType.APPLICATION_JSON.toString());
        httpPut.setEntity(entity);

        long start = System.currentTimeMillis();
        try (CloseableHttpClient httpClient = httpClientBuilder.build()) {
            try (CloseableHttpResponse response = httpClient.execute(httpPut)) {
                String loadResult = response.getEntity() != null ? EntityUtils.toString(response.getEntity()) : "";
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    exitExceptionally(String.format("Stream load into table %s failed, statusCode=%d load result=%s",
                            table, statusCode, loadResult));
                }
                String status = jsonMapper.readTree(loadResult).get("Status").asText();
                if (!"Success".equals(status)) {
                    exitExceptionally(String.format("Stream load into table %s failed, statusCode=%d load result=%s",
                            table, statusCode, loadResult));
                }
                long end = System.currentTimeMillis();
                long cost = end - start;
                log.info("stream-load to {}.{} success, cost {} ms, response: {}", db, table, cost, loadResult);
            } catch (ParseException e) {
                exitExceptionally(String.format("parse record `%s` to json string failed! %s", record, e.getMessage()));
            }
        } catch (IOException e) {
            log.error("failed to execute http request: ", e);
            lastFailedMsg = e.getMessage();
            write(db, table, record, i - 1);
        }
    }

    public void close() {
    }

    private void exitExceptionally(String msg) {
        throw new RuntimeException(msg);
    }
}
