package com.lifenavi.repository;

import com.lifenavi.entity.Food;
import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 食品マスタRepository
 */
@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    /**
     * ユーザーIDで食品を検索（削除されていないもののみ）
     */
    List<Food> findByUserAndIsDeletedFalseOrderByCreatedAtDesc(User user);

    /**
     * ユーザーIDと食品名で検索（部分一致、削除されていないもののみ）
     */
    List<Food> findByUserAndFoodNameContainingAndIsDeletedFalseOrderByFoodNameAsc(User user, String foodName);

    /**
     * ユーザーIDと食品IDで検索（削除されていないもののみ）
     */
    Optional<Food> findByIdAndUserAndIsDeletedFalse(Long id, User user);

    /**
     * 詳細栄養情報ありの食品を検索
     */
    List<Food> findByUserAndIsDetailedTrueAndIsDeletedFalseOrderByFoodNameAsc(User user);

    /**
     * ユーザーの食品数をカウント（削除されていないもののみ）
     */
    long countByUserAndIsDeletedFalse(User user);
}
