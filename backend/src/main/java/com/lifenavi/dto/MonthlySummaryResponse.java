package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 月次支出サマリーレスポンス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlySummaryResponse {

    private Integer year;
    private Integer month;
    private BigDecimal totalAmount;
    private Long expenseCount;
    private List<CategorySummaryResponse> categorySummaries;
}
