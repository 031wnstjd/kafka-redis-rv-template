package com.example.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Producer 추상 기본 클래스.
 * <p>
 * 재사용 가능한 Kafka 메시지 발행 기능을 제공합니다.
 * 이 클래스를 상속받아 도메인별 Producer를 구현할 수 있습니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Component
 * public class OrderKafkaProducer extends AbstractKafkaProducer<OrderEvent> {
 *
 *     public OrderKafkaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
 *         super(kafkaTemplate);
 *     }
 *
 *     public void sendOrderCreatedEvent(OrderEvent event) {
 *         send("order-events", event.getOrderId(), event);
 *     }
 * }
 * }
 * </pre>
 *
 * @param <T> 메시지 페이로드 타입
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractKafkaProducer<T> {

    protected final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * 지정된 토픽에 메시지를 발행합니다.
     *
     * @param topic   토픽 이름
     * @param message 메시지 페이로드
     */
    public void send(String topic, T message) {
        log.debug("Sending message to topic: {}", topic);
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, message);
        handleResult(future, topic, null);
    }

    /**
     * 지정된 토픽에 키와 함께 메시지를 발행합니다.
     *
     * @param topic   토픽 이름
     * @param key     메시지 키 (파티셔닝에 사용)
     * @param message 메시지 페이로드
     */
    public void send(String topic, String key, T message) {
        log.debug("Sending message to topic: {}, key: {}", topic, key);
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, message);
        handleResult(future, topic, key);
    }

    /**
     * 지정된 토픽의 특정 파티션에 메시지를 발행합니다.
     *
     * @param topic     토픽 이름
     * @param partition 파티션 번호
     * @param key       메시지 키
     * @param message   메시지 페이로드
     */
    public void send(String topic, int partition, String key, T message) {
        log.debug("Sending message to topic: {}, partition: {}, key: {}", topic, partition, key);
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(topic, partition, key, message);
        handleResult(future, topic, key);
    }

    /**
     * 메시지 발행 결과를 비동기로 처리합니다.
     *
     * @param future 발행 결과 Future
     * @param topic  토픽 이름
     * @param key    메시지 키
     */
    private void handleResult(CompletableFuture<SendResult<String, Object>> future,
                              String topic, String key) {
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Message sent successfully to topic: {}, key: {}, offset: {}",
                        topic, key, result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send message to topic: {}, key: {}", topic, key, ex);
                onSendFailure(topic, key, ex);
            }
        });
    }

    /**
     * 메시지 발행 실패 시 호출되는 콜백 메서드.
     * <p>
     * 하위 클래스에서 재정의하여 실패 처리 로직을 구현할 수 있습니다.
     * </p>
     *
     * @param topic 토픽 이름
     * @param key   메시지 키
     * @param ex    발생한 예외
     */
    protected void onSendFailure(String topic, String key, Throwable ex) {
        // 기본 구현: 로깅만 수행
        // 하위 클래스에서 필요시 재정의
    }
}
