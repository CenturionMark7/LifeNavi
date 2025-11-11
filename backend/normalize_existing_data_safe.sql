-- 既存データの空白を正規化（セーフモード対応版）
-- このSQLを直接MySQLで実行してください

USE lifenavi_db;

-- セーフモードを一時的に無効化
SET SQL_SAFE_UPDATES = 0;

-- 1. expense_itemsのitem_nameを正規化
UPDATE expense_items
SET item_name = TRIM(REGEXP_REPLACE(item_name, '[[:space:]　]+', ' '))
WHERE item_name REGEXP '[[:space:]　]{2,}|^[[:space:]　]|[[:space:]　]$|　';

-- 2. expensesのdescriptionを正規化
UPDATE expenses
SET description = TRIM(REGEXP_REPLACE(description, '[[:space:]　]+', ' '))
WHERE description IS NOT NULL
  AND description REGEXP '[[:space:]　]{2,}|^[[:space:]　]|[[:space:]　]$|　';

-- セーフモードを再度有効化
SET SQL_SAFE_UPDATES = 1;

-- 完了メッセージ
SELECT '正規化が完了しました' AS status;
