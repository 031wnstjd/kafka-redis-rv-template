// ================================================================================
// 멀티 모듈 설정
// ================================================================================

rootProject.name = "kafka-redis-rv-multimodule"

// 공통 모듈
include("support")

// 메시징/캐시 모듈
include("kafka-module")
include("redis-module")
include("rv-module")

// 애플리케이션 모듈
include("api")
