package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private ExpenseCategoryRepository expenseCategoryRepository;

    @Mock
    private ExpenseItemRepository expenseItemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryService categoryService;

    private User testUser;
    private ExpenseCategory testCategory;
    private ExpenseItem testItem;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("testuser")
                .build();

        testCategory = ExpenseCategory.builder()
                .id(1L)
                .user(testUser)
                .categoryName("食費")
                .colorCode("#FF5733")
                .displayOrder(1)
                .isDeleted(false)
                .build();

        testItem = ExpenseItem.builder()
                .id(1L)
                .user(testUser)
                .itemName("スーパーマーケット")
                .category(testCategory)
                .isDeleted(false)
                .build();
    }

    // ========== カテゴリ管理テスト ==========

    @Test
    void createCategory_成功() {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費")
                .colorCode("#FF5733")
                .displayOrder(1)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(
                testUser, "食費")).thenReturn(Optional.empty());
        when(expenseCategoryRepository.save(any(ExpenseCategory.class))).thenReturn(testCategory);

        // When
        ExpenseCategoryResponse response = categoryService.createCategory("testuser", request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCategoryName()).isEqualTo("食費");
        verify(expenseCategoryRepository, times(1)).save(any(ExpenseCategory.class));
    }

    @Test
    void createCategory_表示順なし_自動設定() {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費")
                .colorCode("#FF5733")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(
                testUser, "食費")).thenReturn(Optional.empty());
        when(expenseCategoryRepository.countByUserAndIsDeletedFalse(testUser)).thenReturn(5L);
        when(expenseCategoryRepository.save(any(ExpenseCategory.class))).thenReturn(testCategory);

        // When
        ExpenseCategoryResponse response = categoryService.createCategory("testuser", request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseCategoryRepository, times(1)).countByUserAndIsDeletedFalse(testUser);
    }

    @Test
    void createCategory_重複_例外() {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費")
                .colorCode("#FF5733")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(
                testUser, "食費")).thenReturn(Optional.of(testCategory));

        // When & Then
        assertThatThrownBy(() -> categoryService.createCategory("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("同じ名前のカテゴリが既に存在します");
    }

    @Test
    void updateCategory_成功() {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費（更新）")
                .colorCode("#FF0000")
                .displayOrder(2)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseCategoryRepository.findByUserAndCategoryNameAndIsDeletedFalse(
                testUser, "食費（更新）")).thenReturn(Optional.empty());
        when(expenseCategoryRepository.save(any(ExpenseCategory.class))).thenReturn(testCategory);

        // When
        ExpenseCategoryResponse response = categoryService.updateCategory("testuser", 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseCategoryRepository, times(1)).save(testCategory);
    }

    @Test
    void updateCategory_存在しない_例外() {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(999L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> categoryService.updateCategory("testuser", 999L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("指定されたカテゴリが見つかりません");
    }

    @Test
    void deleteCategory_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseCategoryRepository.save(any(ExpenseCategory.class))).thenReturn(testCategory);

        // When
        categoryService.deleteCategory("testuser", 1L);

        // Then
        verify(expenseCategoryRepository, times(1)).save(testCategory);
        assertThat(testCategory.getIsDeleted()).isTrue();
    }

    @Test
    void getCategoryById_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));

        // When
        ExpenseCategoryResponse response = categoryService.getCategoryById("testuser", 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getAllCategories_成功() {
        // Given
        List<ExpenseCategory> categories = Arrays.asList(testCategory);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(testUser))
                .thenReturn(categories);

        // When
        List<ExpenseCategoryResponse> responses = categoryService.getAllCategories("testuser");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getId()).isEqualTo(1L);
    }

    // ========== 項目管理テスト ==========

    @Test
    void createItem_成功() {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("スーパーマーケット")
                .categoryId(1L)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(
                testUser, "スーパーマーケット")).thenReturn(Optional.empty());
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseItemRepository.save(any(ExpenseItem.class))).thenReturn(testItem);

        // When
        ExpenseItemResponse response = categoryService.createItem("testuser", request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getItemName()).isEqualTo("スーパーマーケット");
    }

    @Test
    void createItem_カテゴリなし_成功() {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("スーパーマーケット")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(
                testUser, "スーパーマーケット")).thenReturn(Optional.empty());
        when(expenseItemRepository.save(any(ExpenseItem.class))).thenReturn(testItem);

        // When
        ExpenseItemResponse response = categoryService.createItem("testuser", request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseCategoryRepository, never()).findByIdAndUserAndIsDeletedFalse(any(), any());
    }

    @Test
    void createItem_重複_例外() {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("スーパーマーケット")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(
                testUser, "スーパーマーケット")).thenReturn(Optional.of(testItem));

        // When & Then
        assertThatThrownBy(() -> categoryService.createItem("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("同じ名前の項目が既に存在します");
    }

    @Test
    void updateItem_成功() {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("コンビニ")
                .categoryId(1L)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testItem));
        when(expenseItemRepository.findByUserAndItemNameAndIsDeletedFalse(
                testUser, "コンビニ")).thenReturn(Optional.empty());
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseItemRepository.save(any(ExpenseItem.class))).thenReturn(testItem);

        // When
        ExpenseItemResponse response = categoryService.updateItem("testuser", 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseItemRepository, times(1)).save(testItem);
    }

    @Test
    void deleteItem_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testItem));
        when(expenseItemRepository.save(any(ExpenseItem.class))).thenReturn(testItem);

        // When
        categoryService.deleteItem("testuser", 1L);

        // Then
        verify(expenseItemRepository, times(1)).save(testItem);
        assertThat(testItem.getIsDeleted()).isTrue();
    }

    @Test
    void getItemById_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testItem));

        // When
        ExpenseItemResponse response = categoryService.getItemById("testuser", 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getAllItems_成功() {
        // Given
        List<ExpenseItem> items = Arrays.asList(testItem);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByUserAndIsDeletedFalseOrderByCreatedAtDesc(testUser))
                .thenReturn(items);

        // When
        List<ExpenseItemResponse> responses = categoryService.getAllItems("testuser");

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void getItemsByCategory_成功() {
        // Given
        List<ExpenseItem> items = Arrays.asList(testItem);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseItemRepository.findByUserAndCategoryAndIsDeletedFalse(testUser, testCategory))
                .thenReturn(items);

        // When
        List<ExpenseItemResponse> responses = categoryService.getItemsByCategory("testuser", 1L);

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void searchItems_成功() {
        // Given
        List<ExpenseItem> items = Arrays.asList(testItem);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByUserAndItemNameContainingAndIsDeletedFalse(
                testUser, "スーパー")).thenReturn(items);

        // When
        List<ExpenseItemResponse> responses = categoryService.searchItems("testuser", "スーパー");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getItemName()).isEqualTo("スーパーマーケット");
    }
}
