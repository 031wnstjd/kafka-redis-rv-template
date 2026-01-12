package com.example.support.exception;

import lombok.Getter;

/**
 * 비즈니스 예외 기본 클래스.
 * <p>
 * 애플리케이션에서 발생하는 비즈니스 로직 관련 예외의 기본 클래스입니다.
 * 에러 코드와 메시지를 포함하며, 전역 예외 처리기에서 일관된 방식으로 처리됩니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * throw new BusinessException("E001", "사용자를 찾을 수 없습니다.");
 * }
 * </pre>
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 에러 코드 */
    private final String errorCode;

    /**
     * 에러 코드와 메시지로 예외를 생성합니다.
     *
     * @param errorCode 에러 코드
     * @param message   에러 메시지
     */
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * 에러 코드, 메시지, 원인 예외로 예외를 생성합니다.
     *
     * @param errorCode 에러 코드
     * @param message   에러 메시지
     * @param cause     원인 예외
     */
    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
