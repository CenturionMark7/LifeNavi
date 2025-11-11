package com.lifenavi.util;

import com.lifenavi.dto.ExpenseRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV解析ユーティリティ（楽天カードCSV対応）
 */
@Slf4j
@Component
public class CsvParser {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /**
     * 楽天カードCSVを解析してExpenseRequestのリストに変換
     *
     * CSVフォーマット:
     * 利用日,利用店名・商品名,利用者,支払い方法,利用金額,支払い月
     * 2024/01/15,スーパーマーケット,本人,1回払い,5000,2024/02
     */
    public List<ParsedCsvRow> parseRakutenCardCsv(String csvContent) {
        List<ParsedCsvRow> results = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new StringReader(csvContent))) {
            String line;
            int lineNumber = 0;

            // ヘッダー行をスキップ
            reader.readLine();
            lineNumber++;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                ParsedCsvRow result = parseLine(line, lineNumber);
                results.add(result);
            }
        } catch (IOException e) {
            log.error("CSV読み込みエラー", e);
            ParsedCsvRow errorResult = new ParsedCsvRow();
            errorResult.setSuccess(false);
            errorResult.setErrorMessage("CSV読み込みエラー: " + e.getMessage());
            results.add(errorResult);
        }

        return results;
    }

    /**
     * CSV行を解析
     */
    private ParsedCsvRow parseLine(String line, int lineNumber) {
        ParsedCsvRow result = new ParsedCsvRow();
        result.setLineNumber(lineNumber);

        try {
            // 引用符で囲まれたフィールドを考慮してパース
            String[] fields = parseCsvLine(line);

            if (fields.length < 5) {
                result.setSuccess(false);
                result.setErrorMessage("行" + lineNumber + ": 必要なフィールドが不足しています");
                return result;
            }

            // 利用日（引用符を除去）
            String dateStr = removeQuotes(fields[0]);
            LocalDate expenseDate = parseDate(dateStr);
            if (expenseDate == null) {
                result.setSuccess(false);
                result.setErrorMessage("行" + lineNumber + ": 日付フォーマットが不正です: " + dateStr);
                return result;
            }

            // 利用店名・商品名（引用符を除去）
            String description = removeQuotes(fields[1]);
            if (description.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("行" + lineNumber + ": 利用店名・商品名が空です");
                return result;
            }

            // 利用金額（引用符を除去）
            String amountStr = removeQuotes(fields[4]);
            BigDecimal amount = parseAmount(amountStr);
            if (amount == null) {
                result.setSuccess(false);
                result.setErrorMessage("行" + lineNumber + ": 金額フォーマットが不正です: " + amountStr);
                return result;
            }

            // 負の金額（返金など）は除外
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                result.setSuccess(false);
                result.setErrorMessage("行" + lineNumber + ": 金額が0以下です");
                return result;
            }

            // ExpenseRequestを作成
            ExpenseRequest expenseRequest = ExpenseRequest.builder()
                    .expenseDate(expenseDate)
                    .description(description)
                    .amount(amount)
                    .memo("楽天カードCSVインポート")
                    .build();

            result.setSuccess(true);
            result.setExpenseRequest(expenseRequest);

        } catch (Exception e) {
            log.error("CSV行解析エラー: 行" + lineNumber, e);
            result.setSuccess(false);
            result.setErrorMessage("行" + lineNumber + ": 解析エラー: " + e.getMessage());
        }

        return result;
    }

    /**
     * CSV行をパース（引用符を考慮）
     */
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        fields.add(currentField.toString());

        return fields.toArray(new String[0]);
    }

    /**
     * 引用符を除去し、空白を正規化
     */
    private String removeQuotes(String str) {
        if (str == null) {
            return "";
        }
        // 引用符を除去
        String result = str.trim().replaceAll("^\"|\"$", "");
        // 連続する空白（全角・半角）を半角スペース1つに正規化
        result = result.replaceAll("[\\s　]+", " ");
        return result.trim();
    }

    /**
     * 日付文字列を解析
     */
    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("日付解析エラー: {}", dateStr);
            return null;
        }
    }

    /**
     * 金額文字列を解析
     */
    private BigDecimal parseAmount(String amountStr) {
        try {
            // カンマを除去
            String cleanAmount = amountStr.replaceAll(",", "");
            return new BigDecimal(cleanAmount);
        } catch (NumberFormatException e) {
            log.warn("金額解析エラー: {}", amountStr);
            return null;
        }
    }

    /**
     * CSV解析結果
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ParsedCsvRow {
        private boolean success;
        private int lineNumber;
        private String errorMessage;
        private ExpenseRequest expenseRequest;
    }
}
