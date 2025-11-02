package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 身体測定レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodyMeasurementResponse {

    private Long id;
    private LocalDate measuredDate;
    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bodyFatPercentage;
    private BigDecimal muscleMassPercentage;
    private BigDecimal bmi;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
