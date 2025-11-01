package com.lifenavi.repository;

import com.lifenavi.entity.Food;
import com.lifenavi.entity.MealItem;
import com.lifenavi.entity.MealRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 食事項目Repository
 */
@Repository
public interface MealItemRepository extends JpaRepository<MealItem, Long> {

    /**
     * 食事記録IDで食事項目を検索
     */
    List<MealItem> findByMealRecordOrderByCreatedAtAsc(MealRecord mealRecord);

    /**
     * カスタム入力の食事項目を検索
     */
    List<MealItem> findByMealRecordAndIsCustomTrueOrderByCreatedAtAsc(MealRecord mealRecord);

    /**
     * 登録済み食品からの食事項目を検索
     */
    List<MealItem> findByMealRecordAndIsCustomFalseOrderByCreatedAtAsc(MealRecord mealRecord);

    /**
     * 特定の食品が使用されている食事項目を検索
     */
    List<MealItem> findByFood(Food food);

    /**
     * 特定の食品の使用回数をカウント
     */
    long countByFood(Food food);

    /**
     * 食事記録の総カロリーを計算
     */
    @Query("SELECT SUM(mi.calories) FROM MealItem mi WHERE mi.mealRecord = :mealRecord")
    Double sumCaloriesByMealRecord(@Param("mealRecord") MealRecord mealRecord);

    /**
     * 食事記録の総タンパク質を計算
     */
    @Query("SELECT SUM(mi.protein) FROM MealItem mi WHERE mi.mealRecord = :mealRecord")
    Double sumProteinByMealRecord(@Param("mealRecord") MealRecord mealRecord);

    /**
     * 食事記録の総脂質を計算
     */
    @Query("SELECT SUM(mi.fat) FROM MealItem mi WHERE mi.mealRecord = :mealRecord")
    Double sumFatByMealRecord(@Param("mealRecord") MealRecord mealRecord);

    /**
     * 食事記録の総炭水化物を計算
     */
    @Query("SELECT SUM(mi.carbohydrate) FROM MealItem mi WHERE mi.mealRecord = :mealRecord")
    Double sumCarbohydrateByMealRecord(@Param("mealRecord") MealRecord mealRecord);
}
