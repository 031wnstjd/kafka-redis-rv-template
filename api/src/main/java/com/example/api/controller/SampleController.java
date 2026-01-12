package com.example.api.controller;

import com.example.api.dto.SampleEvent;
import com.example.api.kafka.SampleKafkaProducer;
import com.example.redis.service.RedisService;
import com.example.support.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * 샘플 API 컨트롤러.
 * <p>
 * Kafka, Redis를 사용하는 샘플 API를 제공합니다.
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/samples")
@RequiredArgsConstructor
public class SampleController {

    private final SampleKafkaProducer kafkaProducer;
    private final RedisService redisService;

    private static final String REDIS_KEY_PREFIX = "sample:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    // =========================================================================
    // Kafka API
    // =========================================================================

    /**
     * Kafka로 샘플 이벤트를 발행합니다.
     *
     * @param event 이벤트 요청
     * @return 발행된 이벤트
     */
    @PostMapping("/events")
    public ApiResponse<SampleEvent> publishEvent(@Valid @RequestBody SampleEvent event) {
        // ID 자동 생성
        if (event.getId() == null || event.getId().isBlank()) {
            event.setId(UUID.randomUUID().toString());
        }
        event.setCreatedAt(LocalDateTime.now());
        event.setSource("api");

        kafkaProducer.sendSampleEvent(event);

        log.info("Event published via Kafka: id={}", event.getId());
        return ApiResponse.success(event, "이벤트가 발행되었습니다.");
    }

    // =========================================================================
    // Redis API
    // =========================================================================

    /**
     * Redis에 데이터를 저장합니다.
     *
     * @param id    데이터 ID
     * @param event 저장할 데이터
     * @return 저장된 데이터
     */
    @PostMapping("/cache/{id}")
    public ApiResponse<SampleEvent> cacheEvent(
            @PathVariable String id,
            @Valid @RequestBody SampleEvent event) {

        event.setId(id);
        event.setCreatedAt(LocalDateTime.now());

        String key = REDIS_KEY_PREFIX + id;
        redisService.set(key, event, CACHE_TTL);

        log.info("Event cached in Redis: id={}", id);
        return ApiResponse.success(event, "데이터가 캐시되었습니다.");
    }

    /**
     * Redis에서 데이터를 조회합니다.
     *
     * @param id 데이터 ID
     * @return 조회된 데이터
     */
    @GetMapping("/cache/{id}")
    public ApiResponse<SampleEvent> getCachedEvent(@PathVariable String id) {
        String key = REDIS_KEY_PREFIX + id;
        Optional<SampleEvent> event = redisService.get(key, SampleEvent.class);

        if (event.isPresent()) {
            log.info("Cache hit: id={}", id);
            return ApiResponse.success(event.get());
        } else {
            log.info("Cache miss: id={}", id);
            return ApiResponse.error("데이터를 찾을 수 없습니다.", "NOT_FOUND");
        }
    }

    /**
     * Redis에서 데이터를 삭제합니다.
     *
     * @param id 데이터 ID
     * @return 삭제 결과
     */
    @DeleteMapping("/cache/{id}")
    public ApiResponse<Void> deleteCachedEvent(@PathVariable String id) {
        String key = REDIS_KEY_PREFIX + id;
        boolean deleted = redisService.delete(key);

        if (deleted) {
            log.info("Cache deleted: id={}", id);
            return ApiResponse.success(null, "데이터가 삭제되었습니다.");
        } else {
            return ApiResponse.error("데이터를 찾을 수 없습니다.", "NOT_FOUND");
        }
    }

    // =========================================================================
    // Health Check
    // =========================================================================

    /**
     * 헬스 체크 API.
     *
     * @return 상태 정보
     */
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("OK");
    }
}
