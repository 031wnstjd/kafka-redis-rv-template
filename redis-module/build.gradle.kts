// ================================================================================
// Redis 모듈 빌드 설정
// Redis 캐시, 세션, 데이터 저장소 추상화 제공
// ================================================================================

dependencies {
    // Support 모듈 의존성
    implementation(project(":support"))

    // Spring Data Redis
    implementation("org.springframework.boot:spring-boot-starter-data-redis")

    // Connection Pool (Lettuce 사용 시 필요)
    implementation("org.apache.commons:commons-pool2")

    // Jackson (JSON 직렬화)
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}
