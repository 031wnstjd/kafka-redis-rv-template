// ================================================================================
// API 애플리케이션 모듈 빌드 설정
// 모든 모듈을 통합하여 샘플 애플리케이션 제공
// ================================================================================

plugins {
    id("org.springframework.boot")
}

dependencies {
    // 공통 모듈
    implementation(project(":support"))

    // 메시징/캐시 모듈
    implementation(project(":kafka-module"))
    implementation(project(":redis-module"))
    implementation(project(":rv-module"))

    // 추상 클래스 상속 및 사용을 위해 직접 의존성 추가
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")

    // Spring Boot Web
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Actuator (헬스 체크, 메트릭)
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // 개발 도구 (선택)
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // 테스트
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.kafka:spring-kafka-test")
}
