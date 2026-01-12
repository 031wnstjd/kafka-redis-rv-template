# TIBCO RV 라이브러리 설치 안내

이 폴더에 TIBCO Rendezvous JAR 파일을 추가하세요.

## 필요한 파일

- `tibrv.jar` - TIBCO RV 코어 라이브러리

## 설치 방법

### 1. 로컬 JAR 파일 추가

TIBCO 설치 디렉토리에서 JAR 파일을 복사합니다:

```
%TIBRV_HOME%\lib\tibrv.jar
```

### 2. 사내 Maven Repository 사용

사내 Maven Repository가 있다면 `build.gradle.kts`에 다음을 추가하세요:

```kotlin
repositories {
    maven {
        url = uri("https://your-internal-maven-repo/repository/releases/")
    }
}

dependencies {
    implementation("com.tibco:tibrv:8.x.x")
}
```

## 네이티브 라이브러리

TIBCO RV는 JNI를 통해 네이티브 라이브러리를 사용합니다.
시스템 PATH에 다음 파일들이 있어야 합니다:

- Windows: `tibrv.dll`, `tibrvnative.dll`
- Linux: `libtibrv.so`, `libtibrvnative.so`
- macOS: `libtibrv.dylib`, `libtibrvnative.dylib`

환경 변수 설정 예시:
```
# Windows
set PATH=%TIBRV_HOME%\bin;%PATH%

# Linux/macOS
export LD_LIBRARY_PATH=$TIBRV_HOME/lib:$LD_LIBRARY_PATH
```
