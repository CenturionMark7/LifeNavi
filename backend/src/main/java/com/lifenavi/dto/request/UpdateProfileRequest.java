package com.lifenavi.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * プロフィール更新リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @NotBlank(message = "ユーザー名は必須です")
    @Size(max = 100, message = "ユーザー名は100文字以内で入力してください")
    private String username;

    /**
     * 活動強度係数 (1.2～2.5)
     */
    @DecimalMin(value = "1.20", message = "活動強度係数は1.20以上で入力してください")
    @DecimalMax(value = "2.50", message = "活動強度係数は2.50以下で入力してください")
    private BigDecimal activityLevel;
}
