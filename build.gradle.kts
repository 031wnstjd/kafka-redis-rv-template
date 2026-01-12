// ================================================================================
// Root Build Configuration
// Spring Boot 3.3.5 + Java 21 멀티 모듈 프로젝트 (Kafka, Redis, TIBCO RV)
// ================================================================================

plugins {
    java
    id("org.springframework.boot") version "3.3.5" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
}

// 전체 프로젝트 공통 설정
allprojects {
    group = "com.example"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

// 서브프로젝트 공통 설정
subprojects {
    apply(plugin = "java")
    apply(plugin = "io.spring.dependency-management")

    // Java 21 설정
    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }

    // 의존성 관리 (Spring Boot BOM)
    the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:3.3.5")
        }
    }

    // 공통 의존성
    dependencies {
        // Spring Boot Starter (Logging, configuration, etc.)
        implementation("org.springframework.boot:spring-boot-starter")

        // Jakarta Annotation (PostConstruct, PreDestroy 등을 위함)
        implementation("jakarta.annotation:jakarta.annotation-api")

        // Lombok
        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")

        // 테스트
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    // 테스트 설정
    tasks.withType<Test> {
        useJUnitPlatform()
    }

    // 인코딩 설정
    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }
}
