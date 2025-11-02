package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.BodyMeasurementRequest;
import com.lifenavi.dto.FitnessGoalRequest;
import com.lifenavi.entity.*;
import com.lifenavi.entity.enums.ActivityLevel;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.entity.enums.GoalType;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BodyDataControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private BodyMeasurementRepository bodyMeasurementRepository;

    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String jwtToken;
    private User testUser;
    private UserProfile testUserProfile;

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

        // ユーザープロフィールを作成
        testUserProfile = UserProfile.builder()
                .user(testUser)
                .height(new BigDecimal("175"))
                .activityLevel(ActivityLevel.MODERATE)
                .build();
        testUserProfile = userProfileRepository.save(testUserProfile);

        // JWTトークンを生成
        jwtToken = jwtTokenProvider.generateToken(testUser.getId(), testUser.getEmail());
    }

    @Test
    void recordMeasurement_成功() throws Exception {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bodyFatPercentage(new BigDecimal("15"))
                .muscleMassPercentage(new BigDecimal("40"))
                .memo("Test measurement")
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/measurements")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.weight").value(70))
                .andExpect(jsonPath("$.bodyFatPercentage").value(15))
                .andExpect(jsonPath("$.bmi").value(22.86));
    }

    @Test
    void recordMeasurement_バリデーションエラー() throws Exception {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("-1"))  // 負の値（エラー）
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/measurements")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMeasurement_成功() throws Exception {
        // Given
        BodyMeasurement measurement = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bodyFatPercentage(new BigDecimal("15"))
                .bmi(new BigDecimal("22.86"))
                .build();
        measurement = bodyMeasurementRepository.save(measurement);

        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("72"))
                .bodyFatPercentage(new BigDecimal("16"))
                .memo("Updated")
                .build();

        // When & Then
        mockMvc.perform(put("/api/body-data/measurements/" + measurement.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value(72))
                .andExpect(jsonPath("$.bodyFatPercentage").value(16));
    }

    @Test
    void getMeasurementById_成功() throws Exception {
        // Given
        BodyMeasurement measurement = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bmi(new BigDecimal("22.86"))
                .build();
        measurement = bodyMeasurementRepository.save(measurement);

        // When & Then
        mockMvc.perform(get("/api/body-data/measurements/" + measurement.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(measurement.getId()))
                .andExpect(jsonPath("$.weight").value(70));
    }

    @Test
    void getLatestMeasurement_成功() throws Exception {
        // Given
        BodyMeasurement measurement1 = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now().minusDays(7))
                .weight(new BigDecimal("71"))
                .bmi(new BigDecimal("23.18"))
                .build();
        bodyMeasurementRepository.save(measurement1);

        BodyMeasurement measurement2 = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bmi(new BigDecimal("22.86"))
                .build();
        bodyMeasurementRepository.save(measurement2);

        // When & Then
        mockMvc.perform(get("/api/body-data/measurements/latest")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value(70));
    }

    @Test
    void getMeasurementHistory_成功() throws Exception {
        // Given
        BodyMeasurement measurement1 = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now().minusDays(7))
                .weight(new BigDecimal("71"))
                .bmi(new BigDecimal("23.18"))
                .build();
        bodyMeasurementRepository.save(measurement1);

        BodyMeasurement measurement2 = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bmi(new BigDecimal("22.86"))
                .build();
        bodyMeasurementRepository.save(measurement2);

        LocalDate startDate = LocalDate.now().minusMonths(1);
        LocalDate endDate = LocalDate.now();

        // When & Then
        mockMvc.perform(get("/api/body-data/measurements/history")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].weight").value(71))
                .andExpect(jsonPath("$[1].weight").value(70));
    }

    @Test
    void deleteMeasurement_成功() throws Exception {
        // Given
        BodyMeasurement measurement = BodyMeasurement.builder()
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bmi(new BigDecimal("22.86"))
                .build();
        measurement = bodyMeasurementRepository.save(measurement);

        // When & Then
        mockMvc.perform(delete("/api/body-data/measurements/" + measurement.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void setFitnessGoal_成功() throws Exception {
        // Given
        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .targetBodyFatPercentage(new BigDecimal("12"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .notes("Test goal")
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/goals")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goalType").value("WEIGHT_LOSS"))
                .andExpect(jsonPath("$.goalTypeName").value("減量"))
                .andExpect(jsonPath("$.targetWeight").value(65))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void setFitnessGoal_開始日が目標日より後の場合エラー() throws Exception {
        // Given
        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now().plusMonths(3))
                .targetDate(LocalDate.now())
                .dailyCalorieTarget(new BigDecimal("2000"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/goals")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void setFitnessGoal_既存のアクティブ目標を非アクティブ化() throws Exception {
        // Given - 既存のアクティブな目標を作成
        FitnessGoal existingGoal = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.MAINTENANCE)
                .targetWeight(new BigDecimal("70"))
                .startDate(LocalDate.now().minusMonths(1))
                .targetDate(LocalDate.now().plusMonths(2))
                .dailyCalorieTarget(new BigDecimal("2200"))
                .isActive(true)
                .build();
        fitnessGoalRepository.save(existingGoal);

        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/goals")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goalType").value("WEIGHT_LOSS"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void updateFitnessGoal_成功() throws Exception {
        // Given
        FitnessGoal goal = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .isActive(true)
                .build();
        goal = fitnessGoalRepository.save(goal);

        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.MUSCLE_GAIN)
                .targetWeight(new BigDecimal("75"))
                .targetBodyFatPercentage(new BigDecimal("10"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(6))
                .dailyCalorieTarget(new BigDecimal("2500"))
                .notes("Updated goal")
                .build();

        // When & Then
        mockMvc.perform(put("/api/body-data/goals/" + goal.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalType").value("MUSCLE_GAIN"))
                .andExpect(jsonPath("$.targetWeight").value(75));
    }

    @Test
    void getCurrentGoal_成功() throws Exception {
        // Given
        FitnessGoal goal = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .isActive(true)
                .build();
        fitnessGoalRepository.save(goal);

        // When & Then
        mockMvc.perform(get("/api/body-data/goals/current")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalType").value("WEIGHT_LOSS"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void getGoalHistory_成功() throws Exception {
        // Given
        FitnessGoal goal1 = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.MAINTENANCE)
                .targetWeight(new BigDecimal("70"))
                .startDate(LocalDate.now().minusMonths(6))
                .targetDate(LocalDate.now().minusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2200"))
                .isActive(false)
                .build();
        fitnessGoalRepository.save(goal1);

        FitnessGoal goal2 = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .isActive(true)
                .build();
        fitnessGoalRepository.save(goal2);

        // When & Then
        mockMvc.perform(get("/api/body-data/goals/history")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].goalType", containsInAnyOrder("WEIGHT_LOSS", "MAINTENANCE")));
    }

    @Test
    void deactivateGoal_成功() throws Exception {
        // Given
        FitnessGoal goal = FitnessGoal.builder()
                .user(testUser)
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .isActive(true)
                .build();
        goal = fitnessGoalRepository.save(goal);

        // When & Then
        mockMvc.perform(put("/api/body-data/goals/" + goal.getId() + "/deactivate")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void recordMeasurement_未認証でエラー() throws Exception {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/body-data/measurements")
                        // Authorizationヘッダーなし
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
