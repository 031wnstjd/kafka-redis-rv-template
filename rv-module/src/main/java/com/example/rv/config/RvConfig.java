package com.example.rv.config;

import com.example.rv.connection.RvConnectionManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * TIBCO RV 자동 설정 클래스.
 * <p>
 * RV 연결 관리자를 생성하고 설정합니다.
 * rv.enabled=true일 때만 활성화됩니다.
 * </p>
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(RvProperties.class)
@ConditionalOnProperty(name = "rv.enabled", havingValue = "true", matchIfMissing = false)
public class RvConfig {

    private final RvProperties rvProperties;

    public RvConfig(RvProperties rvProperties) {
        this.rvProperties = rvProperties;
        log.info("TIBCO RV Configuration initialized: service={}, network={}, daemon={}",
                rvProperties.getService(),
                rvProperties.getNetwork(),
                rvProperties.getDaemon());
    }

    /**
     * RV 연결 관리자 Bean을 생성합니다.
     *
     * @return RvConnectionManager 인스턴스
     */
    @Bean
    public RvConnectionManager rvConnectionManager() {
        return new RvConnectionManager(rvProperties);
    }
}
