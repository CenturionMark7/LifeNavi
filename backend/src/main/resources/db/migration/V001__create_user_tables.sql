-- ==========================================
-- ライフナビ - ユーザー関連テーブル
-- T-101: ユーザー関連テーブルの作成
-- ==========================================

-- usersテーブル
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ユーザーID',
    email VARCHAR(255) NOT NULL UNIQUE COMMENT 'メールアドレス',
    password_hash VARCHAR(255) NOT NULL COMMENT 'パスワードハッシュ',
    username VARCHAR(100) NOT NULL COMMENT 'ユーザー名',
    gender ENUM('MALE', 'FEMALE') NOT NULL COMMENT '性別',
    birth_date DATE NOT NULL COMMENT '生年月日',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '論理削除フラグ',
    INDEX idx_email (email),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ユーザーアカウント';

-- user_profilesテーブル
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'プロフィールID',
    user_id BIGINT NOT NULL UNIQUE COMMENT 'ユーザーID',
    activity_level DECIMAL(3,2) DEFAULT NULL COMMENT '活動強度係数 (1.2～2.5)',
    activity_level_updated_at DATETIME DEFAULT NULL COMMENT '活動強度更新日時',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ユーザープロフィール';

-- password_resetsテーブル
CREATE TABLE IF NOT EXISTS password_resets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'パスワードリセットID',
    user_id BIGINT NOT NULL COMMENT 'ユーザーID',
    temp_password_hash VARCHAR(255) NOT NULL COMMENT '一時パスワードハッシュ',
    created_by_admin BIGINT DEFAULT NULL COMMENT '管理者ID（将来の拡張用）',
    expires_at DATETIME NOT NULL COMMENT '有効期限',
    is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '使用済みフラグ',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_expires_at (expires_at),
    INDEX idx_is_used (is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='パスワードリセット管理';
