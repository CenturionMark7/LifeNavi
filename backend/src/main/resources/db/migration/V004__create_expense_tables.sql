-- ==========================================
-- ライフナビ - 家計簿関連テーブル
-- T-104: 家計簿関連テーブルの作成
-- ==========================================

-- expense_categoriesテーブル（支出カテゴリ）
CREATE TABLE IF NOT EXISTS expense_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'カテゴリID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    category_name VARCHAR(100) NOT NULL COMMENT 'カテゴリ名',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '論理削除フラグ',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_category_name (category_name),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支出カテゴリ';

-- expense_itemsテーブル（支出項目・購入先名）
CREATE TABLE IF NOT EXISTS expense_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '項目ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    item_uuid VARCHAR(36) NOT NULL UNIQUE COMMENT '項目UUID（重複チェック用）',
    item_name VARCHAR(200) NOT NULL COMMENT '項目名（購入先名など）',
    category_id BIGINT DEFAULT NULL COMMENT 'カテゴリID（未分類の場合NULL）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES expense_categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_item_uuid (item_uuid),
    INDEX idx_item_name (item_name),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支出項目';

-- expensesテーブル（支出記録）
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '支出ID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    expense_item_id BIGINT NOT NULL COMMENT '支出項目ID',
    amount DECIMAL(12,2) NOT NULL COMMENT '金額',
    expense_date DATE NOT NULL COMMENT '支出日',
    memo TEXT DEFAULT NULL COMMENT 'メモ',
    source_type ENUM('MANUAL', 'CSV_IMPORT') NOT NULL COMMENT '登録方法',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '論理削除フラグ',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (expense_item_id) REFERENCES expense_items(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_expense_item_id (expense_item_id),
    INDEX idx_expense_date (expense_date),
    INDEX idx_source_type (source_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支出記録';
