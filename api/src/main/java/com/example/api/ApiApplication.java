package com.example.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * API 애플리케이션 메인 클래스.
 * <p>
 * Kafka, Redis, TIBCO RV 모듈을 통합하여 사용하는 샘플 애플리케이션입니다.
 * </p>
 */
@SpringBootApplication(scanBasePackages = {
        "com.example.api",
        "com.example.support",
        "com.example.kafka",
        "com.example.redis",
        "com.example.rv"
})
@ConfigurationPropertiesScan(basePackages = {
        "com.example.kafka.config",
        "com.example.redis.config",
        "com.example.rv.config"
})
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
