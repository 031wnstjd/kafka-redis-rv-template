# Spring Boot Multi-Module Project

Kafka, Redis, TIBCO RV를 통합한 재사용 가능한 Spring Boot 3.3.5 멀티 모듈 프로젝트입니다.

## 기술 스택

- **Java**: 21
- **Spring Boot**: 3.3.5
- **Gradle**: Kotlin DSL
- **메시징**: Apache Kafka, TIBCO Rendezvous
- **캐시**: Redis (Lettuce)

## 프로젝트 구조

```
kafka-redis-rv-multimodule/
├── support/          # 공통 유틸리티, 예외 처리
├── kafka-module/     # Kafka Producer/Consumer 추상화
├── redis-module/     # Redis 캐시/서비스 추상화
├── rv-module/        # TIBCO RV Listener/Publisher 추상화
└── api/              # 통합 샘플 애플리케이션
```

## 모듈 설명

### support
공통 유틸리티와 예외 처리를 제공합니다.

- `ApiResponse<T>` - 표준 API 응답 래퍼
- `GlobalExceptionHandler` - 전역 예외 처리
- `BusinessException` - 비즈니스 예외 기본 클래스
- `JsonUtils` - JSON 직렬화/역직렬화 유틸리티

### kafka-module
Kafka Producer/Consumer 추상화를 제공합니다.

- `AbstractKafkaProducer<T>` - 재사용 가능한 Producer 베이스
- `AbstractKafkaConsumer<T>` - 재사용 가능한 Consumer 베이스
- `KafkaProperties` - Kafka 설정 속성

### redis-module
Redis 캐시 및 데이터 저장소 기능을 제공합니다.

- `RedisService` - Redis 작업 추상화 (String, Hash, List, Set)
- `RedisCacheConfig` - Spring Cache 통합
- `RedisProperties` - Redis 설정 속성

### rv-module
TIBCO RV 메시징 추상화를 제공합니다.

- `AbstractRvListener` - 메시지 리스너 베이스
- `AbstractRvPublisher` - 메시지 퍼블리셔 베이스
- `RvConnectionManager` - RV 연결 관리

> **Note**: TIBCO RV는 상용 라이브러리입니다. `rv-module/libs/` 폴더에 `tibrv.jar`를 추가하세요.

### api
모든 모듈을 통합한 샘플 애플리케이션입니다.

## 빠른 시작

### 1. 빌드

```bash
# 전체 빌드
./gradlew clean build

# 특정 모듈만 빌드
./gradlew :kafka-module:build
```

### 2. 실행

```bash
# API 애플리케이션 실행
./gradlew :api:bootRun
```

### 3. API 테스트

```bash
# Kafka 이벤트 발행
curl -X POST http://localhost:8080/api/v1/samples/events \
  -H "Content-Type: application/json" \
  -d '{"type": "ORDER_CREATED", "data": "Order #12345"}'

# Redis 캐시 저장
curl -X POST http://localhost:8080/api/v1/samples/cache/test-1 \
  -H "Content-Type: application/json" \
  -d '{"type": "USER", "data": "John Doe"}'

# Redis 캐시 조회
curl http://localhost:8080/api/v1/samples/cache/test-1
```

## 설정

### application.yml 예시

```yaml
# Kafka 설정
kafka:
  enabled: true
  bootstrap-servers: localhost:9092
  producer:
    acks: all
  consumer:
    group-id: my-group
    auto-offset-reset: earliest

# Redis 설정
redis:
  enabled: true
  host: localhost
  port: 6379
  cache:
    default-ttl: 3600s

# TIBCO RV 설정
rv:
  enabled: false  # JAR 파일 필요
  service: "7500"
  network: ""
  daemon: "tcp:7500"
```

## 모듈 재사용 방법

다른 프로젝트에서 이 모듈들을 사용하려면:

### 1. settings.gradle.kts

```kotlin
includeBuild("../kafka-redis-rv-multimodule")
```

### 2. build.gradle.kts

```kotlin
dependencies {
    implementation("com.example:kafka-module")
    implementation("com.example:redis-module")
    implementation("com.example:rv-module")
}
```

## 확장 예시

### Kafka Producer 구현

```java
@Component
public class OrderKafkaProducer extends AbstractKafkaProducer<OrderEvent> {
    
    public OrderKafkaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        super(kafkaTemplate);
    }
    
    public void sendOrderCreated(OrderEvent event) {
        send("order-events", event.getOrderId(), event);
    }
}
```

### Kafka Consumer 구현

```java
@Component
public class OrderKafkaConsumer extends AbstractKafkaConsumer<OrderEvent> {
    
    @Override
    @KafkaListener(topics = "order-events", groupId = "order-service")
    public void listen(ConsumerRecord<String, OrderEvent> record, Acknowledgment ack) {
        processMessage(record, ack);
    }
    
    @Override
    protected void handleMessage(String key, OrderEvent message) {
        // 비즈니스 로직
    }
}
```

## 요구 사항

- Java 21+
- Gradle 8.x
- Docker (Kafka, Redis 실행용)

### Docker Compose (개발 환경)

```yaml
version: '3.8'
services:
  kafka:
    image: confluentinc/cp-kafka:7.5.0
    ports:
      - "9092:9092"
    environment:
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
```

## 라이선스

MIT License
