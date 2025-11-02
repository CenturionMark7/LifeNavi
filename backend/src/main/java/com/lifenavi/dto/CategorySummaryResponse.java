package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * カテゴリ別支出サマリーレスポンス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorySummaryResponse {

    private Long categoryId;
    private String categoryName;
    private String colorCode;
    private BigDecimal totalAmount;
    private Long expenseCount;
    private BigDecimal percentage;
}
