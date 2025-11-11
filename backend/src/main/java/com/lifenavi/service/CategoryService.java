package com.lifenavi.service;

import com.lifenavi.dto.ExpenseCategoryRequest;
import com.lifenavi.dto.ExpenseCategoryResponse;
import com.lifenavi.dto.ExpenseItemRequest;
import com.lifenavi.dto.ExpenseItemResponse;
import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.ExpenseItem;
import com.lifenavi.entity.User;
import com.lifenavi.repository.ExpenseCategoryRepository;
import com.lifenavi.repository.ExpenseItemRepository;
import com.lifenavi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * カテゴリ・項目管理Service
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final ExpenseItemRepository expenseItemRepository;
    private final UserRepository userRepository;

    // ========== カテゴリ管理 ==========

    /**
     * カテゴリを作成
     */
    @Transactional
    public ExpenseCategoryResponse createCategory(Long userId, ExpenseCategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        // カテゴリ名の重複チェック
        expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(user, request.getCategoryName())
                .ifPresent(c -> {
                    throw new IllegalArgumentException("同じ名前のカテゴリが既に存在します");
                });

        // 表示順が指定されていない場合、最大値+1を設定
        Integer displayOrder = request.getDisplayOrder();
        if (displayOrder == null) {
            long count = expenseCategoryRepository.countByUserAndIsDeletedFalse(user);
            displayOrder = (int) (count + 1);
        }

        ExpenseCategory category = ExpenseCategory.builder()
                .user(user)
                .categoryName(request.getCategoryName())
                .colorCode(request.getColorCode())
                .displayOrder(displayOrder)
                .build();

        ExpenseCategory savedCategory = expenseCategoryRepository.save(category);
        return mapToCategoryResponse(savedCategory);
    }

    /**
     * カテゴリを更新
     */
    @Transactional
    public ExpenseCategoryResponse updateCategory(Long userId, Long categoryId, ExpenseCategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseCategory category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(categoryId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));

        // カテゴリ名の重複チェック（自分以外）
        expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(user, request.getCategoryName())
                .ifPresent(c -> {
                    if (!c.getId().equals(categoryId)) {
                        throw new IllegalArgumentException("同じ名前のカテゴリが既に存在します");
                    }
                });

        category.setCategoryName(request.getCategoryName());
        category.setColorCode(request.getColorCode());
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }

        ExpenseCategory updatedCategory = expenseCategoryRepository.save(category);
        return mapToCategoryResponse(updatedCategory);
    }

    /**
     * カテゴリを削除（論理削除）
     */
    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseCategory category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(categoryId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));

        category.setIsDeleted(true);
        expenseCategoryRepository.save(category);
    }

    /**
     * カテゴリを取得
     */
    public ExpenseCategoryResponse getCategoryById(Long userId, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseCategory category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(categoryId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));

        return mapToCategoryResponse(category);
    }

    /**
     * 全カテゴリを取得（表示順）
     */
    public List<ExpenseCategoryResponse> getAllCategories(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<ExpenseCategory> categories = expenseCategoryRepository.findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(user);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    // ========== 項目管理 ==========

    /**
     * 項目を作成
     */
    @Transactional
    public ExpenseItemResponse createItem(Long userId, ExpenseItemRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        // 項目名を正規化
        String normalizedItemName = normalizeItemName(request.getItemName());

        // 項目名の重複チェック
        expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(user, normalizedItemName)
                .ifPresent(i -> {
                    throw new IllegalArgumentException("同じ名前の項目が既に存在します");
                });

        ExpenseCategory category = null;
        if (request.getCategoryId() != null) {
            category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(request.getCategoryId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));
        }

        // UUIDを生成
        String itemUuid = UUID.randomUUID().toString();

        ExpenseItem item = ExpenseItem.builder()
                .user(user)
                .itemUuid(itemUuid)
                .itemName(normalizedItemName)
                .category(category)
                .build();

        ExpenseItem savedItem = expenseItemRepository.save(item);
        return mapToItemResponse(savedItem);
    }

    /**
     * 項目を更新
     */
    @Transactional
    public ExpenseItemResponse updateItem(Long userId, Long itemId, ExpenseItemRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseItem item = expenseItemRepository.findByIdAndUserAndIsDeletedFalse(itemId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された項目が見つかりません"));

        // 項目名を正規化
        String normalizedItemName = normalizeItemName(request.getItemName());

        // 項目名の重複チェック（自分以外）
        expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(user, normalizedItemName)
                .ifPresent(i -> {
                    if (!i.getId().equals(itemId)) {
                        throw new IllegalArgumentException("同じ名前の項目が既に存在します");
                    }
                });

        ExpenseCategory category = null;
        if (request.getCategoryId() != null) {
            category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(request.getCategoryId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));
        }

        item.setItemName(normalizedItemName);
        item.setCategory(category);

        ExpenseItem updatedItem = expenseItemRepository.save(item);
        return mapToItemResponse(updatedItem);
    }

    /**
     * 項目を削除（論理削除）
     */
    @Transactional
    public void deleteItem(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseItem item = expenseItemRepository.findByIdAndUserAndIsDeletedFalse(itemId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された項目が見つかりません"));

        item.setIsDeleted(true);
        expenseItemRepository.save(item);
    }

    /**
     * 項目を取得
     */
    public ExpenseItemResponse getItemById(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseItem item = expenseItemRepository.findByIdAndUserAndIsDeletedFalse(itemId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定された項目が見つかりません"));

        return mapToItemResponse(item);
    }

    /**
     * 全項目を取得（作成日順）
     */
    public List<ExpenseItemResponse> getAllItems(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<ExpenseItem> items = expenseItemRepository.findByUserAndIsDeletedFalseOrderByCreatedAtDesc(user);
        return items.stream()
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
    }

    /**
     * カテゴリ別に項目を取得
     */
    public List<ExpenseItemResponse> getItemsByCategory(Long userId, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));

        ExpenseCategory category = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(categoryId, user)
                .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));

        List<ExpenseItem> items = expenseItemRepository.findByUserAndCategoryAndIsDeletedFalse(user, category);
        return items.stream()
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
    }

    /**
     * 項目名で検索
     */
    public List<ExpenseItemResponse> searchItems(Long userId, String keyword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
        List<ExpenseItem> items = expenseItemRepository.findByUserAndItemNameContainingAndIsDeletedFalse(user, keyword);
        return items.stream()
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
    }

    // ========== ヘルパーメソッド ==========

    /**
     * 項目名の空白を正規化
     * 連続する空白（全角・半角）を半角スペース1つに置換
     */
    private String normalizeItemName(String itemName) {
        if (itemName == null) {
            return null;
        }
        // 連続する空白（全角・半角）を半角スペース1つに正規化
        return itemName.replaceAll("[\\s　]+", " ").trim();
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

    /**
     * ExpenseItemをExpenseItemResponseに変換
     */
    private ExpenseItemResponse mapToItemResponse(ExpenseItem item) {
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
}
