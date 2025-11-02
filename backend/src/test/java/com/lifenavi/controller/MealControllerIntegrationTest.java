package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.MealItemRequest;
import com.lifenavi.dto.MealRecordRequest;
import com.lifenavi.entity.*;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.entity.enums.MealType;
import com.lifenavi.repository.*;
import com.lifenavi.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MealControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private MealRecordRepository mealRecordRepository;

    @Autowired
    private MealItemRepository mealItemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String jwtToken;
    private User testUser;
    private Food testFood;

    @BeforeEach
    void setUp() {
        // テストユーザーを作成
        testUser = User.builder()
                .email("test@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .username("testuser")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();
        testUser = userRepository.save(testUser);

        // テスト食品を作成
        testFood = Food.builder()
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
        testFood = foodRepository.save(testFood);

        // JWTトークンを生成
        jwtToken = jwtTokenProvider.generateToken(testUser.getId(), testUser.getEmail());
    }

    @Test
    void createMealRecord_成功() throws Exception {
        // Given
        MealRecordRequest request = MealRecordRequest.builder()
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .build();

        // When & Then
        mockMvc.perform(post("/api/meals")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mealType").value("BREAKFAST"))
                .andExpect(jsonPath("$.mealTypeName").value("朝食"))
                .andExpect(jsonPath("$.totalCalories").value(0));
    }

    @Test
    void getMealRecordById_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        MealItem mealItem = MealItem.builder()
                .mealRecord(mealRecord)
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
        mealItemRepository.save(mealItem);

        // When & Then
        mockMvc.perform(get("/api/meals/" + mealRecord.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mealRecord.getId()))
                .andExpect(jsonPath("$.mealType").value("BREAKFAST"))
                .andExpect(jsonPath("$.mealItems", hasSize(1)))
                .andExpect(jsonPath("$.totalCalories").value(252));
    }

    @Test
    void getMealRecordsByDate_成功() throws Exception {
        // Given
        LocalDateTime now = LocalDateTime.now();
        MealRecord breakfast = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(now.withHour(8))
                .isDeleted(false)
                .build();
        mealRecordRepository.save(breakfast);

        MealRecord lunch = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.LUNCH)
                .recordedAt(now.withHour(12))
                .isDeleted(false)
                .build();
        mealRecordRepository.save(lunch);

        // When & Then
        mockMvc.perform(get("/api/meals/date/" + now.toLocalDate())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].mealType", containsInAnyOrder("BREAKFAST", "LUNCH")));
    }

    @Test
    void deleteMealRecord_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        // When & Then
        mockMvc.perform(delete("/api/meals/" + mealRecord.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void addMealItem_登録済み食品から_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        MealItemRequest request = MealItemRequest.builder()
                .foodId(testFood.getId())
                .itemName("白米")
                .quantity(new BigDecimal("150"))
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .dietaryFiber(new BigDecimal("0.5"))
                .salt(BigDecimal.ZERO)
                .build();

        // When & Then
        mockMvc.perform(post("/api/meals/" + mealRecord.getId() + "/items")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemName").value("白米"))
                .andExpect(jsonPath("$.foodId").value(testFood.getId()))
                .andExpect(jsonPath("$.isCustom").value(false))
                .andExpect(jsonPath("$.calories").value(252));
    }

    @Test
    void addMealItem_カスタム入力_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.LUNCH)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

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

        // When & Then
        mockMvc.perform(post("/api/meals/" + mealRecord.getId() + "/items")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemName").value("自家製チャーハン"))
                .andExpect(jsonPath("$.foodId").isEmpty())
                .andExpect(jsonPath("$.isCustom").value(true))
                .andExpect(jsonPath("$.calories").value(500));
    }

    @Test
    void updateMealItem_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        MealItem mealItem = MealItem.builder()
                .mealRecord(mealRecord)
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
        mealItem = mealItemRepository.save(mealItem);

        MealItemRequest request = MealItemRequest.builder()
                .foodId(testFood.getId())
                .itemName("白米")
                .quantity(new BigDecimal("200"))  // 量を変更
                .calories(new BigDecimal("336"))
                .protein(new BigDecimal("5.1"))
                .fat(new BigDecimal("0.7"))
                .carbohydrate(new BigDecimal("74.3"))
                .dietaryFiber(new BigDecimal("0.7"))
                .salt(BigDecimal.ZERO)
                .build();

        // When & Then
        mockMvc.perform(put("/api/meals/" + mealRecord.getId() + "/items/" + mealItem.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(200))
                .andExpect(jsonPath("$.calories").value(336));
    }

    @Test
    void deleteMealItem_成功() throws Exception {
        // Given
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        MealItem mealItem = MealItem.builder()
                .mealRecord(mealRecord)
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
        mealItem = mealItemRepository.save(mealItem);

        // When & Then
        mockMvc.perform(delete("/api/meals/" + mealRecord.getId() + "/items/" + mealItem.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getNutritionSummary_成功() throws Exception {
        // Given
        LocalDateTime now = LocalDateTime.now();
        MealRecord mealRecord = MealRecord.builder()
                .user(testUser)
                .mealType(MealType.BREAKFAST)
                .recordedAt(now)
                .isDeleted(false)
                .build();
        mealRecord = mealRecordRepository.save(mealRecord);

        MealItem item1 = MealItem.builder()
                .mealRecord(mealRecord)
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
        mealItemRepository.save(item1);

        MealItem item2 = MealItem.builder()
                .mealRecord(mealRecord)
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
        mealItemRepository.save(item2);

        // When & Then
        mockMvc.perform(get("/api/meals/summary/" + now.toLocalDate())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value(now.toLocalDate().toString()))
                .andExpect(jsonPath("$.totalCalories").value(352))
                .andExpect(jsonPath("$.totalProtein").value(12.1))
                .andExpect(jsonPath("$.mealCount").value(1));
    }

    @Test
    void createMealRecord_未認証でエラー() throws Exception {
        // Given
        MealRecordRequest request = MealRecordRequest.builder()
                .mealType(MealType.BREAKFAST)
                .recordedAt(LocalDateTime.now())
                .build();

        // When & Then
        mockMvc.perform(post("/api/meals")
                        // Authorizationヘッダーなし
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
