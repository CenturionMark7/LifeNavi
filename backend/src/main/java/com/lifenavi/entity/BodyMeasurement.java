package com.lifenavi.entity;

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
 * 身体測定Entity
 */
@Entity
@Table(name = "body_measurements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodyMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ユーザーは必須です")
    private User user;

    @NotNull(message = "測定日は必須です")
    @Column(name = "measured_date", nullable = false)
    private LocalDate measuredDate;

    @NotNull(message = "測定日時は必須です")
    @Column(name = "measured_at", nullable = false)
    private LocalDateTime measuredAt;

    @NotNull(message = "身長は必須です")
    @DecimalMin(value = "50.0", message = "身長は50.0以上で入力してください")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal height;

    @NotNull(message = "体重は必須です")
    @DecimalMin(value = "0.1", message = "体重は0.1以上で入力してください")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    @DecimalMin(value = "0.0", message = "体脂肪率は0以上で入力してください")
    @Column(name = "body_fat_percentage", precision = 5, scale = 2)
    private BigDecimal bodyFatPercentage;

    @DecimalMin(value = "0.0", message = "骨格筋率は0以上で入力してください")
    @Column(name = "muscle_mass_percentage", precision = 5, scale = 2)
    private BigDecimal muscleMassPercentage;

    @DecimalMin(value = "0.0", message = "BMIは0以上で入力してください")
    @Column(precision = 5, scale = 2)
    private BigDecimal bmi;

    @Column(length = 500)
    private String memo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
