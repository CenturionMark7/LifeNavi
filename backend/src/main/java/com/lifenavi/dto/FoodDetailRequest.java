package com.lifenavi.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 食品詳細栄養情報リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodDetailRequest {

    // ビタミン類
    @DecimalMin(value = "0.00", message = "ビタミンAは0以上で入力してください")
    private BigDecimal vitaminA;

    @DecimalMin(value = "0.00", message = "ビタミンB1は0以上で入力してください")
    private BigDecimal vitaminB1;

    @DecimalMin(value = "0.00", message = "ビタミンB2は0以上で入力してください")
    private BigDecimal vitaminB2;

    @DecimalMin(value = "0.00", message = "ビタミンB6は0以上で入力してください")
    private BigDecimal vitaminB6;

    @DecimalMin(value = "0.00", message = "ビタミンB12は0以上で入力してください")
    private BigDecimal vitaminB12;

    @DecimalMin(value = "0.00", message = "ビタミンCは0以上で入力してください")
    private BigDecimal vitaminC;

    @DecimalMin(value = "0.00", message = "ビタミンDは0以上で入力してください")
    private BigDecimal vitaminD;

    @DecimalMin(value = "0.00", message = "ビタミンEは0以上で入力してください")
    private BigDecimal vitaminE;

    @DecimalMin(value = "0.00", message = "ビタミンKは0以上で入力してください")
    private BigDecimal vitaminK;

    // ミネラル類
    @DecimalMin(value = "0.00", message = "カルシウムは0以上で入力してください")
    private BigDecimal calcium;

    @DecimalMin(value = "0.00", message = "鉄は0以上で入力してください")
    private BigDecimal iron;

    @DecimalMin(value = "0.00", message = "マグネシウムは0以上で入力してください")
    private BigDecimal magnesium;

    @DecimalMin(value = "0.00", message = "亜鉛は0以上で入力してください")
    private BigDecimal zinc;
}
