package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.Food;
import com.lifenavi.entity.FoodDetail;
import com.lifenavi.entity.User;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.FoodDetailRepository;
import com.lifenavi.repository.FoodRepository;
import com.lifenavi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodServiceTest {

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private FoodDetailRepository foodDetailRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FoodService foodService;

    private User testUser;
    private Food testFood;
    private FoodDetail testFoodDetail;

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

        testFoodDetail = FoodDetail.builder()
                .id(1L)
                .food(testFood)
                .vitaminA(new BigDecimal("0"))
                .vitaminB1(new BigDecimal("0.02"))
                .vitaminB2(new BigDecimal("0.01"))
                .calcium(new BigDecimal("5"))
                .iron(new BigDecimal("0.2"))
                .build();
    }

    @Test
    void createFood_成功() {
        // Given
        FoodRequest request = FoodRequest.builder()
                .foodName("白米")
                .servingSize(new BigDecimal("150"))
                .servingUnit("g")
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .dietaryFiber(new BigDecimal("0.5"))
                .salt(BigDecimal.ZERO)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.save(any(Food.class))).thenReturn(testFood);

        // When
        FoodResponse response = foodService.createFood(1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getFoodName()).isEqualTo("白米");
        assertThat(response.getCalories()).isEqualTo(new BigDecimal("252"));
        verify(foodRepository, times(1)).save(any(Food.class));
    }

    @Test
    void createFood_ユーザー不存在でエラー() {
        // Given
        FoodRequest request = FoodRequest.builder()
                .foodName("白米")
                .servingSize(new BigDecimal("150"))
                .servingUnit("g")
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> foodService.createFood(999L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("ユーザーが見つかりません");
    }

    @Test
    void getFoodById_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));

        // When
        FoodResponse response = foodService.getFoodById(1L, 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFoodName()).isEqualTo("白米");
    }

    @Test
    void getFoodById_食品不存在でエラー() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(999L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> foodService.getFoodById(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("食品が見つかりません");
    }

    @Test
    void getAllFoods_成功() {
        // Given
        Food food2 = Food.builder()
                .id(2L)
                .user(testUser)
                .foodName("鶏むね肉")
                .servingSize(new BigDecimal("100"))
                .servingUnit("g")
                .calories(new BigDecimal("108"))
                .protein(new BigDecimal("22.3"))
                .fat(new BigDecimal("1.5"))
                .carbohydrate(BigDecimal.ZERO)
                .dietaryFiber(BigDecimal.ZERO)
                .salt(new BigDecimal("0.1"))
                .isDetailed(false)
                .isDeleted(false)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByUserAndIsDeletedFalseOrderByCreatedAtDesc(testUser))
                .thenReturn(Arrays.asList(testFood, food2));

        // When
        List<FoodResponse> responses = foodService.getAllFoods(1L);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getFoodName()).isEqualTo("白米");
        assertThat(responses.get(1).getFoodName()).isEqualTo("鶏むね肉");
    }

    @Test
    void searchFoods_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByUserAndFoodNameContainingAndIsDeletedFalseOrderByFoodNameAsc(testUser, "米"))
                .thenReturn(Arrays.asList(testFood));

        // When
        List<FoodResponse> responses = foodService.searchFoods(1L, "米");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getFoodName()).isEqualTo("白米");
    }

    @Test
    void updateFood_成功() {
        // Given
        FoodRequest request = FoodRequest.builder()
                .foodName("玄米")
                .servingSize(new BigDecimal("150"))
                .servingUnit("g")
                .calories(new BigDecimal("248"))
                .protein(new BigDecimal("4.2"))
                .fat(new BigDecimal("1.5"))
                .carbohydrate(new BigDecimal("51.3"))
                .dietaryFiber(new BigDecimal("2.1"))
                .salt(BigDecimal.ZERO)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodRepository.save(any(Food.class))).thenReturn(testFood);

        // When
        FoodResponse response = foodService.updateFood(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(foodRepository, times(1)).save(any(Food.class));
    }

    @Test
    void deleteFood_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodRepository.save(any(Food.class))).thenReturn(testFood);

        // When
        foodService.deleteFood(1L, 1L);

        // Then
        verify(foodRepository, times(1)).save(any(Food.class));
    }

    @Test
    void createFoodDetail_成功() {
        // Given
        FoodDetailRequest request = FoodDetailRequest.builder()
                .vitaminA(new BigDecimal("0"))
                .vitaminB1(new BigDecimal("0.02"))
                .vitaminB2(new BigDecimal("0.01"))
                .calcium(new BigDecimal("5"))
                .iron(new BigDecimal("0.2"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodDetailRepository.existsByFood(testFood)).thenReturn(false);
        when(foodDetailRepository.save(any(FoodDetail.class))).thenReturn(testFoodDetail);
        when(foodRepository.save(any(Food.class))).thenReturn(testFood);

        // When
        FoodDetailResponse response = foodService.createFoodDetail(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getVitaminB1()).isEqualTo(new BigDecimal("0.02"));
        verify(foodDetailRepository, times(1)).save(any(FoodDetail.class));
        verify(foodRepository, times(1)).save(any(Food.class));
    }

    @Test
    void createFoodDetail_既存詳細情報ありでエラー() {
        // Given
        FoodDetailRequest request = FoodDetailRequest.builder()
                .vitaminA(new BigDecimal("0"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodDetailRepository.existsByFood(testFood)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> foodService.createFoodDetail(1L, 1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("この食品には既に詳細栄養情報が登録されています");
    }

    @Test
    void updateFoodDetail_成功() {
        // Given
        FoodDetailRequest request = FoodDetailRequest.builder()
                .vitaminA(new BigDecimal("1"))
                .vitaminB1(new BigDecimal("0.03"))
                .vitaminB2(new BigDecimal("0.02"))
                .calcium(new BigDecimal("6"))
                .iron(new BigDecimal("0.3"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodDetailRepository.findByFood(testFood)).thenReturn(Optional.of(testFoodDetail));
        when(foodDetailRepository.save(any(FoodDetail.class))).thenReturn(testFoodDetail);

        // When
        FoodDetailResponse response = foodService.updateFoodDetail(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(foodDetailRepository, times(1)).save(any(FoodDetail.class));
    }

    @Test
    void getFoodDetail_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodDetailRepository.findByFood(testFood)).thenReturn(Optional.of(testFoodDetail));

        // When
        FoodDetailResponse response = foodService.getFoodDetail(1L, 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getFoodId()).isEqualTo(1L);
        assertThat(response.getVitaminB1()).isEqualTo(new BigDecimal("0.02"));
    }

    @Test
    void getFoodDetail_詳細情報不存在でエラー() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(foodRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testFood));
        when(foodDetailRepository.findByFood(testFood)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> foodService.getFoodDetail(1L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("食品詳細栄養情報が見つかりません");
    }
}
