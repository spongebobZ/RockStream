package io.xiaocwan.rockstream.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class JsonUtil {
    /**
     * 获取支持Java8时间类型的ObjectMapper
     *
     * @param zoneId 涉及到starrocks表中日期字段的时区
     * @return
     */
    public static ObjectMapper getJavaTimeSupportedMapper(String zoneId) {
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        DateTimeFormatter datetimeformatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.of(zoneId));
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(datetimeformatter));
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.of(zoneId));
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
        ObjectMapper jsonMapper = new ObjectMapper();
        jsonMapper.registerModule(javaTimeModule);
        return jsonMapper;
    }
}
