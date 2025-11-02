package com.lifenavi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 身体測定リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodyMeasurementRequest {

    @NotNull(message = "測定日は必須です")
    private LocalDate measuredDate;

    @NotNull(message = "身長は必須です")
    @DecimalMin(value = "50.0", message = "身長は50.0以上で入力してください")
    private BigDecimal height;

    @NotNull(message = "体重は必須です")
    @DecimalMin(value = "0.1", message = "体重は0.1以上で入力してください")
    private BigDecimal weight;

    @DecimalMin(value = "0.0", message = "体脂肪率は0以上で入力してください")
    private BigDecimal bodyFatPercentage;

    @DecimalMin(value = "0.0", message = "骨格筋率は0以上で入力してください")
    private BigDecimal muscleMassPercentage;

    @Size(max = 500, message = "メモは500文字以内で入力してください")
    private String memo;
}
