package com.lifenavi.entity;

import com.lifenavi.entity.enums.MealType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 食事記録Entity
 */
@Entity
@Table(name = "meal_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ユーザーは必須です")
    private User user;

    @NotNull(message = "食事タイプは必須です")
    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    @NotNull(message = "記録日時は必須です")
    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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
     * 食事項目との1対多リレーション
     */
    @OneToMany(mappedBy = "mealRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MealItem> mealItems = new ArrayList<>();

    /**
     * 食事項目を追加
     */
    public void addMealItem(MealItem mealItem) {
        mealItems.add(mealItem);
        mealItem.setMealRecord(this);
    }

    /**
     * 食事項目を削除
     */
    public void removeMealItem(MealItem mealItem) {
        mealItems.remove(mealItem);
        mealItem.setMealRecord(null);
    }
}
