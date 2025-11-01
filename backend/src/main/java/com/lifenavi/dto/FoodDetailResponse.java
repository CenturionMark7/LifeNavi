package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食品詳細栄養情報レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodDetailResponse {

    private Long id;
    private Long foodId;

    // ビタミン類
    private BigDecimal vitaminA;
    private BigDecimal vitaminB1;
    private BigDecimal vitaminB2;
    private BigDecimal vitaminB6;
    private BigDecimal vitaminB12;
    private BigDecimal vitaminC;
    private BigDecimal vitaminD;
    private BigDecimal vitaminE;
    private BigDecimal vitaminK;

    // ミネラル類
    private BigDecimal calcium;
    private BigDecimal iron;
    private BigDecimal magnesium;
    private BigDecimal zinc;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
