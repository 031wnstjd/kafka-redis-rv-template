package com.example.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.Acknowledgment;

/**
 * Kafka Consumer 추상 기본 클래스.
 * <p>
 * 재사용 가능한 Kafka 메시지 소비 기능을 제공합니다.
 * 이 클래스를 상속받아 도메인별 Consumer를 구현할 수 있습니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Component
 * public class OrderKafkaConsumer extends AbstractKafkaConsumer<OrderEvent> {
 *
 *     @Override
 *     @KafkaListener(topics = "order-events", groupId = "order-service")
 *     public void listen(ConsumerRecord<String, OrderEvent> record, Acknowledgment ack) {
 *         processMessage(record, ack);
 *     }
 *
 *     @Override
 *     protected void handleMessage(String key, OrderEvent message) {
 *         // 주문 이벤트 처리 로직
 *         orderService.processOrder(message);
 *     }
 * }
 * }
 * </pre>
 *
 * @param <T> 메시지 페이로드 타입
 */
@Slf4j
public abstract class AbstractKafkaConsumer<T> {

    /**
     * 메시지를 수신하는 리스너 메서드.
     * <p>
     * 하위 클래스에서 @KafkaListener 어노테이션과 함께 구현해야 합니다.
     * </p>
     *
     * @param record 수신된 레코드
     * @param ack    Acknowledgment 객체
     */
    public abstract void listen(ConsumerRecord<String, T> record, Acknowledgment ack);

    /**
     * 수신된 메시지를 처리합니다.
     * <p>
     * listen() 메서드 내에서 호출하여 공통 처리 로직을 적용합니다.
     * </p>
     *
     * @param record 수신된 레코드
     * @param ack    Acknowledgment 객체
     */
    protected void processMessage(ConsumerRecord<String, T> record, Acknowledgment ack) {
        String key = record.key();
        T message = record.value();

        log.debug("Received message from topic: {}, partition: {}, offset: {}, key: {}",
                record.topic(), record.partition(), record.offset(), key);

        try {
            // 메시지 처리 전 훅
            beforeHandle(key, message);

            // 실제 메시지 처리
            handleMessage(key, message);

            // 성공적으로 처리 완료 시 acknowledge
            ack.acknowledge();

            // 메시지 처리 후 훅
            afterHandle(key, message);

            log.info("Message processed successfully from topic: {}, key: {}",
                    record.topic(), key);

        } catch (Exception e) {
            log.error("Failed to process message from topic: {}, key: {}",
                    record.topic(), key, e);
            handleError(key, message, e);
        }
    }

    /**
     * 실제 메시지 처리 로직.
     * <p>
     * 하위 클래스에서 구현해야 하는 핵심 비즈니스 로직입니다.
     * </p>
     *
     * @param key     메시지 키
     * @param message 메시지 페이로드
     */
    protected abstract void handleMessage(String key, T message);

    /**
     * 메시지 처리 전 호출되는 훅 메서드.
     *
     * @param key     메시지 키
     * @param message 메시지 페이로드
     */
    protected void beforeHandle(String key, T message) {
        // 기본 구현: 아무 작업도 하지 않음
    }

    /**
     * 메시지 처리 후 호출되는 훅 메서드.
     *
     * @param key     메시지 키
     * @param message 메시지 페이로드
     */
    protected void afterHandle(String key, T message) {
        // 기본 구현: 아무 작업도 하지 않음
    }

    /**
     * 메시지 처리 중 에러 발생 시 호출되는 메서드.
     * <p>
     * 기본 구현은 예외를 다시 던집니다.
     * 하위 클래스에서 재정의하여 DLQ 전송 등의 로직을 구현할 수 있습니다.
     * </p>
     *
     * @param key     메시지 키
     * @param message 메시지 페이로드
     * @param e       발생한 예외
     */
    protected void handleError(String key, T message, Exception e) {
        throw new RuntimeException("Failed to process Kafka message", e);
    }
}
