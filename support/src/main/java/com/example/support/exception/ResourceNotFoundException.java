package com.example.support.exception;

/**
 * 리소스를 찾을 수 없을 때 발생하는 예외.
 * <p>
 * 데이터베이스나 외부 시스템에서 요청한 리소스가 존재하지 않을 때 사용합니다.
 * HTTP 404 상태 코드와 매핑됩니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * throw new ResourceNotFoundException("USER_NOT_FOUND", "사용자를 찾을 수 없습니다: " + userId);
 * }
 * </pre>
 */
public class ResourceNotFoundException extends BusinessException {

    /**
     * 에러 코드와 메시지로 예외를 생성합니다.
     *
     * @param errorCode 에러 코드
     * @param message   에러 메시지
     */
    public ResourceNotFoundException(String errorCode, String message) {
        super(errorCode, message);
    }
}
