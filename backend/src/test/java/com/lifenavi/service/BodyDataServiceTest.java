package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.entity.enums.GoalType;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BodyDataServiceTest {

    @Mock
    private BodyMeasurementRepository bodyMeasurementRepository;

    @Mock
    private FitnessGoalRepository fitnessGoalRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private BodyDataService bodyDataService;

    private User testUser;
    private UserProfile testUserProfile;
    private BodyMeasurement testBodyMeasurement;
    private FitnessGoal testFitnessGoal;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("testuser")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        testUserProfile = UserProfile.builder()
                .id(1L)
                .user(testUser)
                .height(new BigDecimal("175"))
                .build();

        testBodyMeasurement = BodyMeasurement.builder()
                .id(1L)
                .user(testUser)
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bodyFatPercentage(new BigDecimal("15"))
                .muscleMassPercentage(new BigDecimal("40"))
                .bmi(new BigDecimal("22.86"))
                .memo("Test memo")
                .build();

        testFitnessGoal = FitnessGoal.builder()
                .id(1L)
                .user(testUser)
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .targetBodyFatPercentage(new BigDecimal("12"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .isActive(true)
                .notes("Test goal")
                .build();
    }

    @Test
    void recordMeasurement_成功() {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .bodyFatPercentage(new BigDecimal("15"))
                .muscleMassPercentage(new BigDecimal("40"))
                .memo("Test memo")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userProfileRepository.findByUser(testUser)).thenReturn(Optional.of(testUserProfile));
        when(bodyMeasurementRepository.save(any(BodyMeasurement.class))).thenReturn(testBodyMeasurement);

        // When
        BodyMeasurementResponse response = bodyDataService.recordMeasurement(1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getWeight()).isEqualTo(new BigDecimal("70"));
        assertThat(response.getBmi()).isEqualTo(new BigDecimal("22.86"));
        verify(bodyMeasurementRepository, times(1)).save(any(BodyMeasurement.class));
    }

    @Test
    void recordMeasurement_ユーザー不存在でエラー() {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bodyDataService.recordMeasurement(999L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("ユーザーが見つかりません");
    }

    @Test
    void recordMeasurement_プロフィール不存在でエラー() {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("70"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userProfileRepository.findByUser(testUser)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bodyDataService.recordMeasurement(1L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("ユーザープロフィールが見つかりません");
    }

    @Test
    void updateMeasurement_成功() {
        // Given
        BodyMeasurementRequest request = BodyMeasurementRequest.builder()
                .measuredDate(LocalDate.now())
                .weight(new BigDecimal("72"))
                .bodyFatPercentage(new BigDecimal("16"))
                .muscleMassPercentage(new BigDecimal("39"))
                .memo("Updated memo")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userProfileRepository.findByUser(testUser)).thenReturn(Optional.of(testUserProfile));
        when(bodyMeasurementRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(testBodyMeasurement));
        when(bodyMeasurementRepository.save(any(BodyMeasurement.class))).thenReturn(testBodyMeasurement);

        // When
        BodyMeasurementResponse response = bodyDataService.updateMeasurement(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(bodyMeasurementRepository, times(1)).save(any(BodyMeasurement.class));
    }

    @Test
    void getMeasurementById_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bodyMeasurementRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(testBodyMeasurement));

        // When
        BodyMeasurementResponse response = bodyDataService.getMeasurementById(1L, 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getWeight()).isEqualTo(new BigDecimal("70"));
    }

    @Test
    void getMeasurementById_測定データ不存在でエラー() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bodyMeasurementRepository.findByIdAndUser(999L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bodyDataService.getMeasurementById(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("身体測定データが見つかりません");
    }

    @Test
    void getLatestMeasurement_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bodyMeasurementRepository.findFirstByUserOrderByMeasuredDateDesc(testUser))
                .thenReturn(Optional.of(testBodyMeasurement));

        // When
        BodyMeasurementResponse response = bodyDataService.getLatestMeasurement(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getWeight()).isEqualTo(new BigDecimal("70"));
    }

    @Test
    void getMeasurementHistory_成功() {
        // Given
        LocalDate startDate = LocalDate.now().minusMonths(1);
        LocalDate endDate = LocalDate.now();

        BodyMeasurement measurement2 = BodyMeasurement.builder()
                .id(2L)
                .user(testUser)
                .measuredDate(LocalDate.now().minusDays(7))
                .weight(new BigDecimal("71"))
                .bmi(new BigDecimal("23.18"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bodyMeasurementRepository.findByUserAndMeasuredDateBetweenOrderByMeasuredDateAsc(
                testUser, startDate, endDate))
                .thenReturn(Arrays.asList(measurement2, testBodyMeasurement));

        // When
        List<BodyMeasurementResponse> responses = bodyDataService.getMeasurementHistory(1L, startDate, endDate);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getWeight()).isEqualTo(new BigDecimal("71"));
        assertThat(responses.get(1).getWeight()).isEqualTo(new BigDecimal("70"));
    }

    @Test
    void deleteMeasurement_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bodyMeasurementRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(testBodyMeasurement));

        // When
        bodyDataService.deleteMeasurement(1L, 1L);

        // Then
        verify(bodyMeasurementRepository, times(1)).delete(testBodyMeasurement);
    }

    @Test
    void setFitnessGoal_成功() {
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

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(testUser))
                .thenReturn(Arrays.asList());
        when(fitnessGoalRepository.save(any(FitnessGoal.class))).thenReturn(testFitnessGoal);

        // When
        FitnessGoalResponse response = bodyDataService.setFitnessGoal(1L, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getGoalType()).isEqualTo(GoalType.WEIGHT_LOSS);
        assertThat(response.getTargetWeight()).isEqualTo(new BigDecimal("65"));
        verify(fitnessGoalRepository, times(1)).save(any(FitnessGoal.class));
    }

    @Test
    void setFitnessGoal_開始日が目標日より後の場合エラー() {
        // Given
        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now().plusMonths(3))
                .targetDate(LocalDate.now())
                .dailyCalorieTarget(new BigDecimal("2000"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThatThrownBy(() -> bodyDataService.setFitnessGoal(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("開始日は目標日より前でなければなりません");
    }

    @Test
    void setFitnessGoal_既存のアクティブ目標を非アクティブ化() {
        // Given
        FitnessGoal existingGoal = FitnessGoal.builder()
                .id(2L)
                .user(testUser)
                .goalType(GoalType.MAINTENANCE)
                .targetWeight(new BigDecimal("70"))
                .startDate(LocalDate.now().minusMonths(1))
                .targetDate(LocalDate.now().plusMonths(2))
                .dailyCalorieTarget(new BigDecimal("2200"))
                .isActive(true)
                .build();

        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.WEIGHT_LOSS)
                .targetWeight(new BigDecimal("65"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2000"))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(testUser))
                .thenReturn(Arrays.asList(existingGoal));
        when(fitnessGoalRepository.save(any(FitnessGoal.class))).thenReturn(testFitnessGoal);

        // When
        bodyDataService.setFitnessGoal(1L, request);

        // Then
        verify(fitnessGoalRepository, times(2)).save(any(FitnessGoal.class));
        // 既存の目標が非アクティブ化され、新しい目標が保存される
    }

    @Test
    void updateFitnessGoal_成功() {
        // Given
        FitnessGoalRequest request = FitnessGoalRequest.builder()
                .goalType(GoalType.MUSCLE_GAIN)
                .targetWeight(new BigDecimal("75"))
                .targetBodyFatPercentage(new BigDecimal("10"))
                .startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusMonths(6))
                .dailyCalorieTarget(new BigDecimal("2500"))
                .notes("Updated goal")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(testFitnessGoal));
        when(fitnessGoalRepository.save(any(FitnessGoal.class))).thenReturn(testFitnessGoal);

        // When
        FitnessGoalResponse response = bodyDataService.updateFitnessGoal(1L, 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(fitnessGoalRepository, times(1)).save(any(FitnessGoal.class));
    }

    @Test
    void getCurrentGoal_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findFirstByUserAndIsActiveTrueOrderByCreatedAtDesc(testUser))
                .thenReturn(Optional.of(testFitnessGoal));

        // When
        FitnessGoalResponse response = bodyDataService.getCurrentGoal(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getIsActive()).isTrue();
    }

    @Test
    void getCurrentGoal_アクティブな目標不存在でエラー() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findFirstByUserAndIsActiveTrueOrderByCreatedAtDesc(testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bodyDataService.getCurrentGoal(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("アクティブなフィットネス目標が見つかりません");
    }

    @Test
    void getGoalHistory_成功() {
        // Given
        FitnessGoal goal2 = FitnessGoal.builder()
                .id(2L)
                .user(testUser)
                .goalType(GoalType.MAINTENANCE)
                .targetWeight(new BigDecimal("70"))
                .startDate(LocalDate.now().minusMonths(6))
                .targetDate(LocalDate.now().minusMonths(3))
                .dailyCalorieTarget(new BigDecimal("2200"))
                .isActive(false)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findByUserOrderByCreatedAtDesc(testUser))
                .thenReturn(Arrays.asList(testFitnessGoal, goal2));

        // When
        List<FitnessGoalResponse> responses = bodyDataService.getGoalHistory(1L);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getIsActive()).isTrue();
        assertThat(responses.get(1).getIsActive()).isFalse();
    }

    @Test
    void deactivateGoal_成功() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(fitnessGoalRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(testFitnessGoal));
        when(fitnessGoalRepository.save(any(FitnessGoal.class))).thenReturn(testFitnessGoal);

        // When
        bodyDataService.deactivateGoal(1L, 1L);

        // Then
        verify(fitnessGoalRepository, times(1)).save(any(FitnessGoal.class));
    }
}
