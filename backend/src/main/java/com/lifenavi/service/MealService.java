package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 食事記録サービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MealService {

    private final MealRecordRepository mealRecordRepository;
    private final MealItemRepository mealItemRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;

    /**
     * 食事記録を作成
     */
    @Transactional
    public MealRecordResponse createMealRecord(Long userId, MealRecordRequest request) {
        log.info("Creating meal record for user: {}, mealType: {}", userId, request.getMealType());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = MealRecord.builder()
                .user(user)
                .mealType(request.getMealType())
                .recordedAt(request.getRecordedAt())
                .notes(request.getNotes())
                .isDeleted(false)
                .build();

        MealRecord savedMealRecord = mealRecordRepository.save(mealRecord);
        log.info("Meal record created successfully: {}", savedMealRecord.getId());

        return mapToMealRecordResponse(savedMealRecord);
    }

    /**
     * 食事記録IDで取得
     */
    public MealRecordResponse getMealRecordById(Long userId, Long mealRecordId) {
        log.info("Getting meal record by id: {} for user: {}", mealRecordId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = mealRecordRepository.findByIdAndUserAndIsDeletedFalse(mealRecordId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食事記録が見つかりません"));

        return mapToMealRecordResponse(mealRecord);
    }

    /**
     * 日付範囲で食事記録を取得
     */
    public List<MealRecordResponse> getMealRecordsByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting meal records for user: {} from {} to {}", userId, startDate, endDate);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<MealRecord> mealRecords = mealRecordRepository
                .findByUserAndRecordedAtBetweenAndIsDeletedFalseOrderByRecordedAtAsc(user, startDate, endDate);

        return mealRecords.stream()
                .map(this::mapToMealRecordResponse)
                .collect(Collectors.toList());
    }

    /**
     * 特定日の食事記録を取得
     */
    public List<MealRecordResponse> getMealRecordsByDate(Long userId, LocalDate date) {
        log.info("Getting meal records for user: {} on date: {}", userId, date);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        LocalDateTime dateTime = date.atStartOfDay();
        List<MealRecord> mealRecords = mealRecordRepository.findByUserAndDate(user, dateTime);

        return mealRecords.stream()
                .map(this::mapToMealRecordResponse)
                .collect(Collectors.toList());
    }

    /**
     * 食事記録を削除（論理削除）
     */
    @Transactional
    public void deleteMealRecord(Long userId, Long mealRecordId) {
        log.info("Deleting meal record: {} for user: {}", mealRecordId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = mealRecordRepository.findByIdAndUserAndIsDeletedFalse(mealRecordId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食事記録が見つかりません"));

        mealRecord.setIsDeleted(true);
        mealRecordRepository.save(mealRecord);

        log.info("Meal record deleted successfully: {}", mealRecordId);
    }

    /**
     * 食事項目を追加
     */
    @Transactional
    public MealItemResponse addMealItem(Long userId, Long mealRecordId, MealItemRequest request) {
        log.info("Adding meal item to meal record: {} for user: {}", mealRecordId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = mealRecordRepository.findByIdAndUserAndIsDeletedFalse(mealRecordId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食事記録が見つかりません"));

        MealItem.MealItemBuilder mealItemBuilder = MealItem.builder()
                .mealRecord(mealRecord)
                .itemName(request.getItemName())
                .quantity(request.getQuantity())
                .calories(request.getCalories())
                .protein(request.getProtein())
                .fat(request.getFat())
                .carbohydrate(request.getCarbohydrate())
                .dietaryFiber(request.getDietaryFiber() != null ? request.getDietaryFiber() : BigDecimal.ZERO)
                .salt(request.getSalt() != null ? request.getSalt() : BigDecimal.ZERO);

        // 登録済み食品から選択する場合
        if (request.getFoodId() != null) {
            Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(request.getFoodId(), user)
                    .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));
            mealItemBuilder.food(food).isCustom(false);
        } else {
            mealItemBuilder.isCustom(true);
        }

        MealItem mealItem = mealItemBuilder.build();
        MealItem savedMealItem = mealItemRepository.save(mealItem);

        log.info("Meal item added successfully: {}", savedMealItem.getId());

        return mapToMealItemResponse(savedMealItem);
    }

    /**
     * 食事項目を更新
     */
    @Transactional
    public MealItemResponse updateMealItem(Long userId, Long mealRecordId, Long mealItemId, MealItemRequest request) {
        log.info("Updating meal item: {} in meal record: {} for user: {}", mealItemId, mealRecordId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = mealRecordRepository.findByIdAndUserAndIsDeletedFalse(mealRecordId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食事記録が見つかりません"));

        MealItem mealItem = mealItemRepository.findById(mealItemId)
                .orElseThrow(() -> new ResourceNotFoundException("食事項目が見つかりません"));

        if (!mealItem.getMealRecord().getId().equals(mealRecord.getId())) {
            throw new BadRequestException("この食事項目は指定された食事記録に属していません");
        }

        mealItem.setItemName(request.getItemName());
        mealItem.setQuantity(request.getQuantity());
        mealItem.setCalories(request.getCalories());
        mealItem.setProtein(request.getProtein());
        mealItem.setFat(request.getFat());
        mealItem.setCarbohydrate(request.getCarbohydrate());
        mealItem.setDietaryFiber(request.getDietaryFiber() != null ? request.getDietaryFiber() : BigDecimal.ZERO);
        mealItem.setSalt(request.getSalt() != null ? request.getSalt() : BigDecimal.ZERO);

        // 登録済み食品の変更
        if (request.getFoodId() != null) {
            Food food = foodRepository.findByIdAndUserAndIsDeletedFalse(request.getFoodId(), user)
                    .orElseThrow(() -> new ResourceNotFoundException("食品が見つかりません"));
            mealItem.setFood(food);
            mealItem.setIsCustom(false);
        } else {
            mealItem.setFood(null);
            mealItem.setIsCustom(true);
        }

        MealItem updatedMealItem = mealItemRepository.save(mealItem);

        log.info("Meal item updated successfully: {}", updatedMealItem.getId());

        return mapToMealItemResponse(updatedMealItem);
    }

    /**
     * 食事項目を削除
     */
    @Transactional
    public void deleteMealItem(Long userId, Long mealRecordId, Long mealItemId) {
        log.info("Deleting meal item: {} from meal record: {} for user: {}", mealItemId, mealRecordId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        MealRecord mealRecord = mealRecordRepository.findByIdAndUserAndIsDeletedFalse(mealRecordId, user)
                .orElseThrow(() -> new ResourceNotFoundException("食事記録が見つかりません"));

        MealItem mealItem = mealItemRepository.findById(mealItemId)
                .orElseThrow(() -> new ResourceNotFoundException("食事項目が見つかりません"));

        if (!mealItem.getMealRecord().getId().equals(mealRecord.getId())) {
            throw new BadRequestException("この食事項目は指定された食事記録に属していません");
        }

        mealItemRepository.delete(mealItem);

        log.info("Meal item deleted successfully: {}", mealItemId);
    }

    /**
     * 栄養サマリーを取得
     */
    public NutritionSummaryResponse getNutritionSummary(Long userId, LocalDate date) {
        log.info("Getting nutrition summary for user: {} on date: {}", userId, date);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<MealRecord> mealRecords = mealRecordRepository
                .findByUserAndRecordedAtBetweenAndIsDeletedFalseOrderByRecordedAtAsc(user, startOfDay, endOfDay);

        BigDecimal totalCalories = BigDecimal.ZERO;
        BigDecimal totalProtein = BigDecimal.ZERO;
        BigDecimal totalFat = BigDecimal.ZERO;
        BigDecimal totalCarbohydrate = BigDecimal.ZERO;
        BigDecimal totalDietaryFiber = BigDecimal.ZERO;
        BigDecimal totalSalt = BigDecimal.ZERO;

        for (MealRecord mealRecord : mealRecords) {
            List<MealItem> mealItems = mealItemRepository.findByMealRecordOrderByCreatedAtAsc(mealRecord);
            for (MealItem mealItem : mealItems) {
                totalCalories = totalCalories.add(mealItem.getCalories());
                totalProtein = totalProtein.add(mealItem.getProtein());
                totalFat = totalFat.add(mealItem.getFat());
                totalCarbohydrate = totalCarbohydrate.add(mealItem.getCarbohydrate());
                totalDietaryFiber = totalDietaryFiber.add(mealItem.getDietaryFiber());
                totalSalt = totalSalt.add(mealItem.getSalt());
            }
        }

        return NutritionSummaryResponse.builder()
                .date(date)
                .totalCalories(totalCalories)
                .totalProtein(totalProtein)
                .totalFat(totalFat)
                .totalCarbohydrate(totalCarbohydrate)
                .totalDietaryFiber(totalDietaryFiber)
                .totalSalt(totalSalt)
                .mealCount(mealRecords.size())
                .build();
    }

    /**
     * MealRecord エンティティを MealRecordResponse に変換
     */
    private MealRecordResponse mapToMealRecordResponse(MealRecord mealRecord) {
        List<MealItem> mealItems = mealItemRepository.findByMealRecordOrderByCreatedAtAsc(mealRecord);

        BigDecimal totalCalories = BigDecimal.ZERO;
        BigDecimal totalProtein = BigDecimal.ZERO;
        BigDecimal totalFat = BigDecimal.ZERO;
        BigDecimal totalCarbohydrate = BigDecimal.ZERO;
        BigDecimal totalDietaryFiber = BigDecimal.ZERO;
        BigDecimal totalSalt = BigDecimal.ZERO;

        for (MealItem mealItem : mealItems) {
            totalCalories = totalCalories.add(mealItem.getCalories());
            totalProtein = totalProtein.add(mealItem.getProtein());
            totalFat = totalFat.add(mealItem.getFat());
            totalCarbohydrate = totalCarbohydrate.add(mealItem.getCarbohydrate());
            totalDietaryFiber = totalDietaryFiber.add(mealItem.getDietaryFiber());
            totalSalt = totalSalt.add(mealItem.getSalt());
        }

        List<MealItemResponse> mealItemResponses = mealItems.stream()
                .map(this::mapToMealItemResponse)
                .collect(Collectors.toList());

        return MealRecordResponse.builder()
                .id(mealRecord.getId())
                .mealType(mealRecord.getMealType())
                .mealTypeName(mealRecord.getMealType().getDisplayName())
                .recordedAt(mealRecord.getRecordedAt())
                .notes(mealRecord.getNotes())
                .mealItems(mealItemResponses)
                .foods(mealItemResponses) // フロントエンド互換性のためのエイリアス
                .totalCalories(totalCalories)
                .totalProtein(totalProtein)
                .totalFat(totalFat)
                .totalCarbohydrate(totalCarbohydrate)
                .totalDietaryFiber(totalDietaryFiber)
                .totalSalt(totalSalt)
                .createdAt(mealRecord.getCreatedAt())
                .updatedAt(mealRecord.getUpdatedAt())
                .build();
    }

    /**
     * MealItem エンティティを MealItemResponse に変換
     */
    private MealItemResponse mapToMealItemResponse(MealItem mealItem) {
        return MealItemResponse.builder()
                .id(mealItem.getId())
                .foodId(mealItem.getFood() != null ? mealItem.getFood().getId() : null)
                .itemName(mealItem.getItemName())
                .quantity(mealItem.getQuantity())
                .calories(mealItem.getCalories())
                .protein(mealItem.getProtein())
                .fat(mealItem.getFat())
                .carbohydrate(mealItem.getCarbohydrate())
                .dietaryFiber(mealItem.getDietaryFiber())
                .salt(mealItem.getSalt())
                .isCustom(mealItem.getIsCustom())
                .createdAt(mealItem.getCreatedAt())
                .updatedAt(mealItem.getUpdatedAt())
                .build();
    }
}
