package com.example.api.kafka;

import com.example.api.dto.SampleEvent;
import com.example.kafka.producer.AbstractKafkaProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 샘플 Kafka Producer.
 * <p>
 * AbstractKafkaProducer를 상속받아 구현한 샘플 Producer입니다.
 * </p>
 */
@Slf4j
@Component
public class SampleKafkaProducer extends AbstractKafkaProducer<SampleEvent> {

    private static final String TOPIC_SAMPLE_EVENTS = "sample-events";

    public SampleKafkaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        super(kafkaTemplate);
    }

    /**
     * 샘플 이벤트를 발행합니다.
     *
     * @param event 이벤트 객체
     */
    public void sendSampleEvent(SampleEvent event) {
        send(TOPIC_SAMPLE_EVENTS, event.getId(), event);
        log.info("Sample event sent: id={}, type={}", event.getId(), event.getType());
    }

    @Override
    protected void onSendFailure(String topic, String key, Throwable ex) {
        log.error("Failed to send sample event: topic={}, key={}", topic, key, ex);
        // 추가 실패 처리 로직 (예: DLQ 전송, 알림 등)
    }
}
