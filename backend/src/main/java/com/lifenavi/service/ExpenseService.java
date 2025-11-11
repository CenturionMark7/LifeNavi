package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.Expense;
import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.ExpenseItem;
import com.lifenavi.entity.User;
import com.lifenavi.repository.ExpenseCategoryRepository;
import com.lifenavi.repository.ExpenseItemRepository;
import com.lifenavi.repository.ExpenseRepository;
import com.lifenavi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 支出管理Service
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final ExpenseItemRepository expenseItemRepository;
    private final UserRepository userRepository;

    /**
     * 支出を作成
     */
    @Transactional
    public ExpenseResponse createExpense(Long userId, ExpenseRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseItem item = null;
        ExpenseCategory category = null;

        // 明示的に項目IDが指定されている場合
        if (request.getItemId() != null) {
            item = expenseItemRepository.findByIdAndUserAndIsDeletedFalse(request.getItemId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定された支出項目が見つかりません"));
        }

        // 明示的にカテゴリIDが指定されている場合
        if (request.getCategoryId() != null) {
            category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(request.getCategoryId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));
        }

        Expense expense = Expense.builder()
                .user(user)
                .expenseDate(request.getExpenseDate())
                .item(item)
                .category(category)
                .description(request.getDescription())
                .amount(request.getAmount())
                .memo(request.getMemo())
                .build();

        Expense savedExpense = expenseRepository.save(expense);
        return mapToExpenseResponse(savedExpense);
    }

    /**
     * 支出を更新
     */
    @Transactional
    public ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        Expense expense = expenseRepository.findByIdAndUserAndIsDeletedFalse(expenseId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された支出が見つかりません"));

        ExpenseItem item = null;
        ExpenseCategory category = null;

        // 明示的に項目IDが指定されている場合
        if (request.getItemId() != null) {
            item = expenseItemRepository.findByIdAndUserAndIsDeletedFalse(request.getItemId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定された支出項目が見つかりません"));
        }

        // 明示的にカテゴリIDが指定されている場合
        if (request.getCategoryId() != null) {
            category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(request.getCategoryId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));
        }

        expense.setExpenseDate(request.getExpenseDate());
        expense.setItem(item);
        expense.setCategory(category);
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setMemo(request.getMemo());

        Expense updatedExpense = expenseRepository.save(expense);
        return mapToExpenseResponse(updatedExpense);
    }

    /**
     * 支出を削除（論理削除）
     */
    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        Expense expense = expenseRepository.findByIdAndUserAndIsDeletedFalse(expenseId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された支出が見つかりません"));

        expense.setIsDeleted(true);
        expenseRepository.save(expense);
    }

    /**
     * 支出を取得
     */
    public ExpenseResponse getExpenseById(Long userId, Long expenseId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        Expense expense = expenseRepository.findByIdAndUserAndIsDeletedFalse(expenseId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された支出が見つかりません"));

        return mapToExpenseResponse(expense);
    }

    /**
     * 全支出を取得（日付降順）
     */
    public List<ExpenseResponse> getAllExpenses(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<Expense> expenses = expenseRepository.findByUserAndIsDeletedFalseOrderByExpenseDateDesc(user);
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    /**
     * 日付範囲で支出を取得
     */
    public List<ExpenseResponse> getExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<Expense> expenses = expenseRepository.findByUserAndExpenseDateBetweenAndIsDeletedFalseOrderByExpenseDateAsc(
                user, startDate, endDate);
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    /**
     * カテゴリ別に支出を取得
     */
    public List<ExpenseResponse> getExpensesByCategory(Long userId, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseCategory category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(categoryId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));

        List<Expense> expenses = expenseRepository.findByUserAndCategoryAndIsDeletedFalseOrderByExpenseDateDesc(
                user, category);
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    /**
     * 年月で支出を取得
     */
    public List<ExpenseResponse> getExpensesByYearAndMonth(Long userId, int year, int month) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<Expense> expenses = expenseRepository.findByUserAndYearAndMonth(user, year, month);
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    /**
     * 月次サマリーを取得
     */
    public MonthlySummaryResponse getMonthlySummary(Long userId, int year, int month) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // 合計金額を取得
        BigDecimal totalAmount = expenseRepository.sumAmountByUserAndDateRange(user, startDate, endDate);
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }

        // 支出数をカウント
        long expenseCount = expenseRepository.countByUserAndExpenseDateBetweenAndIsDeletedFalse(
                user, startDate, endDate);

        // カテゴリ別サマリーを取得
        List<CategorySummaryResponse> categorySummaries = getCategorySummaries(user, startDate, endDate, totalAmount);

        return MonthlySummaryResponse.builder()
                .year(year)
                .month(month)
                .totalAmount(totalAmount)
                .expenseCount(expenseCount)
                .categorySummaries(categorySummaries)
                .build();
    }

    /**
     * カテゴリ別サマリーを取得
     */
    private List<CategorySummaryResponse> getCategorySummaries(
            User user, LocalDate startDate, LocalDate endDate, BigDecimal totalAmount) {

        List<ExpenseCategory> categories = expenseCategoryRepository.findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(user);
        List<CategorySummaryResponse> summaries = new ArrayList<>();

        for (ExpenseCategory category : categories) {
            // 自動紐づけを考慮した集計メソッドを使用
            BigDecimal categoryAmount = expenseRepository.sumAmountByUserAndCategoryAndDateRangeWithAutoMapping(
                    user, category, startDate, endDate);

            if (categoryAmount != null && categoryAmount.compareTo(BigDecimal.ZERO) > 0) {
                // 自動紐づけを考慮したカウントメソッドを使用
                Long categoryCount = expenseRepository.countByUserAndCategoryAndDateRangeWithAutoMapping(
                        user, category, startDate, endDate);

                BigDecimal percentage = BigDecimal.ZERO;
                if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                    percentage = categoryAmount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100"))
                            .setScale(2, RoundingMode.HALF_UP);
                }

                CategorySummaryResponse summary = CategorySummaryResponse.builder()
                        .categoryId(category.getId())
                        .categoryName(category.getCategoryName())
                        .colorCode(category.getColorCode())
                        .totalAmount(categoryAmount)
                        .expenseCount(categoryCount)
                        .percentage(percentage)
                        .build();

                summaries.add(summary);
            }
        }

        return summaries;
    }


    /**
     * ExpenseをExpenseResponseに変換
     */
    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        ExpenseItemResponse itemResponse = null;
        Long itemId = null;
        ExpenseCategoryResponse categoryResponse = null;
        Long categoryId = null;

        // 保存されている項目とカテゴリを取得
        if (expense.getItem() != null) {
            itemResponse = mapToExpenseItemResponse(expense.getItem());
            itemId = expense.getItem().getId();
        }

        if (expense.getCategory() != null) {
            categoryResponse = mapToCategoryResponse(expense.getCategory());
            categoryId = expense.getCategory().getId();
        }

        // カテゴリが未設定の場合、説明から項目を自動検索して提案
        if (categoryId == null && expense.getDescription() != null && !expense.getDescription().isEmpty()) {
            ExpenseItem suggestedItem = expenseItemRepository
                    .findByUserAndItemNameAndIsDeletedFalse(expense.getUser(), expense.getDescription())
                    .orElse(null);

            if (suggestedItem != null) {
                // 提案された項目情報を設定（ただしitemIdはnullのまま）
                itemResponse = mapToExpenseItemResponse(suggestedItem);

                // 提案された項目にカテゴリが紐づいている場合、それを設定
                if (suggestedItem.getCategory() != null) {
                    categoryResponse = mapToCategoryResponse(suggestedItem.getCategory());
                }
            }
        }

        return ExpenseResponse.builder()
                .id(expense.getId())
                .expenseDate(expense.getExpenseDate())
                .itemId(itemId)
                .item(itemResponse)
                .categoryId(categoryId)
                .category(categoryResponse)
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .memo(expense.getMemo())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

    /**
     * ExpenseItemをExpenseItemResponseに変換
     */
    private ExpenseItemResponse mapToExpenseItemResponse(ExpenseItem item) {
        ExpenseCategoryResponse categoryResponse = null;
        if (item.getCategory() != null) {
            categoryResponse = mapToCategoryResponse(item.getCategory());
        }

        return ExpenseItemResponse.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .category(categoryResponse)
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }

    /**
     * ExpenseCategoryをExpenseCategoryResponseに変換
     */
    private ExpenseCategoryResponse mapToCategoryResponse(ExpenseCategory category) {
        return ExpenseCategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getCategoryName())
                .colorCode(category.getColorCode())
                .displayOrder(category.getDisplayOrder())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
