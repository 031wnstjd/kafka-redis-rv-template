package com.example.support.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * JSON 직렬화/역직렬화 유틸리티 클래스.
 * <p>
 * Jackson ObjectMapper를 사용하여 객체와 JSON 문자열 간의 변환을 수행합니다.
 * 스레드 안전한 싱글톤 ObjectMapper를 사용합니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * // 객체 -> JSON
 * String json = JsonUtils.toJson(myObject);
 *
 * // JSON -> 객체
 * MyClass obj = JsonUtils.fromJson(json, MyClass.class);
 *
 * // JSON -> 제네릭 타입
 * List<MyClass> list = JsonUtils.fromJson(json, new TypeReference<List<MyClass>>() {});
 * }
 * </pre>
 */
@Slf4j
public final class JsonUtils {

    /** 공유 ObjectMapper 인스턴스 */
    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private JsonUtils() {
        // 유틸리티 클래스 인스턴스화 방지
    }

    /**
     * ObjectMapper를 생성하고 설정합니다.
     *
     * @return 설정된 ObjectMapper
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Java 8 날짜/시간 지원
        mapper.registerModule(new JavaTimeModule());

        // 날짜를 ISO-8601 형식으로 직렬화
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 알 수 없는 속성 무시
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        return mapper;
    }

    /**
     * 공유 ObjectMapper 인스턴스를 반환합니다.
     *
     * @return ObjectMapper 인스턴스
     */
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    /**
     * 객체를 JSON 문자열로 변환합니다.
     *
     * @param object 변환할 객체
     * @return JSON 문자열, 변환 실패 시 빈 문자열
     */
    public static String toJson(Object object) {
        if (object == null) {
            return "";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to JSON", e);
            return "";
        }
    }

    /**
     * 객체를 들여쓰기된 JSON 문자열로 변환합니다.
     *
     * @param object 변환할 객체
     * @return 들여쓰기된 JSON 문자열
     */
    public static String toPrettyJson(Object object) {
        if (object == null) {
            return "";
        }
        try {
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to pretty JSON", e);
            return "";
        }
    }

    /**
     * JSON 문자열을 객체로 변환합니다.
     *
     * @param json  JSON 문자열
     * @param clazz 대상 클래스
     * @param <T>   대상 타입
     * @return 변환된 객체, 변환 실패 시 null
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to object", e);
            return null;
        }
    }

    /**
     * JSON 문자열을 제네릭 타입 객체로 변환합니다.
     *
     * @param json          JSON 문자열
     * @param typeReference 타입 참조
     * @param <T>           대상 타입
     * @return 변환된 객체, 변환 실패 시 null
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to object", e);
            return null;
        }
    }

    /**
     * JSON 문자열을 Optional로 감싼 객체로 변환합니다.
     *
     * @param json  JSON 문자열
     * @param clazz 대상 클래스
     * @param <T>   대상 타입
     * @return Optional로 감싼 객체
     */
    public static <T> Optional<T> fromJsonOptional(String json, Class<T> clazz) {
        return Optional.ofNullable(fromJson(json, clazz));
    }
}
