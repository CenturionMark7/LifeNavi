package com.lifenavi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食事項目Entity
 */
@Entity
@Table(name = "meal_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "meal_record_id", nullable = false)
    @NotNull(message = "食事記録は必須です")
    private MealRecord mealRecord;

    /**
     * 登録済み食品からの選択の場合に設定
     */
    @ManyToOne
    @JoinColumn(name = "food_id")
    private Food food;

    @NotBlank(message = "項目名は必須です")
    @Size(max = 200, message = "項目名は200文字以内で入力してください")
    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;

    @NotNull(message = "量は必須です")
    @DecimalMin(value = "0.01", message = "量は0.01以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal quantity;

    @NotNull(message = "カロリーは必須です")
    @DecimalMin(value = "0.00", message = "カロリーは0以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal calories;

    @NotNull(message = "タンパク質は必須です")
    @DecimalMin(value = "0.00", message = "タンパク質は0以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal protein;

    @NotNull(message = "脂質は必須です")
    @DecimalMin(value = "0.00", message = "脂質は0以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal fat;

    @NotNull(message = "炭水化物は必須です")
    @DecimalMin(value = "0.00", message = "炭水化物は0以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal carbohydrate;

    @NotNull(message = "食物繊維は必須です")
    @DecimalMin(value = "0.00", message = "食物繊維は0以上で入力してください")
    @Column(name = "dietary_fiber", nullable = false, precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal dietaryFiber = BigDecimal.ZERO;

    @NotNull(message = "塩分は必須です")
    @DecimalMin(value = "0.00", message = "塩分は0以上で入力してください")
    @Column(nullable = false, precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal salt = BigDecimal.ZERO;

    /**
     * カスタム入力フラグ（登録済み食品からの選択でない場合true）
     */
    @Column(name = "is_custom", nullable = false)
    @Builder.Default
    private Boolean isCustom = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
