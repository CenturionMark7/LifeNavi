package com.lifenavi.controller;

import com.lifenavi.dto.*;
import com.lifenavi.service.MealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 食事記録Controller
 */
@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    /**
     * 食事記録を作成
     */
    @PostMapping
    public ResponseEntity<MealRecordResponse> createMealRecord(
            @Valid @RequestBody MealRecordRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        MealRecordResponse response = mealService.createMealRecord(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 食事記録IDで取得
     */
    @GetMapping("/{id}")
    public ResponseEntity<MealRecordResponse> getMealRecordById(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        MealRecordResponse response = mealService.getMealRecordById(userId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * 日付範囲で食事記録を取得
     */
    @GetMapping
    public ResponseEntity<List<MealRecordResponse>> getMealRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<MealRecordResponse> response = mealService.getMealRecordsByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(response);
    }

    /**
     * 特定日の食事記録を取得
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<List<MealRecordResponse>> getMealRecordsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<MealRecordResponse> response = mealService.getMealRecordsByDate(userId, date);
        return ResponseEntity.ok(response);
    }

    /**
     * 食事記録を削除
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealRecord(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        mealService.deleteMealRecord(userId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 食事項目を追加
     */
    @PostMapping("/{mealRecordId}/items")
    public ResponseEntity<MealItemResponse> addMealItem(
            @PathVariable Long mealRecordId,
            @Valid @RequestBody MealItemRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        MealItemResponse response = mealService.addMealItem(userId, mealRecordId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 食事項目を更新
     */
    @PutMapping("/{mealRecordId}/items/{itemId}")
    public ResponseEntity<MealItemResponse> updateMealItem(
            @PathVariable Long mealRecordId,
            @PathVariable Long itemId,
            @Valid @RequestBody MealItemRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        MealItemResponse response = mealService.updateMealItem(userId, mealRecordId, itemId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 食事項目を削除
     */
    @DeleteMapping("/{mealRecordId}/items/{itemId}")
    public ResponseEntity<Void> deleteMealItem(
            @PathVariable Long mealRecordId,
            @PathVariable Long itemId,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        mealService.deleteMealItem(userId, mealRecordId, itemId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 栄養サマリーを取得
     */
    @GetMapping("/summary/{date}")
    public ResponseEntity<NutritionSummaryResponse> getNutritionSummary(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        NutritionSummaryResponse response = mealService.getNutritionSummary(userId, date);
        return ResponseEntity.ok(response);
    }
}
