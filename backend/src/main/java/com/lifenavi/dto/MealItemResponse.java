package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食事項目レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealItemResponse {

    private Long id;
    private Long foodId;
    private String itemName;
    private BigDecimal quantity;
    private BigDecimal calories;
    private BigDecimal protein;
    private BigDecimal fat;
    private BigDecimal carbohydrate;
    private BigDecimal dietaryFiber;
    private BigDecimal salt;
    private Boolean isCustom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
