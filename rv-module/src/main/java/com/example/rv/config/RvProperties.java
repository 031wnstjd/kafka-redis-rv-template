package com.example.rv.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * TIBCO RV 설정 속성 클래스.
 * <p>
 * application.yml에서 TIBCO RV 관련 설정을 읽어옵니다.
 * </p>
 *
 * <pre>
 * 설정 예시 (application.yml):
 * {@code
 * rv:
 *   enabled: true
 *   service: 7500
 *   network: ""
 *   daemon: "tcp:7500"
 *   timeout: 30
 *   subjects:
 *     default: "MY.SUBJECT"
 * }
 * </pre>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "rv")
public class RvProperties {

    /** RV 활성화 여부 */
    private boolean enabled = true;

    /**
     * RV 서비스 번호.
     * <p>
     * UDP 통신에 사용되는 포트 번호입니다.
     * 예: "7500" 또는 서비스 이름
     * </p>
     */
    private String service = "7500";

    /**
     * 네트워크 설정.
     * <p>
     * 멀티캐스트 그룹 또는 네트워크 인터페이스를 지정합니다.
     * 빈 문자열("")은 기본 네트워크를 사용합니다.
     * </p>
     */
    private String network = "";

    /**
     * RV 데몬 주소.
     * <p>
     * rvd (Rendezvous Daemon)의 주소입니다.
     * 예: "tcp:7500" 또는 "tcp:hostname:7500"
     * </p>
     */
    private String daemon = "tcp:7500";

    /**
     * 기본 타임아웃 (초).
     * <p>
     * 메시지 수신 대기 시간입니다.
     * </p>
     */
    private int timeout = 30;

    /**
     * 재연결 시도 간격 (초).
     */
    private int reconnectInterval = 5;

    /**
     * 최대 재연결 시도 횟수.
     * <p>
     * -1은 무제한 재시도를 의미합니다.
     * </p>
     */
    private int maxReconnectAttempts = -1;
}
