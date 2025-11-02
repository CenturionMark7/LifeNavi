package com.lifenavi.entity;

import com.lifenavi.entity.enums.GoalType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * フィットネス目標Entity
 */
@Entity
@Table(name = "fitness_goals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ユーザーは必須です")
    private User user;

    @NotNull(message = "目標タイプは必須です")
    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false)
    private GoalType goalType;

    @NotNull(message = "目標体重は必須です")
    @DecimalMin(value = "0.1", message = "目標体重は0.1以上で入力してください")
    @Column(name = "target_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal targetWeight;

    @DecimalMin(value = "0.0", message = "目標体脂肪率は0以上で入力してください")
    @Column(name = "target_body_fat_percentage", precision = 5, scale = 2)
    private BigDecimal targetBodyFatPercentage;

    @NotNull(message = "開始日は必須です")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "目標日は必須です")
    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @NotNull(message = "開始日時は必須です")
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @NotNull(message = "1日の目標カロリーは必須です")
    @DecimalMin(value = "0", message = "1日の目標カロリーは0以上で入力してください")
    @Column(name = "daily_calorie_target", nullable = false, precision = 6, scale = 0)
    private BigDecimal dailyCalorieTarget;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
