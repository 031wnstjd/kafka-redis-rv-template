package com.example.redis.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Redis 캐시 설정 클래스.
 * <p>
 * Spring Cache 추상화를 Redis로 구현합니다.
 * @Cacheable, @CacheEvict, @CachePut 어노테이션 사용을 지원합니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Cacheable(value = "users", key = "#userId")
 * public User getUser(Long userId) {
 *     return userRepository.findById(userId);
 * }
 *
 * @CacheEvict(value = "users", key = "#userId")
 * public void deleteUser(Long userId) {
 *     userRepository.deleteById(userId);
 * }
 * }
 * </pre>
 */
@Configuration
@EnableCaching
@EnableConfigurationProperties(RedisProperties.class)
@ConditionalOnProperty(name = "redis.enabled", havingValue = "true", matchIfMissing = true)
public class RedisCacheConfig {

    private final RedisProperties redisProperties;

    public RedisCacheConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    /**
     * 기본 캐시 설정을 생성합니다.
     *
     * @return RedisCacheConfiguration 인스턴스
     */
    @Bean
    public RedisCacheConfiguration cacheConfiguration() {
        RedisProperties.CacheConfig cacheConfig = redisProperties.getCache();

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(cacheConfig.getDefaultTtl())
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // 키 접두사 설정
        if (cacheConfig.getKeyPrefix() != null && !cacheConfig.getKeyPrefix().isBlank()) {
            config = config.prefixCacheNameWith(cacheConfig.getKeyPrefix());
        }

        // Null 값 캐싱 비활성화
        if (!cacheConfig.isCacheNullValues()) {
            config = config.disableCachingNullValues();
        }

        return config;
    }

    /**
     * CacheManager Bean을 생성합니다.
     *
     * @param connectionFactory Redis 연결 팩토리
     * @return CacheManager 인스턴스
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 캐시별 개별 설정 (필요시 확장)
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(cacheConfiguration())
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware()
                .build();
    }
}
