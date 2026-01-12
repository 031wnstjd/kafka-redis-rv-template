package com.example.kafka.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Producer 설정 클래스.
 * <p>
 * KafkaTemplate을 생성하고 Producer 관련 설정을 구성합니다.
 * kafka.enabled=true일 때만 활성화됩니다.
 * </p>
 */
@Configuration
@EnableConfigurationProperties(KafkaProperties.class)
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaProducerConfig {

    private final KafkaProperties kafkaProperties;

    public KafkaProducerConfig(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    /**
     * Producer 설정 맵을 생성합니다.
     *
     * @return Producer 설정 맵
     */
    @Bean
    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();

        // 기본 설정
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        // Producer 상세 설정
        KafkaProperties.ProducerConfig producerConfig = kafkaProperties.getProducer();
        props.put(ProducerConfig.ACKS_CONFIG, producerConfig.getAcks());
        props.put(ProducerConfig.RETRIES_CONFIG, producerConfig.getRetries());
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, producerConfig.getBatchSize());
        props.put(ProducerConfig.LINGER_MS_CONFIG, producerConfig.getLingerMs());
        props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, producerConfig.getBufferMemory());

        // 추가 속성
        props.putAll(kafkaProperties.getProperties());

        return props;
    }

    /**
     * ProducerFactory Bean을 생성합니다.
     *
     * @return ProducerFactory 인스턴스
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    /**
     * KafkaTemplate Bean을 생성합니다.
     *
     * @return KafkaTemplate 인스턴스
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
