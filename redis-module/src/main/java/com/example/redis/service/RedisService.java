package com.example.redis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 작업을 위한 서비스 클래스.
 * <p>
 * RedisTemplate을 래핑하여 일관된 API와 에러 처리를 제공합니다.
 * String, Hash, List, Set 등 다양한 Redis 데이터 구조를 지원합니다.
 * </p>
 *
 * <pre>
 * 사용 예시:
 * {@code
 * @Autowired
 * private RedisService redisService;
 *
 * // String 작업
 * redisService.set("key", value, Duration.ofMinutes(30));
 * Optional<MyObject> value = redisService.get("key", MyObject.class);
 *
 * // Hash 작업
 * redisService.hSet("user:1", "name", "John");
 * String name = redisService.hGet("user:1", "name", String.class);
 * }
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    // =========================================================================
    // String 작업
    // =========================================================================

    /**
     * 키에 값을 저장합니다.
     *
     * @param key   키
     * @param value 값
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Redis SET: key={}", key);
        } catch (Exception e) {
            log.error("Failed to SET key={}", key, e);
            throw new RuntimeException("Redis SET failed", e);
        }
    }

    /**
     * 키에 값을 TTL과 함께 저장합니다.
     *
     * @param key   키
     * @param value 값
     * @param ttl   만료 시간
     */
    public void set(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("Redis SET with TTL: key={}, ttl={}", key, ttl);
        } catch (Exception e) {
            log.error("Failed to SET key={} with TTL", key, e);
            throw new RuntimeException("Redis SET failed", e);
        }
    }

    /**
     * 키의 값을 조회합니다.
     *
     * @param key  키
     * @param type 반환 타입 클래스
     * @param <T>  반환 타입
     * @return 값 (Optional)
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of((T) value);
        } catch (Exception e) {
            log.error("Failed to GET key={}", key, e);
            return Optional.empty();
        }
    }

    /**
     * 키가 존재하지 않을 때만 값을 저장합니다.
     *
     * @param key   키
     * @param value 값
     * @param ttl   만료 시간
     * @return 저장 성공 여부
     */
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, ttl);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to SETNX key={}", key, e);
            return false;
        }
    }

    // =========================================================================
    // 키 작업
    // =========================================================================

    /**
     * 키를 삭제합니다.
     *
     * @param key 키
     * @return 삭제 성공 여부
     */
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("Redis DEL: key={}", key);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to DEL key={}", key, e);
            return false;
        }
    }

    /**
     * 여러 키를 삭제합니다.
     *
     * @param keys 키 목록
     * @return 삭제된 키 수
     */
    public long delete(Collection<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            log.debug("Redis DEL: keys={}, count={}", keys.size(), count);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Failed to DEL keys", e);
            return 0;
        }
    }

    /**
     * 키가 존재하는지 확인합니다.
     *
     * @param key 키
     * @return 존재 여부
     */
    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to check EXISTS key={}", key, e);
            return false;
        }
    }

    /**
     * 키의 만료 시간을 설정합니다.
     *
     * @param key 키
     * @param ttl 만료 시간
     * @return 설정 성공 여부
     */
    public boolean expire(String key, Duration ttl) {
        try {
            Boolean result = redisTemplate.expire(key, ttl.toMillis(), TimeUnit.MILLISECONDS);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to EXPIRE key={}", key, e);
            return false;
        }
    }

    // =========================================================================
    // Hash 작업
    // =========================================================================

    /**
     * Hash에 필드와 값을 저장합니다.
     *
     * @param key   키
     * @param field 필드
     * @param value 값
     */
    public void hSet(String key, String field, Object value) {
        try {
            redisTemplate.opsForHash().put(key, field, value);
            log.debug("Redis HSET: key={}, field={}", key, field);
        } catch (Exception e) {
            log.error("Failed to HSET key={}, field={}", key, field, e);
            throw new RuntimeException("Redis HSET failed", e);
        }
    }

    /**
     * Hash에 여러 필드와 값을 저장합니다.
     *
     * @param key  키
     * @param hash 필드-값 맵
     */
    public void hSetAll(String key, Map<String, Object> hash) {
        try {
            redisTemplate.opsForHash().putAll(key, hash);
            log.debug("Redis HMSET: key={}, fields={}", key, hash.size());
        } catch (Exception e) {
            log.error("Failed to HMSET key={}", key, e);
            throw new RuntimeException("Redis HMSET failed", e);
        }
    }

    /**
     * Hash에서 필드 값을 조회합니다.
     *
     * @param key   키
     * @param field 필드
     * @param type  반환 타입 클래스
     * @param <T>   반환 타입
     * @return 값 (null 가능)
     */
    @SuppressWarnings("unchecked")
    public <T> T hGet(String key, String field, Class<T> type) {
        try {
            Object value = redisTemplate.opsForHash().get(key, field);
            return (T) value;
        } catch (Exception e) {
            log.error("Failed to HGET key={}, field={}", key, field, e);
            return null;
        }
    }

    /**
     * Hash의 모든 필드와 값을 조회합니다.
     *
     * @param key 키
     * @return 필드-값 맵
     */
    public Map<Object, Object> hGetAll(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Failed to HGETALL key={}", key, e);
            return Map.of();
        }
    }

    /**
     * Hash에서 필드를 삭제합니다.
     *
     * @param key    키
     * @param fields 필드 목록
     * @return 삭제된 필드 수
     */
    public long hDelete(String key, Object... fields) {
        try {
            Long count = redisTemplate.opsForHash().delete(key, fields);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Failed to HDEL key={}", key, e);
            return 0;
        }
    }

    // =========================================================================
    // List 작업
    // =========================================================================

    /**
     * List의 오른쪽에 값을 추가합니다.
     *
     * @param key   키
     * @param value 값
     * @return List 크기
     */
    public long rPush(String key, Object value) {
        try {
            Long size = redisTemplate.opsForList().rightPush(key, value);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.error("Failed to RPUSH key={}", key, e);
            return 0;
        }
    }

    /**
     * List의 왼쪽에서 값을 꺼냅니다.
     *
     * @param key  키
     * @param type 반환 타입 클래스
     * @param <T>  반환 타입
     * @return 값 (null 가능)
     */
    @SuppressWarnings("unchecked")
    public <T> T lPop(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForList().leftPop(key);
            return (T) value;
        } catch (Exception e) {
            log.error("Failed to LPOP key={}", key, e);
            return null;
        }
    }

    /**
     * List의 범위를 조회합니다.
     *
     * @param key   키
     * @param start 시작 인덱스
     * @param end   끝 인덱스 (-1은 마지막)
     * @return 값 목록
     */
    public List<Object> lRange(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.error("Failed to LRANGE key={}", key, e);
            return List.of();
        }
    }

    // =========================================================================
    // Set 작업
    // =========================================================================

    /**
     * Set에 값을 추가합니다.
     *
     * @param key    키
     * @param values 값들
     * @return 추가된 값 수
     */
    public long sAdd(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Failed to SADD key={}", key, e);
            return 0;
        }
    }

    /**
     * Set의 모든 멤버를 조회합니다.
     *
     * @param key 키
     * @return 멤버 Set
     */
    public Set<Object> sMembers(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("Failed to SMEMBERS key={}", key, e);
            return Set.of();
        }
    }

    /**
     * Set에 값이 존재하는지 확인합니다.
     *
     * @param key   키
     * @param value 값
     * @return 존재 여부
     */
    public boolean sIsMember(String key, Object value) {
        try {
            Boolean result = redisTemplate.opsForSet().isMember(key, value);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to SISMEMBER key={}", key, e);
            return false;
        }
    }
}
