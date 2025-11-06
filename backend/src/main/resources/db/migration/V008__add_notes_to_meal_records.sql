-- ==========================================
-- ライフナビ - 食事記録にメモフィールドを追加
-- ==========================================

ALTER TABLE meal_records
ADD COLUMN notes TEXT COMMENT 'メモ' AFTER recorded_at;
