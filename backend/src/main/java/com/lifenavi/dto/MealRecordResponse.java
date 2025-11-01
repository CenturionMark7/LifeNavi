package com.lifenavi.dto;

import com.lifenavi.entity.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 食事記録レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealRecordResponse {

    private Long id;
    private MealType mealType;
    private String mealTypeName;
    private LocalDateTime recordedAt;
    private List<MealItemResponse> mealItems;
    private BigDecimal totalCalories;
    private BigDecimal totalProtein;
    private BigDecimal totalFat;
    private BigDecimal totalCarbohydrate;
    private BigDecimal totalDietaryFiber;
    private BigDecimal totalSalt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
