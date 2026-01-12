package com.example.api.kafka;

import com.example.api.dto.SampleEvent;
import com.example.kafka.consumer.AbstractKafkaConsumer;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * 샘플 Kafka Consumer.
 * <p>
 * AbstractKafkaConsumer를 상속받아 구현한 샘플 Consumer입니다.
 * </p>
 */
@Slf4j
@Component
public class SampleKafkaConsumer extends AbstractKafkaConsumer<SampleEvent> {

    /**
     * sample-events 토픽의 메시지를 수신합니다.
     *
     * @param record 수신된 레코드
     * @param ack    Acknowledgment
     */
    @Override
    @KafkaListener(
            topics = "sample-events",
            groupId = "sample-consumer-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(ConsumerRecord<String, SampleEvent> record, Acknowledgment ack) {
        processMessage(record, ack);
    }

    @Override
    protected void handleMessage(String key, SampleEvent message) {
        log.info("Processing sample event: id={}, type={}, data={}",
                message.getId(), message.getType(), message.getData());

        // 여기에 실제 비즈니스 로직 구현
        // 예: 데이터베이스 저장, 외부 API 호출 등
    }

    @Override
    protected void beforeHandle(String key, SampleEvent message) {
        log.debug("Before handling: key={}", key);
    }

    @Override
    protected void afterHandle(String key, SampleEvent message) {
        log.debug("After handling: key={}", key);
    }

    @Override
    protected void handleError(String key, SampleEvent message, Exception e) {
        log.error("Error processing sample event: id={}", message.getId(), e);
        // DLQ 전송 또는 재시도 로직
    }
}
