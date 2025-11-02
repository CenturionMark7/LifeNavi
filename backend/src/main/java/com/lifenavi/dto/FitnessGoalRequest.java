package com.lifenavi.dto;

import com.lifenavi.entity.enums.GoalType;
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
 * フィットネス目標リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessGoalRequest {

    @NotNull(message = "目標タイプは必須です")
    private GoalType goalType;

    @NotNull(message = "目標体重は必須です")
    @DecimalMin(value = "0.1", message = "目標体重は0.1以上で入力してください")
    private BigDecimal targetWeight;

    @DecimalMin(value = "0.0", message = "目標体脂肪率は0以上で入力してください")
    private BigDecimal targetBodyFatPercentage;

    @NotNull(message = "開始日は必須です")
    private LocalDate startDate;

    @NotNull(message = "目標日は必須です")
    private LocalDate targetDate;

    @NotNull(message = "1日の目標カロリーは必須です")
    @DecimalMin(value = "0", message = "1日の目標カロリーは0以上で入力してください")
    private BigDecimal dailyCalorieTarget;

    @Size(max = 1000, message = "備考は1000文字以内で入力してください")
    private String notes;
}
