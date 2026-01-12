package com.example.support.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * API 표준 응답 래퍼 클래스.
 * <p>
 * 모든 API 응답을 일관된 형식으로 제공하기 위한 공통 응답 객체입니다.
 * 성공/실패 여부, 메시지, 데이터, 타임스탬프를 포함합니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * // 성공 응답
 * ApiResponse.success(data);
 * ApiResponse.success(data, "조회 성공");
 *
 * // 실패 응답
 * ApiResponse.error("에러 메시지");
 * ApiResponse.error("에러 메시지", "E001");
 * }
 * </pre>
 *
 * @param <T> 응답 데이터 타입
 */
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** 성공 여부 */
    private boolean success;

    /** 응답 메시지 */
    private String message;

    /** 에러 코드 (실패 시에만 포함) */
    private String errorCode;

    /** 응답 데이터 */
    private T data;

    /** 응답 시간 */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // =========================================================================
    // 성공 응답 팩토리 메서드
    // =========================================================================

    /**
     * 데이터 없는 성공 응답을 생성합니다.
     *
     * @param <T> 응답 데이터 타입
     * @return 성공 응답 객체
     */
    public static <T> ApiResponse<T> success() {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Success")
                .build();
    }

    /**
     * 데이터를 포함한 성공 응답을 생성합니다.
     *
     * @param data 응답 데이터
     * @param <T>  응답 데이터 타입
     * @return 성공 응답 객체
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Success")
                .data(data)
                .build();
    }

    /**
     * 데이터와 메시지를 포함한 성공 응답을 생성합니다.
     *
     * @param data    응답 데이터
     * @param message 응답 메시지
     * @param <T>     응답 데이터 타입
     * @return 성공 응답 객체
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    // =========================================================================
    // 실패 응답 팩토리 메서드
    // =========================================================================

    /**
     * 에러 응답을 생성합니다.
     *
     * @param message 에러 메시지
     * @param <T>     응답 데이터 타입
     * @return 에러 응답 객체
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }

    /**
     * 에러 코드와 메시지를 포함한 에러 응답을 생성합니다.
     *
     * @param message   에러 메시지
     * @param errorCode 에러 코드
     * @param <T>       응답 데이터 타입
     * @return 에러 응답 객체
     */
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }
}
