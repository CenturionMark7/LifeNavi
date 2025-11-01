package com.lifenavi.repository;

import com.lifenavi.entity.Food;
import com.lifenavi.entity.FoodDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 食品詳細栄養情報Repository
 */
@Repository
public interface FoodDetailRepository extends JpaRepository<FoodDetail, Long> {

    /**
     * 食品IDで詳細栄養情報を検索
     */
    Optional<FoodDetail> findByFood(Food food);

    /**
     * 食品に詳細栄養情報が存在するかチェック
     */
    boolean existsByFood(Food food);
}
