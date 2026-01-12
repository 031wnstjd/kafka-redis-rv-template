// ================================================================================
// Kafka 모듈 빌드 설정
// Kafka Producer/Consumer 추상화 제공
// ================================================================================

dependencies {
    // Support 모듈 의존성
    implementation(project(":support"))

    // Spring Kafka
    implementation("org.springframework.kafka:spring-kafka")

    // JSON 직렬화
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}
