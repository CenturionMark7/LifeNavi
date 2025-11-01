package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.Food;
import com.lifenavi.entity.FoodDetail;
import com.lifenavi.entity.User;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.FoodDetailRepository;
import com.lifenavi.repository.FoodRepository;
import com.lifenavi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 食品マスタサービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FoodService {

    private final FoodRepository foodRepository;
    private final FoodDetailRepository foodDetailRepository;
    private final UserRepository userRepository;

    /**
     * 食品を作成
     */
    @Transactional
    public FoodResponse createFood(Long userId, FoodRequest request) {
        log.info("Creating food for user: {}, foodName: {}", userId, request.getFoodName());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = Food.builder()
                .user(user)
                .foodName(request.getFoodName())
                .servingSize(request.getServingSize())
                .servingUnit(request.getServingUnit())
                .calories(request.getCalories())
                .protein(request.getProtein())
                .fat(request.getFat())
                .carbohydrate(request.getCarbohydrate())
                .dietaryFiber(request.getDietaryFiber() != null ? request.getDietaryFiber() : BigDecimal.ZERO)
                .salt(request.getSalt() != null ? request.getSalt() : BigDecimal.ZERO)
                .isDetailed(false)
                .isDeleted(false)
                .build();

        Food savedFood = foodRepository.save(food);
        log.info("Food created successfully: {}", savedFood.getId());

        return mapToFoodResponse(savedFood);
    }

    /**
     * 食品IDで取得
     */
    public FoodResponse getFoodById(Long userId, Long foodId) {
        log.info("Getting food by id: {} for user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        return mapToFoodResponse(food);
    }

    /**
     * ユーザーの全食品を取得
     */
    public List<FoodResponse> getAllFoods(Long userId) {
        log.info("Getting all foods for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<Food> foods = foodRepository.findByUserAndIsDeletedFalseOrderByCreatedAtDesc(user);

        return foods.stream()
                .map(this::mapToFoodResponse)
                .collect(Collectors.toList());
    }

    /**
     * 食品名で検索
     */
    public List<FoodResponse> searchFoods(Long userId, String keyword) {
        log.info("Searching foods for user: {}, keyword: {}", userId, keyword);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<Food> foods = foodRepository.findByUserAndFoodNameContainingAndIsDeletedFalseOrderByFoodNameAsc(user, keyword);

        return foods.stream()
                .map(this::mapToFoodResponse)
                .collect(Collectors.toList());
    }

    /**
     * 食品を更新
     */
    @Transactional
    public FoodResponse updateFood(Long userId, Long foodId, FoodRequest request) {
        log.info("Updating food: {} for user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        food.setFoodName(request.getFoodName());
        food.setServingSize(request.getServingSize());
        food.setServingUnit(request.getServingUnit());
        food.setCalories(request.getCalories());
        food.setProtein(request.getProtein());
        food.setFat(request.getFat());
        food.setCarbohydrate(request.getCarbohydrate());
        food.setDietaryFiber(request.getDietaryFiber() != null ? request.getDietaryFiber() : BigDecimal.ZERO);
        food.setSalt(request.getSalt() != null ? request.getSalt() : BigDecimal.ZERO);

        Food updatedFood = foodRepository.save(food);
        log.info("Food updated successfully: {}", updatedFood.getId());

        return mapToFoodResponse(updatedFood);
    }

    /**
     * 食品を削除（論理削除）
     */
    @Transactional
    public void deleteFood(Long userId, Long foodId) {
        log.info("Deleting food: {} for user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        food.setIsDeleted(true);
        foodRepository.save(food);

        log.info("Food deleted successfully: {}", foodId);
    }

    /**
     * 詳細栄養情報ありの食品を取得
     */
    public List<FoodResponse> getDetailedFoods(Long userId) {
        log.info("Getting detailed foods for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<Food> foods = foodRepository.findByUserAndIsDetailedTrueAndIsDeletedFalseOrderByFoodNameAsc(user);

        return foods.stream()
                .map(this::mapToFoodResponse)
                .collect(Collectors.toList());
    }

    /**
     * 食品詳細栄養情報を作成
     */
    @Transactional
    public FoodDetailResponse createFoodDetail(Long userId, Long foodId, FoodDetailRequest request) {
        log.info("Creating food detail for food: {}, user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        if (foodDetailRepository.existsByFood(food)) {
            throw new BadRequestException("この食品には既に詳細栄養情報が登録されています");
        }

        FoodDetail foodDetail = FoodDetail.builder()
                .food(food)
                .vitaminA(request.getVitaminA())
                .vitaminB1(request.getVitaminB1())
                .vitaminB2(request.getVitaminB2())
                .vitaminB6(request.getVitaminB6())
                .vitaminB12(request.getVitaminB12())
                .vitaminC(request.getVitaminC())
                .vitaminD(request.getVitaminD())
                .vitaminE(request.getVitaminE())
                .vitaminK(request.getVitaminK())
                .calcium(request.getCalcium())
                .iron(request.getIron())
                .magnesium(request.getMagnesium())
                .zinc(request.getZinc())
                .build();

        FoodDetail savedFoodDetail = foodDetailRepository.save(foodDetail);

        // 食品のisDetailedフラグを更新
        food.setIsDetailed(true);
        foodRepository.save(food);

        log.info("Food detail created successfully for food: {}", foodId);

        return mapToFoodDetailResponse(savedFoodDetail);
    }

    /**
     * 食品詳細栄養情報を更新
     */
    @Transactional
    public FoodDetailResponse updateFoodDetail(Long userId, Long foodId, FoodDetailRequest request) {
        log.info("Updating food detail for food: {}, user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        FoodDetail foodDetail = foodDetailRepository.findByFood(food)
                .orElseThrow(() -> new ResourceNotFoundException("食品詳細栄養情報が見つかりません"));

        foodDetail.setVitaminA(request.getVitaminA());
        foodDetail.setVitaminB1(request.getVitaminB1());
        foodDetail.setVitaminB2(request.getVitaminB2());
        foodDetail.setVitaminB6(request.getVitaminB6());
        foodDetail.setVitaminB12(request.getVitaminB12());
        foodDetail.setVitaminC(request.getVitaminC());
        foodDetail.setVitaminD(request.getVitaminD());
        foodDetail.setVitaminE(request.getVitaminE());
        foodDetail.setVitaminK(request.getVitaminK());
        foodDetail.setCalcium(request.getCalcium());
        foodDetail.setIron(request.getIron());
        foodDetail.setMagnesium(request.getMagnesium());
        foodDetail.setZinc(request.getZinc());

        FoodDetail updatedFoodDetail = foodDetailRepository.save(foodDetail);

        log.info("Food detail updated successfully for food: {}", foodId);

        return mapToFoodDetailResponse(updatedFoodDetail);
    }

    /**
     * 食品詳細栄養情報を取得
     */
    public FoodDetailResponse getFoodDetail(Long userId, Long foodId) {
        log.info("Getting food detail for food: {}, user: {}", foodId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(foodId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));

        FoodDetail foodDetail = foodDetailRepository.findByFood(food)
                .orElseThrow(() -> new ResourceNotFoundException("食品詳細栄養情報が見つかりません"));

        return mapToFoodDetailResponse(foodDetail);
    }

    /**
     * Food エンティティを FoodResponse に変換
     */
    private FoodResponse mapToFoodResponse(Food food) {
        return FoodResponse.builder()
                .id(food.getId())
                .foodName(food.getFoodName())
                .servingSize(food.getServingSize())
                .servingUnit(food.getServingUnit())
                .calories(food.getCalories())
                .protein(food.getProtein())
                .fat(food.getFat())
                .carbohydrate(food.getCarbohydrate())
                .dietaryFiber(food.getDietaryFiber())
                .salt(food.getSalt())
                .isDetailed(food.getIsDetailed())
                .createdAt(food.getCreatedAt())
                .updatedAt(food.getUpdatedAt())
                .build();
    }

    /**
     * FoodDetail エンティティを FoodDetailResponse に変換
     */
    private FoodDetailResponse mapToFoodDetailResponse(FoodDetail foodDetail) {
        return FoodDetailResponse.builder()
                .id(foodDetail.getId())
                .foodId(foodDetail.getFood().getId())
                .vitaminA(foodDetail.getVitaminA())
                .vitaminB1(foodDetail.getVitaminB1())
                .vitaminB2(foodDetail.getVitaminB2())
                .vitaminB6(foodDetail.getVitaminB6())
                .vitaminB12(foodDetail.getVitaminB12())
                .vitaminC(foodDetail.getVitaminC())
                .vitaminD(foodDetail.getVitaminD())
                .vitaminE(foodDetail.getVitaminE())
                .vitaminK(foodDetail.getVitaminK())
                .calcium(foodDetail.getCalcium())
                .iron(foodDetail.getIron())
                .magnesium(foodDetail.getMagnesium())
                .zinc(foodDetail.getZinc())
                .createdAt(foodDetail.getCreatedAt())
                .updatedAt(foodDetail.getUpdatedAt())
                .build();
    }
}
