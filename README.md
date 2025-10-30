# ライフナビ (LifeNavi)

日々の生活における栄養管理と家計管理を一元的に記録・分析できるWebアプリケーション

## プロジェクト概要

ライフナビは、ユーザーが自身の健康状態と経済状態を可視化し、より良い生活習慣の形成を支援するシステムです。

### 主な機能

- **栄養管理**: 食品登録、食事記録、栄養統計
- **身体データ管理**: 体重、身長、BMI計算、基礎代謝計算
- **目標管理**: 筋トレ（増量）、減量、維持
- **家計簿**: 支出登録、CSV一括登録、仕訳管理

## 技術スタック

### バックエンド
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security
- MySQL (XAMPP MariaDB 10.4.32)

### フロントエンド
- React 19.2.0
- Node.js 22.x

### ツール
- Maven
- Git
- serena (MCP - セマンティック検索)
- openspec (ドキュメント管理)

## プロジェクト構造

```
LifeNavi/
├── backend/           # Spring Bootアプリケーション
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
├── frontend/          # Reactアプリケーション
│   ├── src/
│   ├── public/
│   └── package.json
├── docs/              # プロジェクトドキュメント
├── openspec/          # OpenSpecドキュメント
├── CLAUDE.md          # AI支援用設定
└── README.md
```

## セットアップ

### 前提条件

- Java 17以上
- Node.js 18以上
- MySQL (XAMPP MariaDB)
- Git

### データベースのセットアップ

```sql
CREATE DATABASE lifenavi_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

### バックエンドの起動

```bash
cd backend
mvn spring-boot:run
```

### フロントエンドの起動

```bash
cd frontend
npm install
npm start
```

## ドキュメント

詳細なドキュメントは`docs/`ディレクトリを参照してください：

- [要件定義書](docs/requirements.md)
- [詳細設計書](docs/detailed_design.md)
- [API設計書](docs/api_design.md)
- [開発タスク](docs/tickets.md)

## ライセンス

このプロジェクトは個人学習用です。

## 作成者

- Claude (Anthropic)
- Version: 1.0
- Date: 2025-10-30
