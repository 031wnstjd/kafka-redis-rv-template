package com.example.redis.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Redis 설정 속성 클래스.
 * <p>
 * application.yml에서 redis 관련 설정을 읽어옵니다.
 * </p>
 *
 * <pre>
 * 설정 예시 (application.yml):
 * {@code
 * redis:
 *   host: localhost
 *   port: 6379
 *   password: ""
 *   database: 0
 *   timeout: 2000ms
 *   cache:
 *     default-ttl: 3600s
 *   lettuce:
 *     pool:
 *       max-active: 8
 *       max-idle: 8
 *       min-idle: 0
 * }
 * </pre>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "redis")
public class RedisProperties {

    /** Redis 활성화 여부 */
    private boolean enabled = true;

    /** Redis 호스트 */
    private String host = "localhost";

    /** Redis 포트 */
    private int port = 6379;

    /** Redis 비밀번호 */
    private String password;

    /** 사용할 데이터베이스 인덱스 */
    private int database = 0;

    /** 연결 타임아웃 */
    private Duration timeout = Duration.ofMillis(2000);

    /** 캐시 설정 */
    private CacheConfig cache = new CacheConfig();

    /** Lettuce 연결 풀 설정 */
    private LettuceConfig lettuce = new LettuceConfig();

    /**
     * 캐시 설정 클래스.
     */
    @Getter
    @Setter
    public static class CacheConfig {
        /** 기본 TTL (초) */
        private Duration defaultTtl = Duration.ofHours(1);

        /** 캐시 키 접두사 */
        private String keyPrefix = "";

        /** Null 값 캐싱 허용 여부 */
        private boolean cacheNullValues = false;
    }

    /**
     * Lettuce 연결 풀 설정 클래스.
     */
    @Getter
    @Setter
    public static class LettuceConfig {
        /** 연결 풀 설정 */
        private PoolConfig pool = new PoolConfig();
    }

    /**
     * 연결 풀 설정 클래스.
     */
    @Getter
    @Setter
    public static class PoolConfig {
        /** 최대 활성 연결 수 */
        private int maxActive = 8;

        /** 최대 유휴 연결 수 */
        private int maxIdle = 8;

        /** 최소 유휴 연결 수 */
        private int minIdle = 0;

        /** 연결 대기 최대 시간 */
        private Duration maxWait = Duration.ofMillis(-1);
    }
}
