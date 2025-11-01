package com.lifenavi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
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
 * ユーザープロフィールEntity
 */
@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ユーザーとの1対1リレーション
     */
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /**
     * 活動強度係数 (1.2～2.5)
     * 1.2: 低い（座りがち）
     * 1.375: やや低い（週1-3日の軽い運動）
     * 1.55: 普通（週3-5日の中程度の運動）
     * 1.725: 高い（週6-7日の激しい運動）
     * 1.9: 非常に高い（毎日の激しい運動＋肉体労働）
     */
    @DecimalMin(value = "1.20", message = "活動強度係数は1.20以上で入力してください")
    @DecimalMax(value = "2.50", message = "活動強度係数は2.50以下で入力してください")
    @Column(name = "activity_level", precision = 3, scale = 2)
    private BigDecimal activityLevel;

    @Column(name = "activity_level_updated_at")
    private LocalDateTime activityLevelUpdatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
