# ライフナビ 詳細設計書

## 1. システムアーキテクチャ

### 1.1 全体構成

```
┌─────────────────────────────────────────────────┐
│          ブラウザ (React SPA)                    │
└─────────────────┬───────────────────────────────┘
                  │ HTTP/HTTPS
                  │ REST API
┌─────────────────▼───────────────────────────────┐
│      Spring Boot Application Server             │
│  ┌──────────────────────────────────────────┐   │
│  │         Controller Layer                 │   │
│  │  - AuthController                        │   │
│  │  - UserController                        │   │
│  │  - NutritionController                   │   │
│  │  - BodyDataController                    │   │
│  │  - FitnessGoalController                 │   │
│  │  - ExpenseController                     │   │
│  │  - CategoryController                    │   │
│  └──────────────┬───────────────────────────┘   │
│                 │                                │
│  ┌──────────────▼───────────────────────────┐   │
│  │         Service Layer                    │   │
│  │  - AuthService                           │   │
│  │  - UserService                           │   │
│  │  - FoodService                           │   │
│  │  - MealService                           │   │
│  │  - BodyDataService                       │   │
│  │  - FitnessGoalService                    │   │
│  │  - ExpenseService                        │   │
│  │  - CategoryService                       │   │
│  │  - CsvImportService                      │   │
│  └──────────────┬───────────────────────────┘   │
│                 │                                │
│  ┌──────────────▼───────────────────────────┐   │
│  │         Repository Layer (JPA)           │   │
│  │  - UserRepository                        │   │
│  │  - FoodRepository                        │   │
│  │  - MealRecordRepository                  │   │
│  │  - ExpenseRepository                     │   │
│  │  - etc...                                │   │
│  └──────────────┬───────────────────────────┘   │
└─────────────────┼───────────────────────────────┘
                  │ JDBC
┌─────────────────▼───────────────────────────────┐
│           MySQL (MariaDB)                        │
│  - Database: lifenavi_db                         │
│  - Port: 3306                                    │
└──────────────────────────────────────────────────┘
```

### 1.2 技術スタック詳細

#### バックエンド
- **フレームワーク**: Spring Boot 3.x
- **言語**: Java 17以上
- **ビルドツール**: Maven / Gradle
- **ORM**: Spring Data JPA (Hibernate)
- **セキュリティ**: Spring Security
- **パスワードハッシュ**: BCrypt
- **バリデーション**: Hibernate Validator

#### フロントエンド
- **フレームワーク**: React 18.x
- **言語**: JavaScript / TypeScript
- **状態管理**: React Context API または Redux
- **HTTPクライアント**: Axios
- **ルーティング**: React Router
- **UIライブラリ**: Material-UI または Ant Design

#### データベース
- **RDBMS**: MySQL 8.x (XAMPP MariaDB 10.x)
- **文字コード**: UTF-8mb4
- **照合順序**: utf8mb4_general_ci

---

## 2. データベース設計

### 2.1 テーブル定義

#### 2.1.1 users テーブル
ユーザーの基本情報を管理

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | ユーザーID |
| email | VARCHAR(255) | UNIQUE, NOT NULL | メールアドレス |
| password_hash | VARCHAR(255) | NOT NULL | ハッシュ化パスワード |
| username | VARCHAR(100) | NOT NULL | ユーザー名 |
| gender | ENUM('MALE','FEMALE') | NOT NULL | 性別 |
| birth_date | DATE | NOT NULL | 生年月日 |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |
| is_deleted | BOOLEAN | DEFAULT FALSE | 削除フラグ |

**インデックス**:
- PRIMARY KEY (id)
- UNIQUE INDEX (email)
- INDEX (is_deleted)

---

#### 2.1.2 user_profiles テーブル
ユーザーの詳細プロフィール情報

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | プロフィールID |
| user_id | BIGINT | FK, UNIQUE, NOT NULL | ユーザーID |
| activity_level | DECIMAL(3,2) | NULL | 生活活動強度指数 |
| activity_level_updated_at | DATETIME | NULL | 活動強度更新日時 |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |

**インデックス**:
- PRIMARY KEY (id)
- UNIQUE INDEX (user_id)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.3 body_measurements テーブル
身体測定データ（身長・体重）

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 測定ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| height | DECIMAL(5,2) | NOT NULL | 身長(cm) |
| weight | DECIMAL(5,2) | NOT NULL | 体重(kg) |
| bmi | DECIMAL(4,2) | NULL | BMI（自動計算） |
| measured_at | DATETIME | NOT NULL | 測定日時 |
| created_at | DATETIME | NOT NULL | 登録日時 |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, measured_at)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.4 fitness_goals テーブル
フィットネス目標設定

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 目標ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| goal_type | ENUM('BULKING','CUTTING','MAINTENANCE') | NOT NULL | 目標タイプ |
| target_weight | DECIMAL(5,2) | NULL | 目標体重(kg) |
| target_calories | INT | NULL | 目標カロリー(kcal) |
| started_at | DATETIME | NOT NULL | 開始日時 |
| ended_at | DATETIME | NULL | 終了日時 |
| is_active | BOOLEAN | DEFAULT TRUE | 有効フラグ |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, is_active)
- INDEX (user_id, started_at)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.5 foods テーブル
ユーザー登録食品マスタ

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 食品ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| food_name | VARCHAR(200) | NOT NULL | 食品名 |
| serving_size | DECIMAL(8,2) | NOT NULL | 分量 |
| serving_unit | VARCHAR(20) | NOT NULL | 単位（g, ml等） |
| calories | DECIMAL(8,2) | NOT NULL | エネルギー(kcal) |
| protein | DECIMAL(8,2) | NOT NULL | タンパク質(g) |
| fat | DECIMAL(8,2) | NOT NULL | 脂質(g) |
| carbohydrate | DECIMAL(8,2) | NOT NULL | 炭水化物(g) |
| dietary_fiber | DECIMAL(8,2) | NOT NULL | 食物繊維(g) |
| salt | DECIMAL(8,2) | NOT NULL | 塩分(g) |
| is_detailed | BOOLEAN | DEFAULT FALSE | 詳細入力フラグ |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |
| is_deleted | BOOLEAN | DEFAULT FALSE | 削除フラグ |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, is_deleted)
- INDEX (user_id, food_name)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.6 food_details テーブル
食品詳細栄養情報（微量栄養素）

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 詳細ID |
| food_id | BIGINT | FK, UNIQUE, NOT NULL | 食品ID |
| vitamin_a | DECIMAL(8,2) | NULL | ビタミンA(μg) |
| vitamin_b1 | DECIMAL(8,2) | NULL | ビタミンB1(mg) |
| vitamin_b2 | DECIMAL(8,2) | NULL | ビタミンB2(mg) |
| vitamin_b6 | DECIMAL(8,2) | NULL | ビタミンB6(mg) |
| vitamin_b12 | DECIMAL(8,2) | NULL | ビタミンB12(μg) |
| vitamin_c | DECIMAL(8,2) | NULL | ビタミンC(mg) |
| vitamin_d | DECIMAL(8,2) | NULL | ビタミンD(μg) |
| vitamin_e | DECIMAL(8,2) | NULL | ビタミンE(mg) |
| vitamin_k | DECIMAL(8,2) | NULL | ビタミンK(μg) |
| calcium | DECIMAL(8,2) | NULL | カルシウム(mg) |
| iron | DECIMAL(8,2) | NULL | 鉄(mg) |
| magnesium | DECIMAL(8,2) | NULL | マグネシウム(mg) |
| zinc | DECIMAL(8,2) | NULL | 亜鉛(mg) |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |

**インデックス**:
- PRIMARY KEY (id)
- UNIQUE INDEX (food_id)
- FOREIGN KEY (food_id) REFERENCES foods(id)

---

#### 2.1.7 meal_records テーブル
食事記録（親テーブル）

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 食事記録ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| meal_type | ENUM('BREAKFAST','LUNCH','DINNER','SNACK') | NOT NULL | 食事区分 |
| recorded_at | DATETIME | NOT NULL | 記録日時 |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |
| is_deleted | BOOLEAN | DEFAULT FALSE | 削除フラグ |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, recorded_at, is_deleted)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.8 meal_items テーブル
食事記録明細（子テーブル）

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 明細ID |
| meal_record_id | BIGINT | FK, NOT NULL | 食事記録ID |
| food_id | BIGINT | FK, NULL | 食品ID（登録食品から選択時） |
| item_name | VARCHAR(200) | NOT NULL | 項目名 |
| quantity | DECIMAL(8,2) | NOT NULL | 数量 |
| calories | DECIMAL(8,2) | NOT NULL | エネルギー(kcal) |
| protein | DECIMAL(8,2) | NOT NULL | タンパク質(g) |
| fat | DECIMAL(8,2) | NOT NULL | 脂質(g) |
| carbohydrate | DECIMAL(8,2) | NOT NULL | 炭水化物(g) |
| dietary_fiber | DECIMAL(8,2) | NOT NULL | 食物繊維(g) |
| salt | DECIMAL(8,2) | NOT NULL | 塩分(g) |
| is_custom | BOOLEAN | DEFAULT FALSE | カスタム入力フラグ |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (meal_record_id)
- INDEX (food_id)
- FOREIGN KEY (meal_record_id) REFERENCES meal_records(id)
- FOREIGN KEY (food_id) REFERENCES foods(id)

---

#### 2.1.9 expense_categories テーブル
支出仕訳マスタ

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | カテゴリID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| category_name | VARCHAR(100) | NOT NULL | 仕訳名 |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |
| is_deleted | BOOLEAN | DEFAULT FALSE | 削除フラグ |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, is_deleted)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

#### 2.1.10 expense_items テーブル
支出項目マスタ

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 項目ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| item_uuid | VARCHAR(36) | UNIQUE, NOT NULL | 項目UUID |
| item_name | VARCHAR(200) | NOT NULL | 項目名 |
| category_id | BIGINT | FK, NULL | カテゴリID |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |

**インデックス**:
- PRIMARY KEY (id)
- UNIQUE INDEX (item_uuid)
- INDEX (user_id, item_name)
- FOREIGN KEY (user_id) REFERENCES users(id)
- FOREIGN KEY (category_id) REFERENCES expense_categories(id)

---

#### 2.1.11 expenses テーブル
支出記録

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 支出ID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| expense_item_id | BIGINT | FK, NOT NULL | 支出項目ID |
| amount | DECIMAL(12,2) | NOT NULL | 金額 |
| expense_date | DATE | NOT NULL | 支出日 |
| memo | TEXT | NULL | メモ |
| source_type | ENUM('MANUAL','CSV_IMPORT') | NOT NULL | 登録方法 |
| created_at | DATETIME | NOT NULL | 作成日時 |
| updated_at | DATETIME | NOT NULL | 更新日時 |
| is_deleted | BOOLEAN | DEFAULT FALSE | 削除フラグ |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, expense_date, is_deleted)
- INDEX (expense_item_id)
- FOREIGN KEY (user_id) REFERENCES users(id)
- FOREIGN KEY (expense_item_id) REFERENCES expense_items(id)

---

#### 2.1.12 password_resets テーブル
パスワードリセット管理

| カラム名 | 型 | 制約 | 説明 |
|---------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | リセットID |
| user_id | BIGINT | FK, NOT NULL | ユーザーID |
| temp_password_hash | VARCHAR(255) | NOT NULL | 一時パスワード（ハッシュ化） |
| created_by_admin | BIGINT | NOT NULL | 管理者ID |
| expires_at | DATETIME | NOT NULL | 有効期限 |
| is_used | BOOLEAN | DEFAULT FALSE | 使用済みフラグ |
| created_at | DATETIME | NOT NULL | 作成日時 |

**インデックス**:
- PRIMARY KEY (id)
- INDEX (user_id, is_used)
- FOREIGN KEY (user_id) REFERENCES users(id)

---

## 3. ビジネスロジック設計

### 3.1 認証・認可

#### 3.1.1 ログイン処理
```
1. ユーザーがメールアドレスとパスワードを入力
2. AuthService.authenticate()を呼び出し
3. メールアドレスでユーザーを検索
4. 見つからない場合: UnauthorizedException
5. PasswordEncoderでパスワードを検証
6. 不一致の場合: UnauthorizedException
7. セッションにユーザーIDを保存
8. ユーザー情報を返却
```

#### 3.1.2 パスワードリセット処理
```
1. 管理者がユーザーIDを指定してリセット実行
2. 一時パスワードをランダム生成（12文字）
3. BCryptでハッシュ化してpassword_resetsテーブルに保存
4. 有効期限を24時間後に設定
5. 一時パスワード（平文）を管理者に返却
6. 管理者がユーザーに通知

ユーザーが一時パスワードでログイン:
1. 通常のログイン処理を実行
2. ログイン成功後、password_resetsテーブルをチェック
3. 未使用の有効なリセット記録がある場合、パスワード変更画面へリダイレクト
4. 新パスワード設定後、is_used=trueに更新
```

---

### 3.2 栄養管理

#### 3.2.1 食品登録処理
```
簡易入力モード:
1. 基本栄養素（三大栄養素、食物繊維、塩分）を入力
2. Foodエンティティを作成
3. is_detailed = false
4. 保存

詳細入力モード:
1. 基本栄養素を入力
2. Foodエンティティを作成
3. is_detailed = true
4. FoodDetailエンティティを作成
5. 微量栄養素を設定
6. トランザクション内で両方を保存
```

#### 3.2.2 食事記録処理
```
1. MealRecordエンティティを作成
2. meal_type, recorded_atを設定
3. 各食品項目に対して:
   a. 登録食品から選択の場合:
      - food_idを設定
      - 食品情報×数量で栄養素を計算
   b. カスタム入力の場合:
      - is_custom = true
      - 入力値をそのまま設定
4. MealItemエンティティのリストを作成
5. トランザクション内でMealRecordとMealItemsを保存
```

#### 3.2.3 日別栄養集計処理
```
1. 指定日の全食事記録を取得（WHERE recorded_at BETWEEN start AND end）
2. 各MealRecordに紐づくMealItemsを取得
3. 栄養素ごとに合計を計算:
   - SUM(calories), SUM(protein), SUM(fat), etc.
4. 食事区分別の集計も計算
5. NutritionSummaryオブジェクトを返却
```

#### 3.2.4 月別栄養集計処理
```
1. 指定月の全日付に対して日別集計を実行
2. 各日の栄養素合計を配列に格納
3. 平均値を計算（合計 ÷ 記録日数）
4. MonthlyNutritionSummaryオブジェクトを返却
```

---

### 3.3 身体データ管理

#### 3.3.1 BMI計算処理
```
BMI = 体重(kg) ÷ (身長(m) × 身長(m))

1. 身長をcmからmに変換（height / 100）
2. 上記式で計算
3. 小数点第2位で四捨五入
```

#### 3.3.2 基礎代謝計算処理
```
ハリス・ベネディクト方程式（改良版）を使用:

男性:
BMR = 13.397 × 体重(kg) + 4.799 × 身長(cm) - 5.677 × 年齢 + 88.362

女性:
BMR = 9.247 × 体重(kg) + 3.098 × 身長(cm) - 4.330 × 年齢 + 447.593

1. 最新の体重・身長を取得
2. ユーザーの生年月日から年齢を計算
3. 性別に応じた式で基礎代謝を計算
4. 整数値に丸める
```

---

### 3.4 フィットネス目標

#### 3.4.1 目標カロリー計算処理
```
1. 基礎代謝を計算（上記式）
2. 生活活動強度指数を取得
3. 維持カロリー = 基礎代謝 × 活動強度指数
4. 目標タイプに応じて調整:
   - BULKING: +300kcal
   - CUTTING: -500kcal
   - MAINTENANCE: ±0kcal
5. 目標カロリーを返却
```

#### 3.4.2 目標乖離計算処理
```
1. 現在有効な目標を取得
2. 目標開始日を取得
3. 最新の体重を取得
4. 目標体重との差を計算（現在体重 - 目標体重）
5. 経過日数を計算（現在日 - 開始日）
6. GoalDeviationオブジェクトを返却
```

---

### 3.5 家計簿

#### 3.5.1 支出登録処理
```
手動登録:
1. ExpenseCreateRequestを受け取る
2. item_nameでExpenseItemを検索
3. 存在しない場合:
   - 新規ExpenseItemを作成
   - UUIDを生成して設定
   - category_idを設定
4. Expenseエンティティを作成
5. source_type = MANUAL
6. 保存
```

#### 3.5.2 CSV一括登録処理
```
1. CSVファイルをパース
2. 各行に対して:
   a. 利用日、金額、店名を抽出
   b. 店名でExpenseItemを検索
   c. 存在しない場合:
      - 新規ExpenseItemを作成
      - UUIDを生成
      - category_idはNULL（未分類）
   d. Expenseエンティティを作成
   e. source_type = CSV_IMPORT
3. バッチインサート
4. インポート結果を返却（成功件数、スキップ件数、未分類件数）
```

#### 3.5.3 仕訳設定処理
```
1. ExpenseItemのcategory_idを更新
2. 同じitem_name（UUID）を持つすべてのExpenseに反映
   - ExpenseはExpenseItemを参照するため、自動的に反映される
```

#### 3.5.4 月別集計処理
```
1. 指定月の全支出を取得
2. 仕訳別にGROUP BYして金額を集計
3. 各仕訳の構成比を計算（金額 ÷ 総額 × 100）
4. ExpenseSummaryオブジェクトを返却
```

---

## 4. フロントエンド設計

### 4.1 コンポーネント構成

```
src/
├── components/
│   ├── auth/
│   │   ├── LoginForm.jsx
│   │   ├── RegisterForm.jsx
│   │   └── PasswordResetForm.jsx
│   ├── nutrition/
│   │   ├── FoodList.jsx
│   │   ├── FoodForm.jsx
│   │   ├── MealRecordForm.jsx
│   │   ├── DailyNutritionSummary.jsx
│   │   └── MonthlyNutritionSummary.jsx
│   ├── body/
│   │   ├── BodyMeasurementForm.jsx
│   │   ├── BodyMeasurementChart.jsx
│   │   └── BMIDisplay.jsx
│   ├── fitness/
│   │   ├── GoalSettingForm.jsx
│   │   ├── CurrentGoalDisplay.jsx
│   │   └── GoalDeviationChart.jsx
│   ├── expense/
│   │   ├── ExpenseForm.jsx
│   │   ├── ExpenseList.jsx
│   │   ├── CsvImportForm.jsx
│   │   ├── CategoryManagement.jsx
│   │   └── MonthlySummary.jsx
│   ├── common/
│   │   ├── Header.jsx
│   │   ├── Sidebar.jsx
│   │   ├── Loading.jsx
│   │   └── ErrorMessage.jsx
│   └── dashboard/
│       └── Dashboard.jsx
├── pages/
│   ├── LoginPage.jsx
│   ├── RegisterPage.jsx
│   ├── DashboardPage.jsx
│   ├── NutritionPage.jsx
│   ├── BodyDataPage.jsx
│   ├── FitnessGoalPage.jsx
│   └── ExpensePage.jsx
├── services/
│   ├── api.js
│   ├── authService.js
│   ├── nutritionService.js
│   ├── bodyDataService.js
│   ├── fitnessService.js
│   └── expenseService.js
├── context/
│   └── AuthContext.jsx
├── hooks/
│   ├── useAuth.js
│   ├── useNutrition.js
│   └── useExpense.js
└── utils/
    ├── dateUtils.js
    ├── nutritionCalc.js
    └── validation.js
```

### 4.2 状態管理

#### 4.2.1 認証状態
```javascript
AuthContext:
- user: ユーザー情報
- isAuthenticated: 認証状態
- login(email, password): ログイン処理
- logout(): ログアウト処理
- register(data): 登録処理
```

#### 4.2.2 ページ単位の状態
各ページコンポーネントでuseStateを使用してローカル状態を管理:
- フォーム入力値
- 一覧データ
- ローディング状態
- エラーメッセージ

---

## 5. セキュリティ設計

### 5.1 認証・認可

#### 5.1.1 セッション管理
```
- Spring SecurityのHttpSessionを使用
- セッションタイムアウト: 30分
- CookieにはHttpOnly、Secure属性を付与
- CSRF保護を有効化
```

#### 5.1.2 パスワードポリシー
```
- 最小長: 8文字
- ハッシュアルゴリズム: BCrypt
- ストレッチング回数: 10ラウンド
- パスワードは平文で保存しない
```

### 5.2 入力検証

#### 5.2.1 バリデーション
```
サーバーサイド:
- @Valid, @NotNull, @NotBlank等のアノテーション
- 独自バリデータでビジネスルールを検証

クライアントサイド:
- HTML5バリデーション
- 独自バリデーション関数
```

#### 5.2.2 SQLインジェクション対策
```
- Spring Data JPAのメソッド名クエリを優先使用
- カスタムクエリは@Queryアノテーション + 名前付きパラメータ
- PreparedStatementを使用（JPAが自動処理）
```

### 5.3 XSS対策
```
- 入力値のエスケープ処理（Reactが自動処理）
- dangerouslySetInnerHTMLの使用を避ける
- Content-Security-Policyヘッダーの設定
```

---

## 6. エラーハンドリング

### 6.1 例外クラス

```java
- ResourceNotFoundException: リソースが見つからない
- InvalidRequestException: リクエストが不正
- UnauthorizedException: 認証エラー
- DuplicateResourceException: リソースの重複
```

### 6.2 グローバル例外ハンドラ

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
        ResourceNotFoundException ex
    ) {
        // 404エラーレスポンスを返却
    }
    
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
        InvalidRequestException ex
    ) {
        // 400エラーレスポンスを返却
    }
    
    // その他の例外ハンドラ...
}
```

---

## 7. ログ設計

### 7.1 ログレベル

| レベル | 用途 |
|--------|------|
| ERROR | システムエラー、例外 |
| WARN | 警告、非推奨機能の使用 |
| INFO | 主要な処理の開始・終了 |
| DEBUG | 詳細なデバッグ情報 |

### 7.2 ログ出力項目

```
- タイムスタンプ
- ログレベル
- クラス名・メソッド名
- メッセージ
- ユーザーID（認証済みの場合）
- リクエストID（トレーサビリティ用）
```

---

## 8. テスト設計

### 8.1 単体テスト

#### バックエンド
- JUnit 5
- Mockito
- 各Serviceクラスのメソッドをテスト
- カバレッジ目標: 80%以上

#### フロントエンド
- Jest
- React Testing Library
- 各コンポーネントの動作をテスト

### 8.2 統合テスト

- Spring Boot Test
- TestContainersでMySQLを起動
- API単位での統合テスト

---

## 9. デプロイ設計

### 9.1 開発環境

```
- OS: Windows / macOS / Linux
- DB: XAMPP MariaDB (localhost:3306)
- Backend: Spring Boot embedded Tomcat (localhost:8080)
- Frontend: React Dev Server (localhost:3000)
```

### 9.2 本番環境（将来）

```
- Webサーバー: Nginx
- APサーバー: Spring Boot (jar実行)
- DB: MySQL (専用サーバー)
- HTTPS: Let's Encrypt
```

---

## 10. パフォーマンス最適化

### 10.1 データベース

- 適切なインデックスの設定
- N+1問題の回避（@EntityGraphの活用）
- ページネーションの実装

### 10.2 API

- 不要なデータの除外（DTOの活用）
- キャッシュの活用（Spring Cache）
- 非同期処理（@Asyncの活用）

### 10.3 フロントエンド

- コンポーネントのメモ化（React.memo）
- 遅延ローディング（React.lazy）
- 画像の最適化

---

**文書バージョン**: 1.0  
**最終更新日**: 2025-10-29  
**作成者**: Claude (Anthropic)
