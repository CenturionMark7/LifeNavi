package com.lifenavi.service;

import com.lifenavi.dto.CsvImportRequest;
import com.lifenavi.dto.CsvImportResponse;
import com.lifenavi.dto.ExpenseRequest;
import com.lifenavi.dto.ExpenseResponse;
import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.User;
import com.lifenavi.repository.ExpenseCategoryRepository;
import com.lifenavi.repository.UserRepository;
import com.lifenavi.util.CsvParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * CSVインポートService
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CsvImportService {

    private final CsvParser csvParser;
    private final ExpenseService expenseService;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final UserRepository userRepository;

    /**
     * CSVをインポート
     */
    @Transactional
    public CsvImportResponse importCsv(String username, CsvImportRequest request) {
        User user = getUserByUsername(username);

        // デフォルトカテゴリの検証
        ExpenseCategory defaultCategory = null;
        if (request.getDefaultCategoryId() != null) {
            defaultCategory = expenseCategoryRepository.findByIdAndUserAndIsDeletedFalse(
                    request.getDefaultCategoryId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("指定されたカテゴリが見つかりません"));
        }

        // CSVを解析
        List<CsvParser.ParsedCsvRow> parsedRows = csvParser.parseRakutenCardCsv(request.getCsvContent());

        List<ExpenseResponse> importedExpenses = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;

        // 各行を処理
        for (CsvParser.ParsedCsvRow row : parsedRows) {
            if (row.isSuccess()) {
                try {
                    // デフォルトカテゴリを設定
                    ExpenseRequest expenseRequest = row.getExpenseRequest();
                    if (defaultCategory != null) {
                        expenseRequest.setCategoryId(defaultCategory.getId());
                    }

                    // 支出を作成
                    ExpenseResponse expenseResponse = expenseService.createExpense(username, expenseRequest);
                    importedExpenses.add(expenseResponse);
                    successCount++;
                } catch (Exception e) {
                    log.error("支出作成エラー: 行" + row.getLineNumber(), e);
                    errorMessages.add("行" + row.getLineNumber() + ": " + e.getMessage());
                    errorCount++;
                }
            } else {
                errorMessages.add(row.getErrorMessage());
                errorCount++;
            }
        }

        return CsvImportResponse.builder()
                .totalRows(parsedRows.size())
                .successCount(successCount)
                .errorCount(errorCount)
                .errorMessages(errorMessages)
                .importedExpenses(importedExpenses)
                .build();
    }

    /**
     * ユーザー名からユーザーを取得
     */
    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません"));
    }
}
