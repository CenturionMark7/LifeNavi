-- ==========================================
-- ライフナビ - 栄養管理関連テーブル
-- T-102: 栄養管理関連テーブルの作成
-- ==========================================

-- foodsテーブル（食品マスタ）
CREATE TABLE IF NOT EXISTS foods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '食品ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    food_name VARCHAR(200) NOT NULL COMMENT '食品名',
    serving_size DECIMAL(8,2) NOT NULL COMMENT '1食分の量',
    serving_unit VARCHAR(20) NOT NULL COMMENT '単位 (g, ml, 個など)',
    calories DECIMAL(8,2) NOT NULL COMMENT 'カロリー (kcal)',
    protein DECIMAL(8,2) NOT NULL COMMENT 'タンパク質 (g)',
    fat DECIMAL(8,2) NOT NULL COMMENT '脂質 (g)',
    carbohydrate DECIMAL(8,2) NOT NULL COMMENT '炭水化物 (g)',
    dietary_fiber DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '食物繊維 (g)',
    salt DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '塩分 (g)',
    is_detailed BOOLEAN NOT NULL DEFAULT FALSE COMMENT '詳細栄養情報あり',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '論理削除フラグ',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_food_name (food_name),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='食品マスタ';

-- food_detailsテーブル（食品詳細栄養情報）
CREATE TABLE IF NOT EXISTS food_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '食品詳細ID',
    food_id BIGINT NOT NULL UNIQUE COMMENT '食品ID',
    vitamin_a DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンA (μg)',
    vitamin_b1 DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンB1 (mg)',
    vitamin_b2 DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンB2 (mg)',
    vitamin_b6 DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンB6 (mg)',
    vitamin_b12 DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンB12 (μg)',
    vitamin_c DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンC (mg)',
    vitamin_d DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンD (μg)',
    vitamin_e DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンE (mg)',
    vitamin_k DECIMAL(8,2) DEFAULT NULL COMMENT 'ビタミンK (μg)',
    calcium DECIMAL(8,2) DEFAULT NULL COMMENT 'カルシウム (mg)',
    iron DECIMAL(8,2) DEFAULT NULL COMMENT '鉄 (mg)',
    magnesium DECIMAL(8,2) DEFAULT NULL COMMENT 'マグネシウム (mg)',
    zinc DECIMAL(8,2) DEFAULT NULL COMMENT '亜鉛 (mg)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    FOREIGN KEY (food_id) REFERENCES foods(id) ON DELETE CASCADE,
    INDEX idx_food_id (food_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='食品詳細栄養情報';

-- meal_recordsテーブル（食事記録）
CREATE TABLE IF NOT EXISTS meal_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '食事記録ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    meal_type ENUM('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK') NOT NULL COMMENT '食事タイプ',
    recorded_at DATETIME NOT NULL COMMENT '記録日時',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '論理削除フラグ',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_recorded_at (recorded_at),
    INDEX idx_meal_type (meal_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='食事記録';

-- meal_itemsテーブル（食事項目）
CREATE TABLE IF NOT EXISTS meal_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '食事項目ID',
    meal_record_id BIGINT NOT NULL COMMENT '食事記録ID',
    food_id BIGINT DEFAULT NULL COMMENT '食品ID（登録済み食品の場合）',
    item_name VARCHAR(200) NOT NULL COMMENT '項目名',
    quantity DECIMAL(8,2) NOT NULL COMMENT '量',
    calories DECIMAL(8,2) NOT NULL COMMENT 'カロリー (kcal)',
    protein DECIMAL(8,2) NOT NULL COMMENT 'タンパク質 (g)',
    fat DECIMAL(8,2) NOT NULL COMMENT '脂質 (g)',
    carbohydrate DECIMAL(8,2) NOT NULL COMMENT '炭水化物 (g)',
    dietary_fiber DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '食物繊維 (g)',
    salt DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '塩分 (g)',
    is_custom BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'カスタム入力フラグ',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    FOREIGN KEY (meal_record_id) REFERENCES meal_records(id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES foods(id) ON DELETE SET NULL,
    INDEX idx_meal_record_id (meal_record_id),
    INDEX idx_food_id (food_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='食事項目';
