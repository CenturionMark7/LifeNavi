package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.FoodDetailRequest;
import com.lifenavi.dto.FoodRequest;
import com.lifenavi.entity.Food;
import com.lifenavi.entity.User;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.repository.FoodRepository;
import com.lifenavi.repository.UserRepository;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FoodControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String jwtToken;
    private User testUser;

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

        // JWTトークンを生成
        jwtToken = jwtTokenProvider.generateToken(testUser.getId(), testUser.getEmail());
    }

    @Test
    void createFood_成功() throws Exception {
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

        // When & Then
        mockMvc.perform(post("/api/foods")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.foodName").value("白米"))
                .andExpect(jsonPath("$.calories").value(252))
                .andExpect(jsonPath("$.protein").value(3.8))
                .andExpect(jsonPath("$.isDetailed").value(false));
    }

    @Test
    void createFood_バリデーションエラー() throws Exception {
        // Given
        FoodRequest request = FoodRequest.builder()
                .foodName("")  // 空の食品名（エラー）
                .servingSize(new BigDecimal("150"))
                .servingUnit("g")
                .calories(new BigDecimal("252"))
                .protein(new BigDecimal("3.8"))
                .fat(new BigDecimal("0.5"))
                .carbohydrate(new BigDecimal("55.7"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/foods")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFoodById_成功() throws Exception {
        // Given
        Food food = Food.builder()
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
        food = foodRepository.save(food);

        // When & Then
        mockMvc.perform(get("/api/foods/" + food.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(food.getId()))
                .andExpect(jsonPath("$.foodName").value("白米"));
    }

    @Test
    void getAllFoods_成功() throws Exception {
        // Given
        Food food1 = Food.builder()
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
        foodRepository.save(food1);

        Food food2 = Food.builder()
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
        foodRepository.save(food2);

        // When & Then
        mockMvc.perform(get("/api/foods")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].foodName", containsInAnyOrder("白米", "鶏むね肉")));
    }

    @Test
    void searchFoods_成功() throws Exception {
        // Given
        Food food = Food.builder()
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
        foodRepository.save(food);

        // When & Then
        mockMvc.perform(get("/api/foods/search")
                        .param("keyword", "米")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].foodName").value("白米"));
    }

    @Test
    void updateFood_成功() throws Exception {
        // Given
        Food food = Food.builder()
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
        food = foodRepository.save(food);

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

        // When & Then
        mockMvc.perform(put("/api/foods/" + food.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.foodName").value("玄米"))
                .andExpect(jsonPath("$.calories").value(248));
    }

    @Test
    void deleteFood_成功() throws Exception {
        // Given
        Food food = Food.builder()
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
        food = foodRepository.save(food);

        // When & Then
        mockMvc.perform(delete("/api/foods/" + food.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void createFoodDetail_成功() throws Exception {
        // Given
        Food food = Food.builder()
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
        food = foodRepository.save(food);

        FoodDetailRequest request = FoodDetailRequest.builder()
                .vitaminA(new BigDecimal("0"))
                .vitaminB1(new BigDecimal("0.02"))
                .vitaminB2(new BigDecimal("0.01"))
                .calcium(new BigDecimal("5"))
                .iron(new BigDecimal("0.2"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/foods/" + food.getId() + "/details")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.foodId").value(food.getId()))
                .andExpect(jsonPath("$.vitaminB1").value(0.02))
                .andExpect(jsonPath("$.calcium").value(5));
    }

    @Test
    void createFood_未認証でエラー() throws Exception {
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

        // When & Then
        mockMvc.perform(post("/api/foods")
                        // Authorizationヘッダーなし
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
