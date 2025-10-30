# ライフナビ API設計書

## 1. 概要

### 1.1 APIの基本情報
- **ベースURL**: `http://localhost:8080/api/v1`
- **認証方式**: セッションベース認証
- **レスポンス形式**: JSON
- **文字エンコーディング**: UTF-8

### 1.2 共通レスポンス形式

#### 成功時
```json
{
  "success": true,
  "data": { ... },
  "message": "Success message"
}
```

#### エラー時
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Error message",
    "details": "Detailed error information"
  }
}
```

### 1.3 共通エラーコード

| コード | 説明 |
|--------|------|
| 400 | Bad Request - リクエストが不正 |
| 401 | Unauthorized - 認証が必要 |
| 403 | Forbidden - アクセス権限なし |
| 404 | Not Found - リソースが見つからない |
| 409 | Conflict - リソースの競合 |
| 500 | Internal Server Error - サーバーエラー |

---

## 2. 認証API

### 2.1 ログイン

**エンドポイント**: `POST /auth/login`

**説明**: ユーザー認証を行い、セッションを確立する

**リクエストボディ**:
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "user": {
      "id": 1,
      "email": "user@example.com",
      "username": "John Doe"
    }
  },
  "message": "Login successful"
}
```

**エラーレスポンス** (401 Unauthorized):
```json
{
  "success": false,
  "error": {
    "code": "INVALID_CREDENTIALS",
    "message": "Invalid email or password"
  }
}
```

---

### 2.2 アカウント登録

**エンドポイント**: `POST /auth/register`

**説明**: 新規ユーザーアカウントを作成する

**リクエストボディ**:
```json
{
  "email": "newuser@example.com",
  "password": "password123",
  "username": "Jane Doe",
  "gender": "FEMALE",
  "birthDate": "1990-05-15"
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "user": {
      "id": 2,
      "email": "newuser@example.com",
      "username": "Jane Doe"
    }
  },
  "message": "Registration successful"
}
```

**エラーレスポンス** (409 Conflict):
```json
{
  "success": false,
  "error": {
    "code": "EMAIL_ALREADY_EXISTS",
    "message": "Email address is already registered"
  }
}
```

---

### 2.3 ログアウト

**エンドポイント**: `POST /auth/logout`

**説明**: 現在のセッションを破棄する

**リクエストボディ**: なし

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Logout successful"
}
```

---

### 2.4 パスワードリセット（管理者用）

**エンドポイント**: `POST /auth/password-reset`

**説明**: 管理者がユーザーのパスワードをリセットする

**リクエストボディ**:
```json
{
  "userId": 1,
  "adminId": 999
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "temporaryPassword": "TempPass123!"
  },
  "message": "Password reset successful"
}
```

---

### 2.5 パスワード再設定

**エンドポイント**: `POST /auth/password-change`

**説明**: 一時パスワードで新しいパスワードを設定する

**リクエストボディ**:
```json
{
  "temporaryPassword": "TempPass123!",
  "newPassword": "NewSecurePass456!"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Password changed successfully"
}
```

---

## 3. ユーザー管理API

### 3.1 プロフィール取得

**エンドポイント**: `GET /users/profile`

**説明**: 現在ログイン中のユーザーのプロフィールを取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "email": "user@example.com",
    "username": "John Doe",
    "gender": "MALE",
    "birthDate": "1985-03-20",
    "activityLevel": 1.75,
    "createdAt": "2025-01-01T00:00:00"
  }
}
```

---

### 3.2 プロフィール更新

**エンドポイント**: `PUT /users/profile`

**説明**: ユーザーのプロフィール情報を更新

**リクエストボディ**:
```json
{
  "username": "John Updated",
  "gender": "MALE",
  "birthDate": "1985-03-20"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "John Updated",
    "gender": "MALE",
    "birthDate": "1985-03-20"
  },
  "message": "Profile updated successfully"
}
```

---

### 3.3 生活活動強度の更新

**エンドポイント**: `PUT /users/activity-level`

**説明**: 生活活動強度指数を更新

**リクエストボディ**:
```json
{
  "activityLevel": 2.0
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "activityLevel": 2.0,
    "updatedAt": "2025-10-29T12:00:00"
  },
  "message": "Activity level updated successfully"
}
```

---

### 3.4 パスワード変更

**エンドポイント**: `PUT /users/password`

**説明**: 現在のパスワードを変更

**リクエストボディ**:
```json
{
  "currentPassword": "oldPassword123",
  "newPassword": "newPassword456"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Password changed successfully"
}
```

---

## 4. 栄養管理API

### 4.1 食品登録

**エンドポイント**: `POST /nutrition/foods`

**説明**: 新しい食品を登録

**リクエストボディ（簡易入力）**:
```json
{
  "foodName": "白米",
  "servingSize": 150,
  "servingUnit": "g",
  "calories": 234,
  "protein": 3.75,
  "fat": 0.45,
  "carbohydrate": 55.65,
  "dietaryFiber": 0.45,
  "salt": 0.0,
  "isDetailed": false
}
```

**リクエストボディ（詳細入力）**:
```json
{
  "foodName": "白米",
  "servingSize": 150,
  "servingUnit": "g",
  "calories": 234,
  "protein": 3.75,
  "fat": 0.45,
  "carbohydrate": 55.65,
  "dietaryFiber": 0.45,
  "salt": 0.0,
  "isDetailed": true,
  "detailData": {
    "vitaminA": 0.0,
    "vitaminB1": 0.03,
    "vitaminB2": 0.015,
    "vitaminB6": 0.045,
    "vitaminB12": 0.0,
    "vitaminC": 0.0,
    "vitaminD": 0.0,
    "vitaminE": 0.15,
    "vitaminK": 0.0,
    "calcium": 4.5,
    "iron": 0.15,
    "magnesium": 10.5,
    "zinc": 0.9
  }
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "foodName": "白米",
    "servingSize": 150,
    "calories": 234,
    "createdAt": "2025-10-29T12:00:00"
  },
  "message": "Food registered successfully"
}
```

---

### 4.2 食品一覧取得

**エンドポイント**: `GET /nutrition/foods`

**説明**: ユーザーが登録した食品一覧を取得

**クエリパラメータ**:
- `page` (optional): ページ番号（デフォルト: 0）
- `size` (optional): 1ページあたりの件数（デフォルト: 20）
- `keyword` (optional): 食品名での検索キーワード

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "foods": [
      {
        "id": 1,
        "foodName": "白米",
        "servingSize": 150,
        "servingUnit": "g",
        "calories": 234,
        "protein": 3.75,
        "fat": 0.45,
        "carbohydrate": 55.65,
        "dietaryFiber": 0.45,
        "salt": 0.0
      }
    ],
    "totalPages": 1,
    "totalElements": 1,
    "currentPage": 0
  }
}
```

---

### 4.3 食品詳細取得

**エンドポイント**: `GET /nutrition/foods/{foodId}`

**説明**: 特定の食品の詳細情報を取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "foodName": "白米",
    "servingSize": 150,
    "servingUnit": "g",
    "calories": 234,
    "protein": 3.75,
    "fat": 0.45,
    "carbohydrate": 55.65,
    "dietaryFiber": 0.45,
    "salt": 0.0,
    "isDetailed": true,
    "detailData": {
      "vitaminA": 0.0,
      "vitaminB1": 0.03,
      "calcium": 4.5,
      "iron": 0.15
    }
  }
}
```

---

### 4.4 食品更新

**エンドポイント**: `PUT /nutrition/foods/{foodId}`

**説明**: 登録済み食品の情報を更新

**リクエストボディ**: 4.1と同じ形式

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "foodName": "白米（更新後）",
    "updatedAt": "2025-10-29T13:00:00"
  },
  "message": "Food updated successfully"
}
```

---

### 4.5 食品削除

**エンドポイント**: `DELETE /nutrition/foods/{foodId}`

**説明**: 登録済み食品を削除（論理削除）

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Food deleted successfully"
}
```

---

### 4.6 食事記録

**エンドポイント**: `POST /nutrition/meals`

**説明**: 食事を記録する

**リクエストボディ**:
```json
{
  "mealType": "BREAKFAST",
  "recordedAt": "2025-10-29T08:00:00",
  "items": [
    {
      "foodId": 1,
      "quantity": 1.0
    },
    {
      "isCustom": true,
      "itemName": "目玉焼き",
      "calories": 90,
      "protein": 6.5,
      "fat": 6.0,
      "carbohydrate": 0.5,
      "dietaryFiber": 0.0,
      "salt": 0.3
    }
  ]
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "mealType": "BREAKFAST",
    "recordedAt": "2025-10-29T08:00:00",
    "totalCalories": 324,
    "items": [
      {
        "id": 1,
        "itemName": "白米",
        "calories": 234
      },
      {
        "id": 2,
        "itemName": "目玉焼き",
        "calories": 90
      }
    ]
  },
  "message": "Meal recorded successfully"
}
```

---

### 4.7 日別食事取得

**エンドポイント**: `GET /nutrition/meals`

**説明**: 指定日の食事記録を取得

**クエリパラメータ**:
- `date` (required): 日付 (YYYY-MM-DD形式)

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "date": "2025-10-29",
    "meals": [
      {
        "id": 1,
        "mealType": "BREAKFAST",
        "recordedAt": "2025-10-29T08:00:00",
        "totalCalories": 324,
        "items": [...]
      },
      {
        "id": 2,
        "mealType": "LUNCH",
        "recordedAt": "2025-10-29T12:30:00",
        "totalCalories": 650,
        "items": [...]
      }
    ]
  }
}
```

---

### 4.8 日別栄養サマリー

**エンドポイント**: `GET /nutrition/daily-summary`

**説明**: 指定日の栄養摂取量の合計を取得

**クエリパラメータ**:
- `date` (required): 日付 (YYYY-MM-DD形式)

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "date": "2025-10-29",
    "summary": {
      "totalCalories": 2100,
      "totalProtein": 80.5,
      "totalFat": 60.2,
      "totalCarbohydrate": 280.5,
      "totalDietaryFiber": 18.5,
      "totalSalt": 8.2
    },
    "byMealType": {
      "BREAKFAST": {
        "calories": 324,
        "protein": 10.25
      },
      "LUNCH": {
        "calories": 650,
        "protein": 25.5
      },
      "DINNER": {
        "calories": 800,
        "protein": 35.0
      },
      "SNACK": {
        "calories": 326,
        "protein": 9.75
      }
    }
  }
}
```

---

### 4.9 月別栄養サマリー

**エンドポイント**: `GET /nutrition/monthly-summary`

**説明**: 指定月の平均栄養摂取量を取得

**クエリパラメータ**:
- `yearMonth` (required): 年月 (YYYY-MM形式)

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "yearMonth": "2025-10",
    "averageDailyIntake": {
      "calories": 2050,
      "protein": 78.5,
      "fat": 58.3,
      "carbohydrate": 275.0,
      "dietaryFiber": 17.8,
      "salt": 7.9
    },
    "daysRecorded": 29
  }
}
```

---

### 4.10 食事記録更新

**エンドポイント**: `PUT /nutrition/meals/{mealId}`

**説明**: 記録済みの食事を更新

**リクエストボディ**: 4.6と同じ形式

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Meal updated successfully"
}
```

---

### 4.11 食事記録削除

**エンドポイント**: `DELETE /nutrition/meals/{mealId}`

**説明**: 記録済みの食事を削除（論理削除）

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Meal deleted successfully"
}
```

---

## 5. 身体データ管理API

### 5.1 身体データ記録

**エンドポイント**: `POST /body-data/measurements`

**説明**: 身長と体重を記録

**リクエストボディ**:
```json
{
  "height": 175.5,
  "weight": 70.2,
  "measuredAt": "2025-10-29T07:00:00"
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "height": 175.5,
    "weight": 70.2,
    "bmi": 22.8,
    "measuredAt": "2025-10-29T07:00:00"
  },
  "message": "Body measurement recorded successfully"
}
```

---

### 5.2 身体データ取得

**エンドポイント**: `GET /body-data/measurements`

**説明**: 期間を指定して身体データを取得

**クエリパラメータ**:
- `startDate` (optional): 開始日 (YYYY-MM-DD形式)
- `endDate` (optional): 終了日 (YYYY-MM-DD形式)

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "measurements": [
      {
        "id": 1,
        "height": 175.5,
        "weight": 70.2,
        "bmi": 22.8,
        "measuredAt": "2025-10-29T07:00:00"
      },
      {
        "id": 2,
        "height": 175.5,
        "weight": 69.8,
        "bmi": 22.7,
        "measuredAt": "2025-10-22T07:00:00"
      }
    ]
  }
}
```

---

### 5.3 最新身体データ取得

**エンドポイント**: `GET /body-data/measurements/latest`

**説明**: 最新の身体データを取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "height": 175.5,
    "weight": 70.2,
    "bmi": 22.8,
    "measuredAt": "2025-10-29T07:00:00"
  }
}
```

---

## 6. フィットネス目標API

### 6.1 目標設定

**エンドポイント**: `POST /fitness/goals`

**説明**: 身体づくりの目標を設定

**リクエストボディ**:
```json
{
  "goalType": "CUTTING",
  "targetWeight": 68.0,
  "targetCalories": 1800
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "goalType": "CUTTING",
    "targetWeight": 68.0,
    "targetCalories": 1800,
    "startedAt": "2025-10-29T12:00:00",
    "isActive": true
  },
  "message": "Fitness goal set successfully"
}
```

---

### 6.2 現在の目標取得

**エンドポイント**: `GET /fitness/goals/current`

**説明**: 現在有効な目標を取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "goalType": "CUTTING",
    "targetWeight": 68.0,
    "targetCalories": 1800,
    "startedAt": "2025-10-29T12:00:00",
    "currentWeight": 70.2,
    "weightDeviation": 2.2,
    "daysElapsed": 7
  }
}
```

---

### 6.3 目標履歴取得

**エンドポイント**: `GET /fitness/goals/history`

**説明**: 過去の目標設定履歴を取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "goals": [
      {
        "id": 1,
        "goalType": "CUTTING",
        "targetWeight": 68.0,
        "startedAt": "2025-10-29T12:00:00",
        "endedAt": null,
        "isActive": true
      },
      {
        "id": 0,
        "goalType": "MAINTENANCE",
        "targetWeight": 70.0,
        "startedAt": "2025-09-01T00:00:00",
        "endedAt": "2025-10-29T12:00:00",
        "isActive": false
      }
    ]
  }
}
```

---

### 6.4 目標カロリー計算

**エンドポイント**: `GET /fitness/target-calories`

**説明**: 現在の設定に基づいて目標カロリーを計算

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "basalMetabolicRate": 1650,
    "activityLevel": 1.75,
    "maintenanceCalories": 2888,
    "goalType": "CUTTING",
    "targetCalories": 2388,
    "adjustment": -500
  }
}
```

---

## 7. 家計簿API

### 7.1 支出登録

**エンドポイント**: `POST /expenses`

**説明**: 支出を手動で登録

**リクエストボディ**:
```json
{
  "itemName": "セブンイレブン",
  "amount": 850,
  "expenseDate": "2025-10-29",
  "categoryId": 1,
  "memo": "昼食購入"
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "itemName": "セブンイレブン",
    "amount": 850,
    "expenseDate": "2025-10-29",
    "categoryName": "食費",
    "createdAt": "2025-10-29T14:00:00"
  },
  "message": "Expense recorded successfully"
}
```

---

### 7.2 CSV一括登録

**エンドポイント**: `POST /expenses/import-csv`

**説明**: 楽天カードのCSVから一括登録

**リクエスト**:
- Content-Type: multipart/form-data
- file: CSVファイル

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "imported": 45,
    "skipped": 2,
    "needsCategorization": 30
  },
  "message": "CSV import completed"
}
```

---

### 7.3 月別支出取得

**エンドポイント**: `GET /expenses`

**説明**: 指定月の支出一覧を取得

**クエリパラメータ**:
- `yearMonth` (required): 年月 (YYYY-MM形式)
- `categoryId` (optional): カテゴリでフィルタ

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "yearMonth": "2025-10",
    "expenses": [
      {
        "id": 1,
        "itemName": "セブンイレブン",
        "amount": 850,
        "expenseDate": "2025-10-29",
        "categoryName": "食費",
        "memo": "昼食購入"
      }
    ],
    "totalAmount": 125000
  }
}
```

---

### 7.4 月別支出サマリー

**エンドポイント**: `GET /expenses/monthly-summary`

**説明**: 指定月の支出を仕訳別に集計

**クエリパラメータ**:
- `yearMonth` (required): 年月 (YYYY-MM形式)

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "yearMonth": "2025-10",
    "totalAmount": 125000,
    "categoryBreakdown": [
      {
        "categoryId": 1,
        "categoryName": "食費",
        "amount": 45000,
        "percentage": 36.0
      },
      {
        "categoryId": 2,
        "categoryName": "光熱費",
        "amount": 15000,
        "percentage": 12.0
      },
      {
        "categoryId": 3,
        "categoryName": "遊興費",
        "amount": 30000,
        "percentage": 24.0
      },
      {
        "categoryId": 4,
        "categoryName": "交通費",
        "amount": 20000,
        "percentage": 16.0
      },
      {
        "categoryId": null,
        "categoryName": "未分類",
        "amount": 15000,
        "percentage": 12.0
      }
    ]
  }
}
```

---

### 7.5 支出更新

**エンドポイント**: `PUT /expenses/{expenseId}`

**説明**: 登録済み支出を更新

**リクエストボディ**:
```json
{
  "itemName": "セブンイレブン",
  "amount": 850,
  "expenseDate": "2025-10-29",
  "categoryId": 1,
  "memo": "昼食購入（更新）"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Expense updated successfully"
}
```

---

### 7.6 支出削除

**エンドポイント**: `DELETE /expenses/{expenseId}`

**説明**: 登録済み支出を削除（論理削除）

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Expense deleted successfully"
}
```

---

### 7.7 支出項目の仕訳設定

**エンドポイント**: `PUT /expenses/{expenseId}/category`

**説明**: 支出に仕訳を割り当てる

**リクエストボディ**:
```json
{
  "categoryId": 1
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Category assigned successfully"
}
```

---

## 8. 仕訳管理API

### 8.1 仕訳作成

**エンドポイント**: `POST /categories`

**説明**: 新しい仕訳を作成

**リクエストボディ**:
```json
{
  "categoryName": "TCG代"
}
```

**レスポンス** (201 Created):
```json
{
  "success": true,
  "data": {
    "id": 5,
    "categoryName": "TCG代",
    "createdAt": "2025-10-29T15:00:00"
  },
  "message": "Category created successfully"
}
```

---

### 8.2 仕訳一覧取得

**エンドポイント**: `GET /categories`

**説明**: ユーザーの仕訳一覧を取得

**レスポンス** (200 OK):
```json
{
  "success": true,
  "data": {
    "categories": [
      {
        "id": 1,
        "categoryName": "食費"
      },
      {
        "id": 2,
        "categoryName": "光熱費"
      },
      {
        "id": 5,
        "categoryName": "TCG代"
      }
    ]
  }
}
```

---

### 8.3 仕訳更新

**エンドポイント**: `PUT /categories/{categoryId}`

**説明**: 仕訳名を変更

**リクエストボディ**:
```json
{
  "categoryName": "カードゲーム代"
}
```

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Category updated successfully"
}
```

---

### 8.4 仕訳削除

**エンドポイント**: `DELETE /categories/{categoryId}`

**説明**: 仕訳を削除（論理削除）

**レスポンス** (200 OK):
```json
{
  "success": true,
  "message": "Category deleted successfully"
}
```

---

## 9. セキュリティ考慮事項

### 9.1 認証
- すべてのAPI（/auth配下を除く）は認証が必要
- セッションタイムアウト: 30分
- セッションCookieはHttpOnly、Secure属性を付与

### 9.2 入力検証
- すべての入力値に対してバリデーションを実施
- SQLインジェクション対策（PreparedStatement使用）
- XSS対策（入力値のサニタイズ）

### 9.3 パスワード
- ハッシュ化アルゴリズム: BCrypt
- 最小文字数: 8文字
- ハッシュ化強度: ラウンド数10

### 9.4 CORS設定
- 許可するオリジン: フロントエンドのドメインのみ
- 許可するメソッド: GET, POST, PUT, DELETE
- 認証情報の送信を許可

---

## 10. レート制限

現時点ではレート制限は実装しない。将来的に以下を検討:
- 認証API: 5回/分
- その他API: 100回/分

---

**文書バージョン**: 1.0  
**最終更新日**: 2025-10-29  
**作成者**: Claude (Anthropic)
