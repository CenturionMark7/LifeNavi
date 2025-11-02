-- ============================================================
-- データベーススキーマ変更: muscle_mass_percentage → lean_body_mass
-- 実行前にバックアップを取ってください
-- ============================================================

USE lifenavi_db;

-- カラム名を変更
ALTER TABLE body_measurements
CHANGE COLUMN muscle_mass_percentage lean_body_mass DECIMAL(5,2) NULL
COMMENT '除脂肪体重(kg)';

-- 確認
DESCRIBE body_measurements;

-- 実行後、IntelliJのSpring Bootアプリケーションを再起動してください
