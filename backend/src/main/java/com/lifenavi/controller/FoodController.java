package com.lifenavi.controller;

import com.lifenavi.dto.*;
import com.lifenavi.service.FoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 食品管理Controller
 */
@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
public class FoodController {

    private final FoodService foodService;

    /**
     * 食品を作成
     */
    @PostMapping
    public ResponseEntity<FoodResponse> createFood(
            @Valid @RequestBody FoodRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodResponse response = foodService.createFood(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 食品IDで取得
     */
    @GetMapping("/{id}")
    public ResponseEntity<FoodResponse> getFoodById(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodResponse response = foodService.getFoodById(userId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * ユーザーの全食品を取得
     */
    @GetMapping
    public ResponseEntity<List<FoodResponse>> getAllFoods(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<FoodResponse> response = foodService.getAllFoods(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 食品名で検索
     */
    @GetMapping("/search")
    public ResponseEntity<List<FoodResponse>> searchFoods(
            @RequestParam String keyword,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<FoodResponse> response = foodService.searchFoods(userId, keyword);
        return ResponseEntity.ok(response);
    }

    /**
     * 詳細栄養情報ありの食品を取得
     */
    @GetMapping("/detailed")
    public ResponseEntity<List<FoodResponse>> getDetailedFoods(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        List<FoodResponse> response = foodService.getDetailedFoods(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 食品を更新
     */
    @PutMapping("/{id}")
    public ResponseEntity<FoodResponse> updateFood(
            @PathVariable Long id,
            @Valid @RequestBody FoodRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodResponse response = foodService.updateFood(userId, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 食品を削除
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFood(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        foodService.deleteFood(userId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 食品詳細栄養情報を作成
     */
    @PostMapping("/{id}/details")
    public ResponseEntity<FoodDetailResponse> createFoodDetail(
            @PathVariable Long id,
            @Valid @RequestBody FoodDetailRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodDetailResponse response = foodService.createFoodDetail(userId, id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 食品詳細栄養情報を更新
     */
    @PutMapping("/{id}/details")
    public ResponseEntity<FoodDetailResponse> updateFoodDetail(
            @PathVariable Long id,
            @Valid @RequestBody FoodDetailRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodDetailResponse response = foodService.updateFoodDetail(userId, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 食品詳細栄養情報を取得
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<FoodDetailResponse> getFoodDetail(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        FoodDetailResponse response = foodService.getFoodDetail(userId, id);
        return ResponseEntity.ok(response);
    }
}
