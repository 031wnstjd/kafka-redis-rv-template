// ================================================================================
// Support 모듈 빌드 설정
// 공통 유틸리티, 예외 처리, 기본 설정 제공
// ================================================================================

dependencies {
    // Spring Boot Web (GlobalExceptionHandler 등을 위해 필요)
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Jackson (JSON 처리)
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}
