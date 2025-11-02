package com.lifenavi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 支出作成/更新リクエスト
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseRequest {

    @NotNull(message = "支出日は必須です")
    private LocalDate expenseDate;

    private Long itemId;

    private Long categoryId;

    @NotBlank(message = "説明は必須です")
    @Size(max = 500, message = "説明は500文字以内で入力してください")
    private String description;

    @NotNull(message = "金額は必須です")
    @DecimalMin(value = "0.01", message = "金額は0.01以上で入力してください")
    private BigDecimal amount;

    @Size(max = 1000, message = "メモは1000文字以内で入力してください")
    private String memo;
}
