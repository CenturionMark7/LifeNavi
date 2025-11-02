package com.lifenavi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支出項目作成/更新リクエスト
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseItemRequest {

    @NotBlank(message = "項目名は必須です")
    @Size(max = 200, message = "項目名は200文字以内で入力してください")
    private String itemName;

    private Long categoryId;
}
