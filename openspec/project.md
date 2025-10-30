# Project Context

## Purpose
**ライフナビ (LifeNavi)** - 日々の生活における栄養管理と家計管理を一元的に記録・分析できるWebアプリケーション。
ユーザーが自身の健康状態と経済状態を可視化し、より良い生活習慣の形成を支援する。

### 対象ユーザー
- 健康管理に関心のある個人ユーザー
- 家計管理を行いたい個人ユーザー
- 筋トレや減量などの身体づくりに取り組むユーザー

## Tech Stack

### バックエンド
- **言語**: Java 17以上
- **フレームワーク**: Spring Boot 3.x
- **ORM**: Spring Data JPA (Hibernate)
- **セキュリティ**: Spring Security (BCrypt)
- **ビルドツール**: Maven / Gradle

### フロントエンド
- **フレームワーク**: React 18.x
- **言語**: JavaScript / TypeScript
- **状態管理**: React Context API または Redux
- **HTTPクライアント**: Axios
- **UIライブラリ**: Material-UI または Ant Design

### データベース
- **RDBMS**: MySQL 8.x (XAMPP MariaDB 10.x)
- **文字コード**: UTF-8mb4

### テスト
- **単体テスト**: JUnit 5, Mockito
- **統合テスト**: Spring Boot Test, DbUnit, TestContainers
- **カバレッジ**: JaCoCo (目標: Service層80%以上)

## Project Conventions

### Code Style
- **Java**: JavaDocコメントを必須とする
- **JavaScript**: JSDocコメントを推奨
- **REST API**: 標準的な命名規則に従う

### Architecture Patterns
- **レイヤードアーキテクチャ**: Controller → Service → Repository
- **DTO パターン**: リクエスト・レスポンスの明確な分離
- **論理削除**: データは物理削除せず、削除フラグで管理

### Testing Strategy
- **AAA パターン**: Arrange-Act-Assert
- **Given-When-Then**: テスト構造を明確にする
- **DbUnit**: テストデータの管理
- **カバレッジ目標**:
  - Service層: 80%以上
  - Controller層: 70%以上

### Git Workflow
- **ブランチ戦略**: mainブランチでの開発
- **コミットメッセージ**: 日本語で簡潔に記述

## Domain Context

### 主要機能
1. **栄養管理**: 食品登録、食事記録、栄養統計
2. **身体データ管理**: 体重、身長、BMI計算、基礎代謝計算
3. **目標管理**: 筋トレ（増量）、減量、維持
4. **家計簿**: 支出登録、CSV一括登録（楽天カード）、仕訳管理

### ビジネスルール
- パスワードは8文字以上でBCryptでハッシュ化
- ユーザーデータは生涯保持（論理削除）
- BMI計算式: 体重(kg) ÷ (身長(m) × 身長(m))
- 基礎代謝計算: ハリス・ベネディクト方程式（改良版）

## Important Constraints

### 技術的制約
- **初期リリース**: PCブラウザのみ対応
- **データベース**: XAMPP MariaDBを使用
- **メール送信**: 初期リリースでは実装しない

### 機能的制約
- パスワードリセットは管理者による手動対応
- 食品登録の栄養素は基本項目のみ（詳細入力も可能）

## External Dependencies
- **楽天カード**: CSVフォーマットでの利用履歴インポート
- **将来対応**: iPhoneアプリとの通信を想定したAPI設計

## Documentation
詳細なドキュメントは `docs/` ディレクトリを参照：
- 要件定義書: docs/requirements.md
- 詳細設計書: docs/detailed_design.md
- API設計書: docs/api_design.md
- 開発タスク: docs/tickets.md
