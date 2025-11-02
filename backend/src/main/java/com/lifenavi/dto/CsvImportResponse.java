package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CSVインポートレスポンス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CsvImportResponse {

    private Integer totalRows;
    private Integer successCount;
    private Integer errorCount;
    private List<String> errorMessages;
    private List<ExpenseResponse> importedExpenses;
}
