package com.lifenavi.repository;

import com.lifenavi.entity.FitnessGoal;
import com.lifenavi.entity.User;
import com.lifenavi.entity.enums.GoalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * フィットネス目標Repository
 */
@Repository
public interface FitnessGoalRepository extends JpaRepository<FitnessGoal, Long> {

    /**
     * ユーザーIDでフィットネス目標を検索（新しい順）
     */
    List<FitnessGoal> findByUserOrderByCreatedAtDesc(User user);

    /**
     * ユーザーIDと目標IDで検索
     */
    Optional<FitnessGoal> findByIdAndUser(Long id, User user);

    /**
     * ユーザーのアクティブな目標を取得
     */
    List<FitnessGoal> findByUserAndIsActiveTrueOrderByCreatedAtDesc(User user);

    /**
     * ユーザーの現在アクティブな目標を取得（最新の1件）
     */
    Optional<FitnessGoal> findFirstByUserAndIsActiveTrueOrderByCreatedAtDesc(User user);

    /**
     * ユーザーと目標タイプで検索
     */
    List<FitnessGoal> findByUserAndGoalTypeOrderByCreatedAtDesc(User user, GoalType goalType);

    /**
     * ユーザーのアクティブな目標数をカウント
     */
    long countByUserAndIsActiveTrue(User user);

    /**
     * ユーザーの目標数をカウント
     */
    long countByUser(User user);
}
