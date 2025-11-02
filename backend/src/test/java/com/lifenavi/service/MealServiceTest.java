package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.entity.enums.MealType;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealServiceTest {

    @Mock
    private MealRecordRepository mealRecordRepository;

    @Mock
    private MealItemRepository mealItemRepository;

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MealService mealService;

    private User testUser;
    private Food testFood;
    private MealRecord testMealRecord;
    private MealItem testMealItem;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("testuser")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        testFood = Food.builder()
                .id(1L)
                .user(testUser)
                .foodName("白米")
                .servingSize(new BigDecimal("150"))
                .servingUnit("g")
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .dietaryFiber(new BigDecimal("0.5"))
                .salt(BigDecimal.ZERO)
                .isDetailed(false)
                .isDeleted(false)
                .build();

        testMealRecord = MealRecord.builder()
                .id(1L)
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        testMealItem = MealItem.builder()
                .id(1L)
                .mealRecord(testMealRecord)
                .food(testFood)
                .itemName("白米")
                .quantity(new BigDecimal("150"))
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .dietaryFiber(new BigDecimal("0.5"))
                .salt(BigDecimal.ZERO)
                .isCustom(false)
                .build();
    }

    @Test
    void createMealRecord_成功() {
        // Given
        MealRecordRequest request = MealRecordRequest.builder()
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.save(any(MealRecord.class))).thenReturn(testMealRecord);
        when(mealItemRepository.findByMealRecordOrderByCreatedAtAsc(any(MealRecord.class)))
                .thenReturn(Arrays.asList());

        // When
        MealRecordResponse response = mealService.createMealRecord(1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getMealType()).isEqualTo(MealType.BREAKFAST);
        verify(mealRecordRepository, times(1)).save(any(MealRecord.class));
    }

    @Test
    void createMealRecord_ユーザー不存在でエラー() {
        // Given
        MealRecordRequest request = MealRecordRequest.builder()
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> mealService.createMealRecord(999L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("ユーザーが見つかりません");
    }

    @Test
    void getMealRecordById_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealItemRepository.findByMealRecordOrderByCreatedAtAsc(testMealRecord))
                .thenReturn(Arrays.asList(testMealItem));

        // When
        MealRecordResponse response = mealService.getMealRecordById(1L, 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getMealItems()).hasSize(1);
        assertThat(response.getTotalCalories()).isEqualTo(new BigDecimal("252"));
    }

    @Test
    void getMealRecordById_食事記録不存在でエラー() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(999L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> mealService.getMealRecordById(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("食事記録が見つかりません");
    }

    @Test
    void getMealRecordsByDateRange_成功() {
        // Given
        LocalDateTime startDate = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 1, 31, 23, 59);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByUserAndRecordedAtBetweenAndIsDeletedFalseOrderByRecordedAtAsc(
                testUser, startDate, endDate))
                .thenReturn(Arrays.asList(testMealRecord));
        when(mealItemRepository.findByMealRecordOrderByCreatedAtAsc(any(MealRecord.class)))
                .thenReturn(Arrays.asList(testMealItem));

        // When
        List<MealRecordResponse> responses = mealService.getMealRecordsByDateRange(1L, startDate, endDate);

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getMealType()).isEqualTo(MealType.BREAKFAST);
    }

    @Test
    void getMealRecordsByDate_成功() {
        // Given
        LocalDate date = LocalDate.of(2025, 1, 1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByUserAndDate(eq(testUser), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testMealRecord));
        when(mealItemRepository.findByMealRecordOrderByCreatedAtAsc(any(MealRecord.class)))
                .thenReturn(Arrays.asList(testMealItem));

        // When
        List<MealRecordResponse> responses = mealService.getMealRecordsByDate(1L, date);

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void deleteMealRecord_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealRecordRepository.save(any(MealRecord.class))).thenReturn(testMealRecord);

        // When
        mealService.deleteMealRecord(1L, 1L);

        // Then
        verify(mealRecordRepository, times(1)).save(any(MealRecord.class));
    }

    @Test
    void addMealItem_登録済み食品から追加_成功() {
        // Given
        MealItemRequest request = MealItemRequest.builder()
                .foodId(1L)
                .itemName("白米")
                .quantity(new BigDecimal("150"))
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .dietaryFiber(new BigDecimal("0.5"))
                .salt(BigDecimal.ZERO)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(mealItemRepository.save(any(MealItem.class))).thenReturn(testMealItem);

        // When
        MealItemResponse response = mealService.addMealItem(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getItemName()).isEqualTo("白米");
        assertThat(response.getIsCustom()).isFalse();
        verify(mealItemRepository, times(1)).save(any(MealItem.class));
    }

    @Test
    void addMealItem_カスタム入力_成功() {
        // Given
        MealItemRequest request = MealItemRequest.builder()
                .foodId(null)  // カスタム入力
                .itemName("自家製チャーハン")
                .quantity(new BigDecimal("250"))
                .calories(new BigDecimal("500"))
                .protein(new BigDecimal("15"))
                .fat(new BigDecimal("20"))
                .carbohydrate(new BigDecimal("60"))
                .dietaryFiber(new BigDecimal("2"))
                .salt(new BigDecimal("2"))
                .build();

        MealItem customMealItem = MealItem.builder()
                .id(2L)
                .mealRecord(testMealRecord)
                .food(null)
                .itemName("自家製チャーハン")
                .quantity(new BigDecimal("250"))
                .calories(new BigDecimal("500"))
                .protein(new BigDecimal("15"))
                .fat(new BigDecimal("20"))
                .carbohydrate(new BigDecimal("60"))
                .dietaryFiber(new BigDecimal("2"))
                .salt(new BigDecimal("2"))
                .isCustom(true)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealItemRepository.save(any(MealItem.class))).thenReturn(customMealItem);

        // When
        MealItemResponse response = mealService.addMealItem(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getItemName()).isEqualTo("自家製チャーハン");
        assertThat(response.getIsCustom()).isTrue();
        verify(mealItemRepository, times(1)).save(any(MealItem.class));
    }

    @Test
    void updateMealItem_成功() {
        // Given
        MealItemRequest request = MealItemRequest.builder()
                .foodId(1L)
                .itemName("白米")
                .quantity(new BigDecimal("200"))
                .calories(new BigDecimal("336"))
                .protein(new BigDecimal("5.1"))
                .fat(new BigDecimal("0.7"))
                .carbohydrate(new BigDecimal("74.3"))
                .dietaryFiber(new BigDecimal("0.7"))
                .salt(BigDecimal.ZERO)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealItemRepository.findById(1L)).thenReturn(Optional.of(testMealItem));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(mealItemRepository.save(any(MealItem.class))).thenReturn(testMealItem);

        // When
        MealItemResponse response = mealService.updateMealItem(1L, 1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(mealItemRepository, times(1)).save(any(MealItem.class));
    }

    @Test
    void updateMealItem_食事項目が別の食事記録に属する場合エラー() {
        // Given
        MealRecord differentMealRecord = MealRecord.builder()
                .id(2L)
                .user(testUser)
                .mealType(MealType.LUNCH)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        MealItem differentMealItem = MealItem.builder()
                .id(2L)
                .mealRecord(differentMealRecord)
                .itemName("別の食事")
                .quantity(new BigDecimal("100"))
                .calories(new BigDecimal("100"))
                .protein(new BigDecimal("5"))
                .fat(new BigDecimal("3"))
                .carbohydrate(new BigDecimal("10"))
                .dietaryFiber(BigDecimal.ZERO)
                .salt(BigDecimal.ZERO)
                .isCustom(true)
                .build();

        MealItemRequest request = MealItemRequest.builder()
                .foodId(null)
                .itemName("更新")
                .quantity(new BigDecimal("100"))
                .calories(new BigDecimal("100"))
                .protein(new BigDecimal("5"))
                .fat(new BigDecimal("3"))
                .carbohydrate(new BigDecimal("10"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealItemRepository.findById(2L)).thenReturn(Optional.of(differentMealItem));

        // When & Then
        assertThatThrownBy(() -> mealService.updateMealItem(1L, 1L, 2L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("この食事項目は指定された食事記録に属していません");
    }

    @Test
    void deleteMealItem_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testMealRecord));
        when(mealItemRepository.findById(1L)).thenReturn(Optional.of(testMealItem));

        // When
        mealService.deleteMealItem(1L, 1L, 1L);

        // Then
        verify(mealItemRepository, times(1)).delete(testMealItem);
    }

    @Test
    void getNutritionSummary_成功() {
        // Given
        LocalDate date = LocalDate.of(2025, 1, 1);

        MealItem item2 = MealItem.builder()
                .id(2L)
                .mealRecord(testMealRecord)
                .itemName("納豆")
                .quantity(new BigDecimal("50"))
                .calories(new BigDecimal("100"))
                .protein(new BigDecimal("8.3"))
                .fat(new BigDecimal("5"))
                .carbohydrate(new BigDecimal("6.1"))
                .dietaryFiber(new BigDecimal("3.4"))
                .salt(BigDecimal.ZERO)
                .isCustom(true)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(mealRecordRepository.findByUserAndRecordedAtBetweenAndIsDeletedFalseOrderByRecordedAtAsc(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testMealRecord));
        when(mealItemRepository.findByMealRecordOrderByCreatedAtAsc(testMealRecord))
                .thenReturn(Arrays.asList(testMealItem, item2));

        // When
        NutritionSummaryResponse response = mealService.getNutritionSummary(1L, date);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getDate()).isEqualTo(date);
        assertThat(response.getTotalCalories()).isEqualTo(new BigDecimal("352"));  // 252 + 100
        assertThat(response.getTotalProtein()).isEqualTo(new BigDecimal("12.1"));  // 3.8 + 8.3
        assertThat(response.getMealCount()).isEqualTo(1);
    }
}
