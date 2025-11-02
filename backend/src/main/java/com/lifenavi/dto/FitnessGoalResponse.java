package com.lifenavi.dto;

import com.lifenavi.entity.enums.GoalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * フィットネス目標レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessGoalResponse {

    private Long id;
    private GoalType goalType;
    private String goalTypeName;
    private BigDecimal targetWeight;
    private BigDecimal targetBodyFatPercentage;
    private LocalDate startDate;
    private LocalDate targetDate;
    private BigDecimal dailyCalorieTarget;
    private Boolean isActive;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
