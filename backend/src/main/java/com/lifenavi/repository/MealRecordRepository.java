package com.lifenavi.repository;

import com.lifenavi.entity.MealRecord;
import com.lifenavi.entity.User;
import com.lifenavi.entity.enums.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 食事記録Repository
 */
@Repository
public interface MealRecordRepository extends JpaRepository<MealRecord, Long> {

    /**
     * ユーザーIDで食事記録を検索（削除されていないもののみ、新しい順）
     */
    List<MealRecord> findByUserAndIsDeletedFalseOrderByRecordedAtDesc(User user);

    /**
     * ユーザーIDと記録日時範囲で検索（削除されていないもののみ）
     */
    List<MealRecord> findByUserAndRecordedAtBetweenAndIsDeletedFalseOrderByRecordedAtAsc(
            User user, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * ユーザーIDと食事タイプで検索（削除されていないもののみ）
     */
    List<MealRecord> findByUserAndMealTypeAndIsDeletedFalseOrderByRecordedAtDesc(
            User user, MealType mealType);

    /**
     * ユーザーIDと記録日時範囲、食事タイプで検索
     */
    List<MealRecord> findByUserAndRecordedAtBetweenAndMealTypeAndIsDeletedFalseOrderByRecordedAtAsc(
            User user, LocalDateTime startDate, LocalDateTime endDate, MealType mealType);

    /**
     * ユーザーIDと食事記録IDで検索（削除されていないもののみ）
     */
    Optional<MealRecord> findByIdAndUserAndIsDeletedFalse(Long id, User user);

    /**
     * 特定日の食事記録を取得
     */
    @Query("SELECT mr FROM MealRecord mr WHERE mr.user = :user " +
           "AND DATE(mr.recordedAt) = DATE(:date) " +
           "AND mr.isDeleted = false " +
           "ORDER BY mr.recordedAt ASC")
    List<MealRecord> findByUserAndDate(@Param("user") User user, @Param("date") LocalDateTime date);

    /**
     * 特定期間の食事記録数をカウント
     */
    long countByUserAndRecordedAtBetweenAndIsDeletedFalse(
            User user, LocalDateTime startDate, LocalDateTime endDate);
}
