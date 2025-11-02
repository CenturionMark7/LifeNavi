package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.*;
import com.lifenavi.entity.*;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.repository.*;
import com.lifenavi.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseCategoryRepository expenseCategoryRepository;

    @Autowired
    private ExpenseItemRepository expenseItemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String jwtToken;
    private User testUser;
    private ExpenseCategory testCategory;
    private ExpenseItem testItem;
    private Expense testExpense;

    @BeforeEach
    void setUp() {
        // テストユーザーを作成
        testUser = User.builder()
                .email("test@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .username("testuser")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();
        testUser = userRepository.save(testUser);

        // JWTトークンを生成
        jwtToken = jwtTokenProvider.generateToken(testUser.getId(), testUser.getEmail());

        // テストカテゴリを作成
        testCategory = ExpenseCategory.builder()
                .user(testUser)
                .categoryName("食費")
                .colorCode("#FF5733")
                .displayOrder(1)
                .build();
        testCategory = expenseCategoryRepository.save(testCategory);

        // テスト項目を作成
        testItem = ExpenseItem.builder()
                .user(testUser)
                .itemName("スーパーマーケット")
                .category(testCategory)
                .build();
        testItem = expenseItemRepository.save(testItem);

        // テスト支出を作成
        testExpense = Expense.builder()
                .user(testUser)
                .expenseDate(LocalDate.of(2024, 1, 15))
                .item(testItem)
                .category(testCategory)
                .description("食料品購入")
                .amount(new BigDecimal("5000"))
                .memo("週末の買い物")
                .build();
        testExpense = expenseRepository.save(testExpense);
    }

    // ========== 支出管理テスト ==========

    @Test
    void createExpense_成功() throws Exception {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 20))
                .itemId(testItem.getId())
                .categoryId(testCategory.getId())
                .description("新しい支出")
                .amount(new BigDecimal("3000"))
                .memo("テストメモ")
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("新しい支出"))
                .andExpect(jsonPath("$.amount").value(3000))
                .andExpect(jsonPath("$.category.categoryName").value("食費"));
    }

    @Test
    void updateExpense_成功() throws Exception {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 25))
                .description("更新された支出")
                .amount(new BigDecimal("6000"))
                .build();

        // When & Then
        mockMvc.perform(put("/api/expenses/" + testExpense.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("更新された支出"))
                .andExpect(jsonPath("$.amount").value(6000));
    }

    @Test
    void deleteExpense_成功() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/expenses/" + testExpense.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getExpenseById_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/" + testExpense.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testExpense.getId()))
                .andExpect(jsonPath("$.description").value("食料品購入"));
    }

    @Test
    void getAllExpenses_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].description").value("食料品購入"));
    }

    @Test
    void getExpensesByDateRange_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/date-range")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void getExpensesByCategory_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/category/" + testCategory.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void getExpensesByYearAndMonth_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/year/2024/month/1")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void getMonthlySummary_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/summary/year/2024/month/1")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(2024))
                .andExpect(jsonPath("$.month").value(1))
                .andExpect(jsonPath("$.totalAmount").value(greaterThan(0)))
                .andExpect(jsonPath("$.categorySummaries", hasSize(greaterThanOrEqualTo(0))));
    }

    // ========== カテゴリ管理テスト ==========

    @Test
    void createCategory_成功() throws Exception {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("交通費")
                .colorCode("#00FF00")
                .displayOrder(2)
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses/categories")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryName").value("交通費"))
                .andExpect(jsonPath("$.colorCode").value("#00FF00"));
    }

    @Test
    void updateCategory_成功() throws Exception {
        // Given
        ExpenseCategoryRequest request = ExpenseCategoryRequest.builder()
                .categoryName("食費（更新）")
                .colorCode("#FF0000")
                .displayOrder(1)
                .build();

        // When & Then
        mockMvc.perform(put("/api/expenses/categories/" + testCategory.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryName").value("食費（更新）"));
    }

    @Test
    void deleteCategory_成功() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/expenses/categories/" + testCategory.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getCategoryById_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/categories/" + testCategory.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryName").value("食費"));
    }

    @Test
    void getAllCategories_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/categories")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // ========== 項目管理テスト ==========

    @Test
    void createItem_成功() throws Exception {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("コンビニ")
                .categoryId(testCategory.getId())
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses/items")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemName").value("コンビニ"))
                .andExpect(jsonPath("$.category.categoryName").value("食費"));
    }

    @Test
    void updateItem_成功() throws Exception {
        // Given
        ExpenseItemRequest request = ExpenseItemRequest.builder()
                .itemName("ドラッグストア")
                .build();

        // When & Then
        mockMvc.perform(put("/api/expenses/items/" + testItem.getId())
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("ドラッグストア"));
    }

    @Test
    void deleteItem_成功() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/expenses/items/" + testItem.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getItemById_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/items/" + testItem.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("スーパーマーケット"));
    }

    @Test
    void getAllItems_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/items")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void getItemsByCategory_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/items/category/" + testCategory.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void searchItems_成功() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/expenses/items/search")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("keyword", "スーパー"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // ========== CSVインポートテスト ==========

    @Test
    void importCsv_成功() throws Exception {
        // Given
        String csvContent = "利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月\n" +
                "2024/02/01,コンビニ,本人,1回払い,1000,2024/03\n" +
                "2024/02/02,レストラン,本人,1回払い,3000,2024/03";

        CsvImportRequest request = CsvImportRequest.builder()
                .csvContent(csvContent)
                .defaultCategoryId(testCategory.getId())
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses/import/csv")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRows").value(2))
                .andExpect(jsonPath("$.successCount").value(2))
                .andExpect(jsonPath("$.errorCount").value(0))
                .andExpect(jsonPath("$.importedExpenses", hasSize(2)));
    }

    @Test
    void createExpense_認証なし_401エラー() throws Exception {
        // Given
        ExpenseRequest request = ExpenseRequest.builder()
                .expenseDate(LocalDate.of(2024, 1, 20))
                .description("新しい支出")
                .amount(new BigDecimal("3000"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
