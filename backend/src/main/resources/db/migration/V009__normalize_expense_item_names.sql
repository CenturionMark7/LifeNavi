-- 既存の支出項目名と支出説明の空白を正規化
-- 連続する空白（全角・半角）を半角スペース1つに置換し、前後の空白を削除

-- MySQL 8.0以降のREGEXP_REPLACEを使用

-- 1. 支出項目名(expense_items.item_name)の正規化
UPDATE expense_items
SET item_name = TRIM(REGEXP_REPLACE(item_name, '[[:space:]　]+', ' '))
WHERE item_name REGEXP '[[:space:]　]{2,}|^[[:space:]　]|[[:space:]　]$|　';

-- 2. 支出説明(expenses.description)の正規化
UPDATE expenses
SET description = TRIM(REGEXP_REPLACE(description, '[[:space:]　]+', ' '))
WHERE description IS NOT NULL
  AND description REGEXP '[[:space:]　]{2,}|^[[:space:]　]|[[:space:]　]$|　';

-- 説明:
-- - [[:space:]]: 全ての空白文字（半角スペース、タブ、改行など）
-- - 　: 全角スペース
-- - {2,}: 2回以上の繰り返し
-- - TRIM(): 前後の空白を削除
--
-- WHERE句で以下のいずれかに該当するレコードのみ更新:
-- - 連続する空白が2つ以上
-- - 先頭に空白
-- - 末尾に空白
-- - 全角スペースを含む
