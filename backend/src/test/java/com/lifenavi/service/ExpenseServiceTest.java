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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ExpenseCategoryRepository expenseCategoryRepository;

    @Mock
    private ExpenseItemRepository expenseItemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private User testUser;
    private ExpenseCategory testCategory;
    private ExpenseItem testItem;
    private Expense testExpense;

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

        testExpense = Expense.builder()
                .id(1L)
                .user(testUser)
                .expenseDate(LocalDate.of(2024, 1, 15))
                .item(testItem)
                .category(testCategory)
                .description("食料品購入")
                .amount(new BigDecimal("5000"))
                .memo("週末の買い物")
                .isDeleted(false)
                .build();
    }

    @Test
    void createExpense_成功() {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .itemId(1L)
                .categoryId(1L)
                .description("食料品購入")
                .amount(new BigDecimal("5000"))
                .memo("週末の買い物")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseItemRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testItem));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseResponse response = expenseService.createExpense("testuser", request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDescription()).isEqualTo("食料品購入");
        assertThat(response.getAmount()).isEqualTo(new BigDecimal("5000"));
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    void createExpense_項目なし_成功() {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .categoryId(1L)
                .description("食料品購入")
                .amount(new BigDecimal("5000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseResponse response = expenseService.createExpense("testuser", request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseItemRepository, never()).findByIdAndUserAndIsDeletedFalse(any(), any());
    }

    @Test
    void createExpense_ユーザーが存在しない_例外() {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("食料品購入")
                .amount(new BigDecimal("5000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> expenseService.createExpense("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ユーザーが見つかりません");
    }

    @Test
    void updateExpense_成功() {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 20))
                .description("更新された説明")
                .amount(new BigDecimal("6000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testExpense));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseResponse response = expenseService.updateExpense("testuser", 1L, request);

        // Then
        assertThat(response).isNotNull();
        verify(expenseRepository, times(1)).save(testExpense);
    }

    @Test
    void updateExpense_存在しない支出_例外() {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 20))
                .description("更新された説明")
                .amount(new BigDecimal("6000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> expenseService.updateExpense("testuser", 1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("指定された支出が見つかりません");
    }

    @Test
    void deleteExpense_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testExpense));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        expenseService.deleteExpense("testuser", 1L);

        // Then
        verify(expenseRepository, times(1)).save(testExpense);
        assertThat(testExpense.getIsDeleted()).isTrue();
    }

    @Test
    void getExpenseById_成功() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testExpense));

        // When
        ExpenseResponse response = expenseService.getExpenseById("testuser", 1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getAllExpenses_成功() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUserAndIsDeletedFalseOrderByExpenseDateDesc(testUser))
                .thenReturn(expenses);

        // When
        List<ExpenseResponse> responses = expenseService.getAllExpenses("testuser");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getExpensesByDateRange_成功() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        List<Expense> expenses = Arrays.asList(testExpense);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUserAndExpenseDateBetweenAndIsDeletedFalseOrderByExpenseDateAsc(
                testUser, startDate, endDate)).thenReturn(expenses);

        // When
        List<ExpenseResponse> responses = expenseService.getExpensesByDateRange(
                "testuser", startDate, endDate);

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void getExpensesByCategory_成功() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(expenseRepository.findByUserAndCategoryAndIsDeletedFalseOrderByExpenseDateDesc(
                testUser, testCategory)).thenReturn(expenses);

        // When
        List<ExpenseResponse> responses = expenseService.getExpensesByCategory("testuser", 1L);

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void getExpensesByYearAndMonth_成功() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUserAndYearAndMonth(testUser, 2024, 1))
                .thenReturn(expenses);

        // When
        List<ExpenseResponse> responses = expenseService.getExpensesByYearAndMonth(
                "testuser", 2024, 1);

        // Then
        assertThat(responses).hasSize(1);
    }

    @Test
    void getMonthlySummary_成功() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        BigDecimal totalAmount = new BigDecimal("5000");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.sumAmountByUserAndDateRange(testUser, startDate, endDate))
                .thenReturn(totalAmount);
        when(expenseRepository.countByUserAndExpenseDateBetweenAndIsDeletedFalse(
                testUser, startDate, endDate)).thenReturn(1L);
        when(expenseCategoryRepository.findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(testUser))
                .thenReturn(Arrays.asList(testCategory));
        when(expenseRepository.sumAmountByUserAndCategoryAndDateRange(
                testUser, testCategory, startDate, endDate)).thenReturn(totalAmount);
        when(expenseRepository.findByUserAndCategoryAndIsDeletedFalseOrderByExpenseDateDesc(
                testUser, testCategory)).thenReturn(Arrays.asList(testExpense));

        // When
        MonthlySummaryResponse response = expenseService.getMonthlySummary("testuser", 2024, 1);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getYear()).isEqualTo(2024);
        assertThat(response.getMonth()).isEqualTo(1);
        assertThat(response.getTotalAmount()).isEqualTo(totalAmount);
        assertThat(response.getExpenseCount()).isEqualTo(1L);
        assertThat(response.getCategorySummaries()).hasSize(1);
    }

    @Test
    void getMonthlySummary_支出なし_ゼロ金額() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseRepository.sumAmountByUserAndDateRange(testUser, startDate, endDate))
                .thenReturn(null);
        when(expenseRepository.countByUserAndExpenseDateBetweenAndIsDeletedFalse(
                testUser, startDate, endDate)).thenReturn(0L);
        when(expenseCategoryRepository.findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(testUser))
                .thenReturn(Arrays.asList());

        // When
        MonthlySummaryResponse response = expenseService.getMonthlySummary("testuser", 2024, 1);

        // Then
        assertThat(response.getTotalAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(response.getExpenseCount()).isEqualTo(0L);
    }
}
