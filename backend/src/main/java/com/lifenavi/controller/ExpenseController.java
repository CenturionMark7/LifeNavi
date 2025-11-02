package com.lifenavi.controller;

import com.lifenavi.dto.*;
import com.lifenavi.service.CategoryService;
import com.lifenavi.service.CsvImportService;
import com.lifenavi.service.ExpenseService;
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
 * 支出管理Controller
 */
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;
    private final CsvImportService csvImportService;

    // ========== 支出管理 ==========

    /**
     * 支出を作成
     */
    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseResponse response = expenseService.createExpense(username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 支出を更新
     */
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseResponse response = expenseService.updateExpense(username, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 支出を削除
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        expenseService.deleteExpense(username, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 支出を取得
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseResponse response = expenseService.getExpenseById(username, id);
        return ResponseEntity.ok(response);
    }

    /**
     * 全支出を取得
     */
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseResponse> responses = expenseService.getAllExpenses(username);
        return ResponseEntity.ok(responses);
    }

    /**
     * 日付範囲で支出を取得
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseResponse> responses = expenseService.getExpensesByDateRange(username, startDate, endDate);
        return ResponseEntity.ok(responses);
    }

    /**
     * カテゴリ別に支出を取得
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByCategory(
            @PathVariable Long categoryId,
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseResponse> responses = expenseService.getExpensesByCategory(username, categoryId);
        return ResponseEntity.ok(responses);
    }

    /**
     * 年月で支出を取得
     */
    @GetMapping("/year/{year}/month/{month}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByYearAndMonth(
            @PathVariable int year,
            @PathVariable int month,
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseResponse> responses = expenseService.getExpensesByYearAndMonth(username, year, month);
        return ResponseEntity.ok(responses);
    }

    /**
     * 月次サマリーを取得
     */
    @GetMapping("/summary/year/{year}/month/{month}")
    public ResponseEntity<MonthlySummaryResponse> getMonthlySummary(
            @PathVariable int year,
            @PathVariable int month,
            Authentication authentication) {
        String username = authentication.getName();
        MonthlySummaryResponse response = expenseService.getMonthlySummary(username, year, month);
        return ResponseEntity.ok(response);
    }

    // ========== カテゴリ管理 ==========

    /**
     * カテゴリを作成
     */
    @PostMapping("/categories")
    public ResponseEntity<ExpenseCategoryResponse> createCategory(
            @Valid @RequestBody ExpenseCategoryRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseCategoryResponse response = categoryService.createCategory(username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * カテゴリを更新
     */
    @PutMapping("/categories/{id}")
    public ResponseEntity<ExpenseCategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseCategoryRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseCategoryResponse response = categoryService.updateCategory(username, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * カテゴリを削除
     */
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        categoryService.deleteCategory(username, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * カテゴリを取得
     */
    @GetMapping("/categories/{id}")
    public ResponseEntity<ExpenseCategoryResponse> getCategoryById(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseCategoryResponse response = categoryService.getCategoryById(username, id);
        return ResponseEntity.ok(response);
    }

    /**
     * 全カテゴリを取得
     */
    @GetMapping("/categories")
    public ResponseEntity<List<ExpenseCategoryResponse>> getAllCategories(
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseCategoryResponse> responses = categoryService.getAllCategories(username);
        return ResponseEntity.ok(responses);
    }

    // ========== 項目管理 ==========

    /**
     * 項目を作成
     */
    @PostMapping("/items")
    public ResponseEntity<ExpenseItemResponse> createItem(
            @Valid @RequestBody ExpenseItemRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseItemResponse response = categoryService.createItem(username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 項目を更新
     */
    @PutMapping("/items/{id}")
    public ResponseEntity<ExpenseItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseItemRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseItemResponse response = categoryService.updateItem(username, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 項目を削除
     */
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        categoryService.deleteItem(username, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 項目を取得
     */
    @GetMapping("/items/{id}")
    public ResponseEntity<ExpenseItemResponse> getItemById(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        ExpenseItemResponse response = categoryService.getItemById(username, id);
        return ResponseEntity.ok(response);
    }

    /**
     * 全項目を取得
     */
    @GetMapping("/items")
    public ResponseEntity<List<ExpenseItemResponse>> getAllItems(
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseItemResponse> responses = categoryService.getAllItems(username);
        return ResponseEntity.ok(responses);
    }

    /**
     * カテゴリ別に項目を取得
     */
    @GetMapping("/items/category/{categoryId}")
    public ResponseEntity<List<ExpenseItemResponse>> getItemsByCategory(
            @PathVariable Long categoryId,
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseItemResponse> responses = categoryService.getItemsByCategory(username, categoryId);
        return ResponseEntity.ok(responses);
    }

    /**
     * 項目名で検索
     */
    @GetMapping("/items/search")
    public ResponseEntity<List<ExpenseItemResponse>> searchItems(
            @RequestParam String keyword,
            Authentication authentication) {
        String username = authentication.getName();
        List<ExpenseItemResponse> responses = categoryService.searchItems(username, keyword);
        return ResponseEntity.ok(responses);
    }

    // ========== CSVインポート ==========

    /**
     * CSVをインポート
     */
    @PostMapping("/import/csv")
    public ResponseEntity<CsvImportResponse> importCsv(
            @Valid @RequestBody CsvImportRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        CsvImportResponse response = csvImportService.importCsv(username, request);
        return ResponseEntity.ok(response);
    }
}
