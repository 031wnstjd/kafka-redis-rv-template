package com.example.rv.publisher;

import com.example.rv.connection.RvConnectionManager;
import com.example.support.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * TIBCO RV 메시지 퍼블리셔 추상 기본 클래스.
 * <p>
 * 재사용 가능한 RV 메시지 발행 기능을 제공합니다.
 * 이 클래스를 상속받아 도메인별 퍼블리셔를 구현할 수 있습니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Component
 * public class OrderRvPublisher extends AbstractRvPublisher {
 *
 *     public OrderRvPublisher(RvConnectionManager connectionManager) {
 *         super(connectionManager);
 *     }
 *
 *     public void publishOrderCreated(OrderEvent event) {
 *         publish("ORDER.CREATED", event);
 *     }
 * }
 * }
 * </pre>
 *
 * <p>
 * <b>Note:</b> 실제 사용 시 TIBCO RV JAR가 필요합니다.
 * </p>
 */
@Slf4j
public abstract class AbstractRvPublisher {

    protected final RvConnectionManager connectionManager;

    protected AbstractRvPublisher(RvConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * 지정된 Subject로 메시지를 발행합니다.
     *
     * @param subject Subject 이름
     * @param message 메시지 객체 (JSON으로 변환됨)
     */
    public void publish(String subject, Object message) {
        if (!connectionManager.isConnected()) {
            throw new IllegalStateException("RV connection not established");
        }

        String jsonMessage = JsonUtils.toJson(message);
        log.debug("Publishing RV message: subject={}, message={}", subject, jsonMessage);

        try {
            // ================================================================
            // 실제 TIBCO RV 메시지 발행 코드 (JAR 필요)
            // ================================================================
            // TibrvMsg msg = new TibrvMsg();
            // msg.setSendSubject(subject);
            // msg.add("data", jsonMessage);
            // connectionManager.getTransport().send(msg);

            // Placeholder 로깅
            log.info("RV message published: subject={} (placeholder mode)", subject);
            onPublishSuccess(subject, message);

        } catch (Exception e) {
            log.error("Failed to publish RV message: subject={}", subject, e);
            onPublishFailure(subject, message, e);
            throw new RuntimeException("RV publish failed", e);
        }
    }

    /**
     * 문자열 메시지를 직접 발행합니다.
     *
     * @param subject Subject 이름
     * @param message 메시지 문자열
     */
    public void publishRaw(String subject, String message) {
        if (!connectionManager.isConnected()) {
            throw new IllegalStateException("RV connection not established");
        }

        log.debug("Publishing raw RV message: subject={}", subject);

        try {
            // ================================================================
            // 실제 TIBCO RV 메시지 발행 코드 (JAR 필요)
            // ================================================================
            // TibrvMsg msg = new TibrvMsg();
            // msg.setSendSubject(subject);
            // msg.add("data", message);
            // connectionManager.getTransport().send(msg);

            log.info("Raw RV message published: subject={} (placeholder mode)", subject);
            onPublishSuccess(subject, message);

        } catch (Exception e) {
            log.error("Failed to publish raw RV message: subject={}", subject, e);
            onPublishFailure(subject, message, e);
            throw new RuntimeException("RV publish failed", e);
        }
    }

    /**
     * 필드를 포함한 메시지를 발행합니다.
     *
     * @param subject    Subject 이름
     * @param fieldName  필드 이름
     * @param fieldValue 필드 값
     */
    public void publishWithField(String subject, String fieldName, Object fieldValue) {
        if (!connectionManager.isConnected()) {
            throw new IllegalStateException("RV connection not established");
        }

        log.debug("Publishing RV message with field: subject={}, field={}", subject, fieldName);

        try {
            // ================================================================
            // 실제 TIBCO RV 메시지 발행 코드 (JAR 필요)
            // ================================================================
            // TibrvMsg msg = new TibrvMsg();
            // msg.setSendSubject(subject);
            // msg.add(fieldName, fieldValue);
            // connectionManager.getTransport().send(msg);

            log.info("RV message with field published: subject={}, field={} (placeholder mode)",
                    subject, fieldName);

        } catch (Exception e) {
            log.error("Failed to publish RV message with field: subject={}", subject, e);
            throw new RuntimeException("RV publish failed", e);
        }
    }

    /**
     * 메시지 발행 성공 시 호출되는 콜백 메서드.
     *
     * @param subject Subject 이름
     * @param message 발행된 메시지
     */
    protected void onPublishSuccess(String subject, Object message) {
        // 기본 구현: 아무 작업도 하지 않음
        // 하위 클래스에서 필요시 재정의
    }

    /**
     * 메시지 발행 실패 시 호출되는 콜백 메서드.
     *
     * @param subject Subject 이름
     * @param message 발행 시도한 메시지
     * @param e       발생한 예외
     */
    protected void onPublishFailure(String subject, Object message, Exception e) {
        // 기본 구현: 로깅만 수행
        // 하위 클래스에서 필요시 재정의 (재시도, DLQ 등)
    }
}
