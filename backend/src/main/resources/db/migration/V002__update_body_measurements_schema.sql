-- body_measurements テーブルのスキーマ更新
-- muscle_mass_percentage を lean_body_mass に変更

-- 既存のカラム名を変更
ALTER TABLE body_measurements
CHANGE COLUMN muscle_mass_percentage lean_body_mass DECIMAL(5,2) NULL
COMMENT '除脂肪体重(kg)';

-- カラムのコメントを更新
ALTER TABLE body_measurements
MODIFY COLUMN body_fat_percentage DECIMAL(5,2) NULL COMMENT '体脂肪率(%)';

ALTER TABLE body_measurements
MODIFY COLUMN lean_body_mass DECIMAL(5,2) NULL COMMENT '除脂肪体重(kg)';
