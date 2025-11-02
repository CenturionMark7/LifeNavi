package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 支出レスポンス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {

    private Long id;
    private LocalDate expenseDate;
    private ExpenseItemResponse item;
    private ExpenseCategoryResponse category;
    private String description;
    private BigDecimal amount;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
