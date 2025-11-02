package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.BodyMeasurement;
import com.lifenavi.entity.FitnessGoal;
import com.lifenavi.entity.User;
import com.lifenavi.entity.UserProfile;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.BodyMeasurementRepository;
import com.lifenavi.repository.FitnessGoalRepository;
import com.lifenavi.repository.UserProfileRepository;
import com.lifenavi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 身体データ・目標管理サービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BodyDataService {

    private final BodyMeasurementRepository bodyMeasurementRepository;
    private final FitnessGoalRepository fitnessGoalRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    /**
     * 身体測定を記録
     */
    @Transactional
    public BodyMeasurementResponse recordMeasurement(Long userId, BodyMeasurementRequest request) {
        log.info("Recording body measurement for user: {}, date: {}", userId, request.getMeasuredDate());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        // BMIを計算
        BigDecimal bmi = calculateBMI(request.getHeight(), request.getWeight());

        // 除脂肪体重を計算（体脂肪率が入力されている場合）
        BigDecimal leanBodyMass = calculateLeanBodyMass(request.getWeight(), request.getBodyFatPercentage());

        BodyMeasurement bodyMeasurement = BodyMeasurement.builder()
                .user(user)
                .measuredDate(request.getMeasuredDate())
                .measuredAt(request.getMeasuredDate().atStartOfDay())
                .height(request.getHeight())
                .weight(request.getWeight())
                .bodyFatPercentage(request.getBodyFatPercentage())
                .leanBodyMass(leanBodyMass)
                .bmi(bmi)
                .memo(request.getMemo())
                .build();

        BodyMeasurement savedMeasurement = bodyMeasurementRepository.save(bodyMeasurement);
        log.info("Body measurement recorded successfully: {}", savedMeasurement.getId());

        return mapToBodyMeasurementResponse(savedMeasurement);
    }

    /**
     * 身体測定を更新
     */
    @Transactional
    public BodyMeasurementResponse updateMeasurement(Long userId, Long measurementId, BodyMeasurementRequest request) {
        log.info("Updating body measurement: {} for user: {}", measurementId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findByIdAndUser(measurementId, user)
                .orElseThrow(() -> new ResourceNotFoundException("身体測定データが見つかりません"));

        // BMIを再計算
        BigDecimal bmi = calculateBMI(request.getHeight(), request.getWeight());

        // 除脂肪体重を再計算
        BigDecimal leanBodyMass = calculateLeanBodyMass(request.getWeight(), request.getBodyFatPercentage());

        bodyMeasurement.setMeasuredDate(request.getMeasuredDate());
        bodyMeasurement.setMeasuredAt(request.getMeasuredDate().atStartOfDay());
        bodyMeasurement.setHeight(request.getHeight());
        bodyMeasurement.setWeight(request.getWeight());
        bodyMeasurement.setBodyFatPercentage(request.getBodyFatPercentage());
        bodyMeasurement.setLeanBodyMass(leanBodyMass);
        bodyMeasurement.setBmi(bmi);
        bodyMeasurement.setMemo(request.getMemo());

        BodyMeasurement updatedMeasurement = bodyMeasurementRepository.save(bodyMeasurement);
        log.info("Body measurement updated successfully: {}", updatedMeasurement.getId());

        return mapToBodyMeasurementResponse(updatedMeasurement);
    }

    /**
     * 身体測定IDで取得
     */
    public BodyMeasurementResponse getMeasurementById(Long userId, Long measurementId) {
        log.info("Getting body measurement: {} for user: {}", measurementId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findByIdAndUser(measurementId, user)
                .orElseThrow(() -> new ResourceNotFoundException("身体測定データが見つかりません"));

        return mapToBodyMeasurementResponse(bodyMeasurement);
    }

    /**
     * 最新の身体測定を取得
     */
    public BodyMeasurementResponse getLatestMeasurement(Long userId) {
        log.info("Getting latest body measurement for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        BodyMeasurement bodyMeasurement = bodyMeasurementRepository
                .findFirstByUserOrderByMeasuredDateDesc(user)
                .orElseThrow(() -> new ResourceNotFoundException("身体測定データが見つかりません"));

        return mapToBodyMeasurementResponse(bodyMeasurement);
    }

    /**
     * 測定履歴を取得
     */
    public List<BodyMeasurementResponse> getMeasurementHistory(Long userId, LocalDate startDate, LocalDate endDate) {
        log.info("Getting measurement history for user: {} from {} to {}", userId, startDate, endDate);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<BodyMeasurement> measurements = bodyMeasurementRepository
                .findByUserAndMeasuredDateBetweenOrderByMeasuredDateAsc(user, startDate, endDate);

        return measurements.stream()
                .map(this::mapToBodyMeasurementResponse)
                .collect(Collectors.toList());
    }

    /**
     * 身体測定を削除
     */
    @Transactional
    public void deleteMeasurement(Long userId, Long measurementId) {
        log.info("Deleting body measurement: {} for user: {}", measurementId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findByIdAndUser(measurementId, user)
                .orElseThrow(() -> new ResourceNotFoundException("身体測定データが見つかりません"));

        bodyMeasurementRepository.delete(bodyMeasurement);
        log.info("Body measurement deleted successfully: {}", measurementId);
    }

    /**
     * フィットネス目標を設定
     */
    @Transactional
    public FitnessGoalResponse setFitnessGoal(Long userId, FitnessGoalRequest request) {
        log.info("Setting fitness goal for user: {}, goalType: {}", userId, request.getGoalType());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        // 開始日が目標日より前であることを確認
        if (request.getStartDate().isAfter(request.getTargetDate())) {
            throw new BadRequestException("開始日は目標日より前でなければなりません");
        }

        // 既存のアクティブな目標を非アクティブにする
        fitnessGoalRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(user)
                .forEach(goal -> {
                    goal.setIsActive(false);
                    fitnessGoalRepository.save(goal);
                });

        FitnessGoal fitnessGoal = FitnessGoal.builder()
                .user(user)
                .goalType(request.getGoalType())
                .targetWeight(request.getTargetWeight())
                .targetBodyFatPercentage(request.getTargetBodyFatPercentage())
                .startDate(request.getStartDate())
                .targetDate(request.getTargetDate())
                .startedAt(request.getStartDate().atStartOfDay())
                .dailyCalorieTarget(request.getDailyCalorieTarget())
                .isActive(true)
                .notes(request.getNotes())
                .build();

        FitnessGoal savedGoal = fitnessGoalRepository.save(fitnessGoal);
        log.info("Fitness goal set successfully: {}", savedGoal.getId());

        return mapToFitnessGoalResponse(savedGoal);
    }

    /**
     * フィットネス目標を更新
     */
    @Transactional
    public FitnessGoalResponse updateFitnessGoal(Long userId, Long goalId, FitnessGoalRequest request) {
        log.info("Updating fitness goal: {} for user: {}", goalId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        FitnessGoal fitnessGoal = fitnessGoalRepository.findByIdAndUser(goalId, user)
                .orElseThrow(() -> new ResourceNotFoundException("フィットネス目標が見つかりません"));

        // 開始日が目標日より前であることを確認
        if (request.getStartDate().isAfter(request.getTargetDate())) {
            throw new BadRequestException("開始日は目標日より前でなければなりません");
        }

        fitnessGoal.setGoalType(request.getGoalType());
        fitnessGoal.setTargetWeight(request.getTargetWeight());
        fitnessGoal.setTargetBodyFatPercentage(request.getTargetBodyFatPercentage());
        fitnessGoal.setStartDate(request.getStartDate());
        fitnessGoal.setTargetDate(request.getTargetDate());
        fitnessGoal.setStartedAt(request.getStartDate().atStartOfDay());
        fitnessGoal.setDailyCalorieTarget(request.getDailyCalorieTarget());
        fitnessGoal.setNotes(request.getNotes());

        FitnessGoal updatedGoal = fitnessGoalRepository.save(fitnessGoal);
        log.info("Fitness goal updated successfully: {}", updatedGoal.getId());

        return mapToFitnessGoalResponse(updatedGoal);
    }

    /**
     * 現在のアクティブな目標を取得
     */
    public FitnessGoalResponse getCurrentGoal(Long userId) {
        log.info("Getting current fitness goal for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        FitnessGoal fitnessGoal = fitnessGoalRepository
                .findFirstByUserAndIsActiveTrueOrderByCreatedAtDesc(user)
                .orElseThrow(() -> new ResourceNotFoundException("アクティブなフィットネス目標が見つかりません"));

        return mapToFitnessGoalResponse(fitnessGoal);
    }

    /**
     * 全目標履歴を取得
     */
    public List<FitnessGoalResponse> getGoalHistory(Long userId) {
        log.info("Getting goal history for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        List<FitnessGoal> goals = fitnessGoalRepository.findByUserOrderByCreatedAtDesc(user);

        return goals.stream()
                .map(this::mapToFitnessGoalResponse)
                .collect(Collectors.toList());
    }

    /**
     * 目標を非アクティブ化
     */
    @Transactional
    public void deactivateGoal(Long userId, Long goalId) {
        log.info("Deactivating fitness goal: {} for user: {}", goalId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        FitnessGoal fitnessGoal = fitnessGoalRepository.findByIdAndUser(goalId, user)
                .orElseThrow(() -> new ResourceNotFoundException("フィットネス目標が見つかりません"));

        fitnessGoal.setIsActive(false);
        fitnessGoalRepository.save(fitnessGoal);

        log.info("Fitness goal deactivated successfully: {}", goalId);
    }

    /**
     * BMIを計算
     */
    private BigDecimal calculateBMI(BigDecimal height, BigDecimal weight) {
        if (height == null || height.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        // BMI = 体重(kg) / (身長(cm) / 100)^2
        BigDecimal heightInMeters = height.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal bmi = weight.divide(
                heightInMeters.multiply(heightInMeters),
                2,
                RoundingMode.HALF_UP
        );

        return bmi;
    }

    /**
     * 除脂肪体重を計算
     * LBM = 体重(kg) × (1 - 体脂肪率/100)
     */
    private BigDecimal calculateLeanBodyMass(BigDecimal weight, BigDecimal bodyFatPercentage) {
        if (weight == null || bodyFatPercentage == null) {
            return null;
        }

        // 除脂肪体重 = 体重 × (1 - 体脂肪率/100)
        BigDecimal fatRatio = bodyFatPercentage.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal leanRatio = BigDecimal.ONE.subtract(fatRatio);
        BigDecimal leanBodyMass = weight.multiply(leanRatio).setScale(2, RoundingMode.HALF_UP);

        return leanBodyMass;
    }

    /**
     * BodyMeasurement エンティティを BodyMeasurementResponse に変換
     */
    private BodyMeasurementResponse mapToBodyMeasurementResponse(BodyMeasurement bodyMeasurement) {
        return BodyMeasurementResponse.builder()
                .id(bodyMeasurement.getId())
                .measuredDate(bodyMeasurement.getMeasuredDate())
                .height(bodyMeasurement.getHeight())
                .weight(bodyMeasurement.getWeight())
                .bodyFatPercentage(bodyMeasurement.getBodyFatPercentage())
                .leanBodyMass(bodyMeasurement.getLeanBodyMass())
                .bmi(bodyMeasurement.getBmi())
                .memo(bodyMeasurement.getMemo())
                .createdAt(bodyMeasurement.getCreatedAt())
                .updatedAt(bodyMeasurement.getUpdatedAt())
                .build();
    }

    /**
     * FitnessGoal エンティティを FitnessGoalResponse に変換
     */
    private FitnessGoalResponse mapToFitnessGoalResponse(FitnessGoal fitnessGoal) {
        return FitnessGoalResponse.builder()
                .id(fitnessGoal.getId())
                .goalType(fitnessGoal.getGoalType())
                .goalTypeName(fitnessGoal.getGoalType().getDisplayName())
                .targetWeight(fitnessGoal.getTargetWeight())
                .targetBodyFatPercentage(fitnessGoal.getTargetBodyFatPercentage())
                .startDate(fitnessGoal.getStartDate())
                .targetDate(fitnessGoal.getTargetDate())
                .dailyCalorieTarget(fitnessGoal.getDailyCalorieTarget())
                .isActive(fitnessGoal.getIsActive())
                .notes(fitnessGoal.getNotes())
                .createdAt(fitnessGoal.getCreatedAt())
                .updatedAt(fitnessGoal.getUpdatedAt())
                .build();
    }
}
