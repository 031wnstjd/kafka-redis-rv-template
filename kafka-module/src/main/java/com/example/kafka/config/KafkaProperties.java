package com.example.kafka.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka 설정 속성 클래스.
 * <p>
 * application.yml에서 kafka 관련 설정을 읽어옵니다.
 * </p>
 *
 * <pre>
 * 설정 예시 (application.yml):
 * {@code
 * kafka:
 *   bootstrap-servers: localhost:9092
 *   producer:
 *     acks: all
 *     retries: 3
 *   consumer:
 *     group-id: my-group
 *     auto-offset-reset: earliest
 * }
 * </pre>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "kafka")
public class KafkaProperties {

    /** Kafka 브로커 주소 (예: localhost:9092) */
    private String bootstrapServers = "localhost:9092";

    /** Producer 설정 */
    private ProducerConfig producer = new ProducerConfig();

    /** Consumer 설정 */
    private ConsumerConfig consumer = new ConsumerConfig();

    /** 추가 속성 */
    private Map<String, String> properties = new HashMap<>();

    /**
     * Producer 설정 클래스.
     */
    @Getter
    @Setter
    public static class ProducerConfig {
        /** 확인 모드 (all, 1, 0) */
        private String acks = "all";

        /** 재시도 횟수 */
        private int retries = 3;

        /** 배치 크기 (bytes) */
        private int batchSize = 16384;

        /** Linger 시간 (ms) */
        private int lingerMs = 1;

        /** 버퍼 메모리 크기 (bytes) */
        private long bufferMemory = 33554432L;

        /** Key Serializer 클래스 */
        private String keySerializer = "org.apache.kafka.common.serialization.StringSerializer";

        /** Value Serializer 클래스 */
        private String valueSerializer = "org.apache.kafka.common.serialization.StringSerializer";
    }

    /**
     * Consumer 설정 클래스.
     */
    @Getter
    @Setter
    public static class ConsumerConfig {
        /** Consumer Group ID */
        private String groupId = "default-group";

        /** Auto Offset Reset 정책 (earliest, latest, none) */
        private String autoOffsetReset = "earliest";

        /** Auto Commit 활성화 여부 */
        private boolean enableAutoCommit = false;

        /** Max Poll Records */
        private int maxPollRecords = 500;

        /** Key Deserializer 클래스 */
        private String keyDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";

        /** Value Deserializer 클래스 */
        private String valueDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";
    }
}
