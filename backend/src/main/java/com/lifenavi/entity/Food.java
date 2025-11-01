package com.lifenavi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食品マスタEntity
 */
@Entity
@Table(name = "foods")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ユーザーは必須です")
    private User user;

    @NotBlank(message = "食品名は必須です")
    @Size(max = 200, message = "食品名は200文字以内で入力してください")
    @Column(name = "food_name", nullable = false, length = 200)
    private String foodName;

    @NotNull(message = "1食分の量は必須です")
    @DecimalMin(value = "0.01", message = "1食分の量は0.01以上で入力してください")
    @Column(name = "serving_size", nullable = false, precision = 8, scale = 2)
    private BigDecimal servingSize;

    @NotBlank(message = "単位は必須です")
    @Size(max = 20, message = "単位は20文字以内で入力してください")
    @Column(name = "serving_unit", nullable = false, length = 20)
    private String servingUnit;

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

    @Column(name = "is_detailed", nullable = false)
    @Builder.Default
    private Boolean isDetailed = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    /**
     * 食品詳細情報との1対1リレーション
     */
    @OneToOne(mappedBy = "food", cascade = CascadeType.ALL, orphanRemoval = true)
    private FoodDetail foodDetail;
}
