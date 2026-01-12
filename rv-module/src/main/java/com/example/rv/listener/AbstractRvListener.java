package com.example.rv.listener;

import com.example.rv.connection.RvConnectionManager;
import lombok.extern.slf4j.Slf4j;

/**
 * TIBCO RV 메시지 리스너 추상 기본 클래스.
 * <p>
 * 재사용 가능한 RV 메시지 수신 기능을 제공합니다.
 * 이 클래스를 상속받아 도메인별 리스너를 구현할 수 있습니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Component
 * public class OrderRvListener extends AbstractRvListener {
 *
 *     public OrderRvListener(RvConnectionManager connectionManager) {
 *         super(connectionManager);
 *     }
 *
 *     @Override
 *     protected String getSubject() {
 *         return "ORDER.EVENTS";
 *     }
 *
 *     @Override
 *     protected void handleMessage(String subject, String message) {
 *         // 주문 이벤트 처리
 *         OrderEvent event = parseMessage(message);
 *         orderService.processOrder(event);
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
public abstract class AbstractRvListener {

    protected final RvConnectionManager connectionManager;
    private boolean listening = false;

    // TIBCO RV 리스너 객체 (JAR 의존성 필요)
    // private TibrvListener listener;

    protected AbstractRvListener(RvConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * 구독할 Subject를 반환합니다.
     * <p>
     * 하위 클래스에서 구현해야 합니다.
     * </p>
     *
     * @return RV Subject 문자열
     */
    protected abstract String getSubject();

    /**
     * 수신된 메시지를 처리합니다.
     * <p>
     * 하위 클래스에서 구현해야 하는 핵심 비즈니스 로직입니다.
     * </p>
     *
     * @param subject 메시지 Subject
     * @param message 메시지 내용 (JSON 또는 문자열)
     */
    protected abstract void handleMessage(String subject, String message);

    /**
     * 메시지 구독을 시작합니다.
     *
     * <pre>
     * 실제 구현 예시 (TIBCO RV JAR 필요):
     * {@code
     * listener = new TibrvListener(
     *     connectionManager.getQueue(),
     *     new TibrvMsgCallback() {
     *         public void onMsg(TibrvListener listener, TibrvMsg msg) {
     *             handleRvMessage(msg);
     *         }
     *     },
     *     connectionManager.getTransport(),
     *     getSubject(),
     *     null
     * );
     * }
     * </pre>
     */
    public void startListening() {
        if (listening) {
            log.warn("Already listening to subject: {}", getSubject());
            return;
        }

        if (!connectionManager.isConnected()) {
            throw new IllegalStateException("RV connection not established");
        }

        log.info("Starting RV listener for subject: {}", getSubject());

        try {
            // ================================================================
            // 실제 TIBCO RV 리스너 등록 코드 (JAR 필요)
            // ================================================================
            // listener = new TibrvListener(
            //     connectionManager.getQueue(),
            //     this::onMessage,
            //     connectionManager.getTransport(),
            //     getSubject(),
            //     null
            // );

            this.listening = true;
            log.info("RV listener started for subject: {} (placeholder mode)", getSubject());

        } catch (Exception e) {
            log.error("Failed to start RV listener for subject: {}", getSubject(), e);
            throw new RuntimeException("RV listener start failed", e);
        }
    }

    /**
     * 메시지 구독을 중지합니다.
     */
    public void stopListening() {
        if (!listening) {
            return;
        }

        log.info("Stopping RV listener for subject: {}", getSubject());

        try {
            // ================================================================
            // 실제 TIBCO RV 리스너 중지 코드 (JAR 필요)
            // ================================================================
            // if (listener != null) {
            //     listener.destroy();
            // }

            this.listening = false;
            log.info("RV listener stopped for subject: {}", getSubject());

        } catch (Exception e) {
            log.error("Error stopping RV listener", e);
        }
    }

    /**
     * 메시지 처리 전 호출되는 훅 메서드.
     *
     * @param subject 메시지 Subject
     * @param message 메시지 내용
     */
    protected void beforeHandle(String subject, String message) {
        // 기본 구현: 아무 작업도 하지 않음
    }

    /**
     * 메시지 처리 후 호출되는 훅 메서드.
     *
     * @param subject 메시지 Subject
     * @param message 메시지 내용
     */
    protected void afterHandle(String subject, String message) {
        // 기본 구현: 아무 작업도 하지 않음
    }

    /**
     * 메시지 처리 중 에러 발생 시 호출되는 메서드.
     *
     * @param subject 메시지 Subject
     * @param message 메시지 내용
     * @param e       발생한 예외
     */
    protected void handleError(String subject, String message, Exception e) {
        log.error("Error handling RV message: subject={}", subject, e);
    }

    /**
     * 내부 메시지 처리 메서드.
     * <p>
     * 훅 메서드들과 함께 실제 메시지를 처리합니다.
     * </p>
     */
    protected void processMessage(String subject, String message) {
        log.debug("Received RV message: subject={}", subject);

        try {
            beforeHandle(subject, message);
            handleMessage(subject, message);
            afterHandle(subject, message);
            log.info("RV message processed: subject={}", subject);

        } catch (Exception e) {
            handleError(subject, message, e);
        }
    }

    /**
     * 리스닝 상태를 확인합니다.
     *
     * @return 리스닝 여부
     */
    public boolean isListening() {
        return listening;
    }
}
