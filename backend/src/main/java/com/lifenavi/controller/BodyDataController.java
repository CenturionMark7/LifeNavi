package com.lifenavi.controller;

import com.lifenavi.dto.BodyMeasurementRequest;
import com.lifenavi.dto.BodyMeasurementResponse;
import com.lifenavi.dto.FitnessGoalRequest;
import com.lifenavi.dto.FitnessGoalResponse;
import com.lifenavi.service.BodyDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 身体データ・目標管理Controller
 */
@RestController
@RequestMapping("/api/body-data")
@RequiredArgsConstructor
public class BodyDataController {

    private final BodyDataService bodyDataService;

    /**
     * 身体測定を記録
     */
    @PostMapping("/measurements")
    public ResponseEntity<BodyMeasurementResponse> recordMeasurement(
            @Valid @RequestBody BodyMeasurementRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BodyMeasurementResponse response = bodyDataService.recordMeasurement(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 身体測定を更新
     */
    @PutMapping("/measurements/{id}")
    public ResponseEntity<BodyMeasurementResponse> updateMeasurement(
            @PathVariable Long id,
            @Valid @RequestBody BodyMeasurementRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BodyMeasurementResponse response = bodyDataService.updateMeasurement(userId, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 身体測定IDで取得
     */
    @GetMapping("/measurements/{id}")
    public ResponseEntity<BodyMeasurementResponse> getMeasurementById(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BodyMeasurementResponse response = bodyDataService.getMeasurementById(userId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * 最新の身体測定を取得
     */
    @GetMapping("/measurements/latest")
    public ResponseEntity<BodyMeasurementResponse> getLatestMeasurement(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BodyMeasurementResponse response = bodyDataService.getLatestMeasurement(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 測定履歴を取得
     */
    @GetMapping("/measurements/history")
    public ResponseEntity<List<BodyMeasurementResponse>> getMeasurementHistory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<BodyMeasurementResponse> response = bodyDataService.getMeasurementHistory(userId, startDate, endDate);
        return ResponseEntity.ok(response);
    }

    /**
     * 身体測定を削除
     */
    @DeleteMapping("/measurements/{id}")
    public ResponseEntity<Void> deleteMeasurement(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        bodyDataService.deleteMeasurement(userId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * フィットネス目標を設定
     */
    @PostMapping("/goals")
    public ResponseEntity<FitnessGoalResponse> setFitnessGoal(
            @Valid @RequestBody FitnessGoalRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FitnessGoalResponse response = bodyDataService.setFitnessGoal(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * フィットネス目標を更新
     */
    @PutMapping("/goals/{id}")
    public ResponseEntity<FitnessGoalResponse> updateFitnessGoal(
            @PathVariable Long id,
            @Valid @RequestBody FitnessGoalRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FitnessGoalResponse response = bodyDataService.updateFitnessGoal(userId, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 現在のアクティブな目標を取得
     */
    @GetMapping("/goals/current")
    public ResponseEntity<FitnessGoalResponse> getCurrentGoal(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FitnessGoalResponse response = bodyDataService.getCurrentGoal(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 全目標履歴を取得
     */
    @GetMapping("/goals/history")
    public ResponseEntity<List<FitnessGoalResponse>> getGoalHistory(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<FitnessGoalResponse> response = bodyDataService.getGoalHistory(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 目標を非アクティブ化
     */
    @PutMapping("/goals/{id}/deactivate")
    public ResponseEntity<Void> deactivateGoal(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        bodyDataService.deactivateGoal(userId, id);
        return ResponseEntity.noContent().build();
    }
}
