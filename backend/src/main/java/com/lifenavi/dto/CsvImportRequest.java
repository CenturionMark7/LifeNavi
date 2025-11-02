package com.lifenavi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CSVインポートリクエスト
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CsvImportRequest {

    private String csvContent;
    private Long defaultCategoryId;
}
