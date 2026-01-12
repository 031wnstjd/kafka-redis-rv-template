// ================================================================================
// TIBCO RV 모듈 빌드 설정
// TIBCO Rendezvous 메시징 추상화 제공
// ================================================================================

dependencies {
    // Support 모듈 의존성
    implementation(project(":support"))

    // TIBCO RV JAR 파일 (로컬)
    // TIBCO RV는 상용 라이브러리로 Maven Central에 없습니다.
    // libs 폴더에 tibrv.jar를 추가하거나 사내 Maven Repository를 설정하세요.
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    // JSON 직렬화
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}
