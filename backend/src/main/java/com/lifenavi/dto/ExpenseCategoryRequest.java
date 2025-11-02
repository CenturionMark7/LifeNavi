package com.lifenavi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支出カテゴリ作成/更新リクエスト
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseCategoryRequest {

    @NotBlank(message = "カテゴリ名は必須です")
    @Size(max = 100, message = "カテゴリ名は100文字以内で入力してください")
    private String categoryName;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "カラーコードは#RRGGBBの形式で入力してください")
    private String colorCode;

    @Positive(message = "表示順は1以上の整数で入力してください")
    private Integer displayOrder;
}
