-- ==========================================
-- ライフナビ - 身体データ・目標管理関連テーブル
-- T-103: 身体データ・目標管理テーブルの作成
-- ==========================================

-- body_measurementsテーブル（身体測定データ）
CREATE TABLE IF NOT EXISTS body_measurements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '測定ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    height DECIMAL(5,2) NOT NULL COMMENT '身長 (cm)',
    weight DECIMAL(5,2) NOT NULL COMMENT '体重 (kg)',
    bmi DECIMAL(4,2) DEFAULT NULL COMMENT 'BMI（自動計算）',
    measured_at DATETIME NOT NULL COMMENT '測定日時',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_measured_at (measured_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='身体測定データ';

-- fitness_goalsテーブル（フィットネス目標）
CREATE TABLE IF NOT EXISTS fitness_goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '目標ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    goal_type ENUM('BULKING', 'CUTTING', 'MAINTENANCE') NOT NULL COMMENT '目標タイプ',
    target_weight DECIMAL(5,2) DEFAULT NULL COMMENT '目標体重 (kg)',
    target_calories INT DEFAULT NULL COMMENT '目標カロリー (kcal)',
    started_at DATETIME NOT NULL COMMENT '開始日時',
    ended_at DATETIME DEFAULT NULL COMMENT '終了日時',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'アクティブフラグ',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_is_active (is_active),
    INDEX idx_started_at (started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='フィットネス目標';
