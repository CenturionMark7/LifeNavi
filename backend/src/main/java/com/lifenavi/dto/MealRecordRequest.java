package com.lifenavi.dto;

import com.lifenavi.entity.enums.MealType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 食事記録作成・更新リクエストDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealRecordRequest {

    @NotNull(message = "食事タイプは必須です")
    private MealType mealType;

    @NotNull(message = "記録日時は必須です")
    private LocalDateTime recordedAt;

    private String notes;
}
