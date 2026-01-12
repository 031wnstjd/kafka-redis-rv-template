package com.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 샘플 이벤트 DTO.
 * <p>
 * Kafka, Redis, RV를 통해 전송/저장되는 샘플 이벤트 객체입니다.
 * </p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleEvent {

    /** 이벤트 ID */
    private String id;

    /** 이벤트 타입 */
    @NotBlank(message = "이벤트 타입은 필수입니다.")
    private String type;

    /** 이벤트 데이터 */
    @NotBlank(message = "데이터는 필수입니다.")
    @Size(max = 1000, message = "데이터는 1000자를 초과할 수 없습니다.")
    private String data;

    /** 생성 시간 */
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** 소스 시스템 */
    private String source;
}
