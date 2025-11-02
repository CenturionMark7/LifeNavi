package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 支出項目レスポンス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseItemResponse {

    private Long id;
    private String itemName;
    private ExpenseCategoryResponse category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
