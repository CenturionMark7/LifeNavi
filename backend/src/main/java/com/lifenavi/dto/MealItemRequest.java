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

/**
 * 食事項目作成・更新リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealItemRequest {

    /**
     * 登録済み食品から選択する場合のID（カスタム入力の場合はnull）
     */
    private Long foodId;

    @NotBlank(message = "項目名は必須です")
    @Size(max = 200, message = "項目名は200文字以内で入力してください")
    private String itemName;

    @NotNull(message = "量は必須です")
    @DecimalMin(value = "0.01", message = "量は0.01以上で入力してください")
    private BigDecimal quantity;

    @NotNull(message = "カロリーは必須です")
    @DecimalMin(value = "0.00", message = "カロリーは0以上で入力してください")
    private BigDecimal calories;

    @NotNull(message = "タンパク質は必須です")
    @DecimalMin(value = "0.00", message = "タンパク質は0以上で入力してください")
    private BigDecimal protein;

    @NotNull(message = "脂質は必須です")
    @DecimalMin(value = "0.00", message = "脂質は0以上で入力してください")
    private BigDecimal fat;

    @NotNull(message = "炭水化物は必須です")
    @DecimalMin(value = "0.00", message = "炭水化物は0以上で入力してください")
    private BigDecimal carbohydrate;

    @DecimalMin(value = "0.00", message = "食物繊維は0以上で入力してください")
    private BigDecimal dietaryFiber;

    @DecimalMin(value = "0.00", message = "塩分は0以上で入力してください")
    private BigDecimal salt;
}
