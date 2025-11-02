package com.lifenavi.service;

import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.repository.*;
import com.lifenavi.util.CsvParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CsvImportServiceTest {

    @Mock
    private CsvParser csvParser;

    @Mock
    private ExpenseService expenseService;

    @Mock
    private ExpenseCategoryRepository expenseCategoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CsvImportService csvImportService;

    private User testUser;
    private ExpenseCategory testCategory;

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
    }

    @Test
    void importCsv_成功() {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "2024/01/15,スーパーマーケット,本人,1回払い,5000,2024/02";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .defaultCategoryId(1L)
                .build();

        ExpenseRequest expenseRequest = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .memo("楽天カードCSVインポート")
                .build();

        CsvParser.ParsedCsvRow parsedRow = new CsvParser.ParsedCsvRow();
        parsedRow.setSuccess(true);
        parsedRow.setLineNumber(2);
        parsedRow.setExpenseRequest(expenseRequest);

        ExpenseResponse expenseResponse = ExpenseResponse.builder()
                .id(1L)
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(1L, testUser))
                .thenReturn(Optional.of(testCategory));
        when(csvParser.parseRakutenCardCsv(csvContent)).thenReturn(Arrays.asList(parsedRow));
        when(expenseService.createExpense(eq("testuser"), any(ExpenseRequest.class)))
                .thenReturn(expenseResponse);

        // When
        CsvImportResponse response = csvImportService.importCsv("testuser", request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTotalRows()).isEqualTo(1);
        assertThat(response.getSuccessCount()).isEqualTo(1);
        assertThat(response.getErrorCount()).isEqualTo(0);
        assertThat(response.getImportedExpenses()).hasSize(1);
        verify(expenseService, times(1)).createExpense(eq("testuser"), any(ExpenseRequest.class));
    }

    @Test
    void importCsv_カテゴリなし_成功() {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "2024/01/15,スーパーマーケット,本人,1回払い,5000,2024/02";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .build();

        ExpenseRequest expenseRequest = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .memo("楽天カードCSVインポート")
                .build();

        CsvParser.ParsedCsvRow parsedRow = new CsvParser.ParsedCsvRow();
        parsedRow.setSuccess(true);
        parsedRow.setLineNumber(2);
        parsedRow.setExpenseRequest(expenseRequest);

        ExpenseResponse expenseResponse = ExpenseResponse.builder()
                .id(1L)
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(csvParser.parseRakutenCardCsv(csvContent)).thenReturn(Arrays.asList(parsedRow));
        when(expenseService.createExpense(eq("testuser"), any(ExpenseRequest.class)))
                .thenReturn(expenseResponse);

        // When
        CsvImportResponse response = csvImportService.importCsv("testuser", request);

        // Then
        assertThat(response.getSuccessCount()).isEqualTo(1);
        verify(expenseCategoryRepository, never()).findByIdAndUserAndIsDeletedFalse(any(), any());
    }

    @Test
    void importCsv_解析エラー_エラーメッセージ追加() {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "invalid,スーパーマーケット,本人,1回払い,5000,2024/02";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .build();

        CsvParser.ParsedCsvRow parsedRow = new CsvParser.ParsedCsvRow();
        parsedRow.setSuccess(false);
        parsedRow.setLineNumber(2);
        parsedRow.setErrorMessage("行2: 日付フォーマットが不正です");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(csvParser.parseRakutenCardCsv(csvContent)).thenReturn(Arrays.asList(parsedRow));

        // When
        CsvImportResponse response = csvImportService.importCsv("testuser", request);

        // Then
        assertThat(response.getTotalRows()).isEqualTo(1);
        assertThat(response.getSuccessCount()).isEqualTo(0);
        assertThat(response.getErrorCount()).isEqualTo(1);
        assertThat(response.getErrorMessages()).hasSize(1);
        assertThat(response.getErrorMessages().get(0)).contains("日付フォーマットが不正です");
    }

    @Test
    void importCsv_複数行_一部エラー() {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "2024/01/15,スーパーマーケット,本人,1回払い,5000,2024/02\n" +
                "invalid,コンビニ,本人,1回払い,1000,2024/02";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .build();

        ExpenseRequest expenseRequest1 = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .build();

        CsvParser.ParsedCsvRow parsedRow1 = new CsvParser.ParsedCsvRow();
        parsedRow1.setSuccess(true);
        parsedRow1.setLineNumber(2);
        parsedRow1.setExpenseRequest(expenseRequest1);

        CsvParser.ParsedCsvRow parsedRow2 = new CsvParser.ParsedCsvRow();
        parsedRow2.setSuccess(false);
        parsedRow2.setLineNumber(3);
        parsedRow2.setErrorMessage("行3: 日付フォーマットが不正です");

        ExpenseResponse expenseResponse = ExpenseResponse.builder()
                .id(1L)
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(csvParser.parseRakutenCardCsv(csvContent))
                .thenReturn(Arrays.asList(parsedRow1, parsedRow2));
        when(expenseService.createExpense(eq("testuser"), any(ExpenseRequest.class)))
                .thenReturn(expenseResponse);

        // When
        CsvImportResponse response = csvImportService.importCsv("testuser", request);

        // Then
        assertThat(response.getTotalRows()).isEqualTo(2);
        assertThat(response.getSuccessCount()).isEqualTo(1);
        assertThat(response.getErrorCount()).isEqualTo(1);
        assertThat(response.getImportedExpenses()).hasSize(1);
        assertThat(response.getErrorMessages()).hasSize(1);
    }

    @Test
    void importCsv_カテゴリが存在しない_例外() {
        // Given
        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent("dummy")
                .defaultCategoryId(999L)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(999L, testUser))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> csvImportService.importCsv("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("指定されたカテゴリが見つかりません");
    }

    @Test
    void importCsv_ユーザーが存在しない_例外() {
        // Given
        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent("dummy")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> csvImportService.importCsv("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ユーザーが見つかりません");
    }

    @Test
    void importCsv_支出作成時エラー_エラーメッセージ追加() {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "2024/01/15,スーパーマーケット,本人,1回払い,5000,2024/02";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .build();

        ExpenseRequest expenseRequest = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 15))
                .description("スーパーマーケット")
                .amount(new BigDecimal("5000"))
                .build();

        CsvParser.ParsedCsvRow parsedRow = new CsvParser.ParsedCsvRow();
        parsedRow.setSuccess(true);
        parsedRow.setLineNumber(2);
        parsedRow.setExpenseRequest(expenseRequest);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(csvParser.parseRakutenCardCsv(csvContent)).thenReturn(Arrays.asList(parsedRow));
        when(expenseService.createExpense(eq("testuser"), any(ExpenseRequest.class)))
                .thenThrow(new IllegalArgumentException("支出作成エラー"));

        // When
        CsvImportResponse response = csvImportService.importCsv("testuser", request);

        // Then
        assertThat(response.getSuccessCount()).isEqualTo(0);
        assertThat(response.getErrorCount()).isEqualTo(1);
        assertThat(response.getErrorMessages()).hasSize(1);
        assertThat(response.getErrorMessages().get(0)).contains("支出作成エラー");
    }
}
