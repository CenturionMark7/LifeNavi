package com.lifenavi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食品詳細栄養情報Entity
 */
@Entity
@Table(name = "food_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "food_id", nullable = false, unique = true)
    private Food food;

    // ビタミン類
    @DecimalMin(value = "0.00", message = "ビタミンAは0以上で入力してください")
    @Column(name = "vitamin_a", precision = 8, scale = 2)
    private BigDecimal vitaminA;

    @DecimalMin(value = "0.00", message = "ビタミンB1は0以上で入力してください")
    @Column(name = "vitamin_b1", precision = 8, scale = 2)
    private BigDecimal vitaminB1;

    @DecimalMin(value = "0.00", message = "ビタミンB2は0以上で入力してください")
    @Column(name = "vitamin_b2", precision = 8, scale = 2)
    private BigDecimal vitaminB2;

    @DecimalMin(value = "0.00", message = "ビタミンB6は0以上で入力してください")
    @Column(name = "vitamin_b6", precision = 8, scale = 2)
    private BigDecimal vitaminB6;

    @DecimalMin(value = "0.00", message = "ビタミンB12は0以上で入力してください")
    @Column(name = "vitamin_b12", precision = 8, scale = 2)
    private BigDecimal vitaminB12;

    @DecimalMin(value = "0.00", message = "ビタミンCは0以上で入力してください")
    @Column(name = "vitamin_c", precision = 8, scale = 2)
    private BigDecimal vitaminC;

    @DecimalMin(value = "0.00", message = "ビタミンDは0以上で入力してください")
    @Column(name = "vitamin_d", precision = 8, scale = 2)
    private BigDecimal vitaminD;

    @DecimalMin(value = "0.00", message = "ビタミンEは0以上で入力してください")
    @Column(name = "vitamin_e", precision = 8, scale = 2)
    private BigDecimal vitaminE;

    @DecimalMin(value = "0.00", message = "ビタミンKは0以上で入力してください")
    @Column(name = "vitamin_k", precision = 8, scale = 2)
    private BigDecimal vitaminK;

    // ミネラル類
    @DecimalMin(value = "0.00", message = "カルシウムは0以上で入力してください")
    @Column(precision = 8, scale = 2)
    private BigDecimal calcium;

    @DecimalMin(value = "0.00", message = "鉄は0以上で入力してください")
    @Column(precision = 8, scale = 2)
    private BigDecimal iron;

    @DecimalMin(value = "0.00", message = "マグネシウムは0以上で入力してください")
    @Column(precision = 8, scale = 2)
    private BigDecimal magnesium;

    @DecimalMin(value = "0.00", message = "亜鉛は0以上で入力してください")
    @Column(precision = 8, scale = 2)
    private BigDecimal zinc;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
