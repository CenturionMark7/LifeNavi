# 次回作業: Phase 7 - 認証画面

## 📋 作業概要

Phase 7では、ログイン画面と新規登録画面を実装します。

### T-701: ログイン画面の実装（見積: 1.5日）

#### タスク内容
- [ ] LoginPageコンポーネント作成
  - ファイル: `frontend/src/pages/LoginPage.jsx`
  - Ant DesignのFormコンポーネントを使用
  - バリデーション実装（email, password必須）

- [ ] LoginFormコンポーネント作成
  - ファイル: `frontend/src/components/auth/LoginForm.jsx`
  - メールアドレス入力フィールド
  - パスワード入力フィールド
  - ログインボタン

- [ ] バリデーション実装
  - メールアドレス形式チェック
  - パスワード（6文字以上）

- [ ] エラーメッセージ表示
  - API呼び出しエラー時の表示
  - バリデーションエラー表示

- [ ] 新規登録へのリンク
  - 「アカウントをお持ちでない方はこちら」

#### 完了条件
- ログイン画面が表示される
- ログインが正常に動作する
- バリデーションが機能する
- エラーメッセージが適切に表示される

#### 使用する既存コンポーネント/サービス
- `useAuth` フック（from `hooks/useAuth.js`）
- `authService` (from `services/authService.js`)
- `ErrorMessage` コンポーネント (from `components/common/ErrorMessage.jsx`)
- Ant Design: Form, Input, Button, Card

---

### T-702: 新規登録画面の実装（見積: 1.5日）

#### タスク内容
- [ ] RegisterPageコンポーネント作成
  - ファイル: `frontend/src/pages/RegisterPage.jsx`

- [ ] RegisterFormコンポーネント作成
  - ファイル: `frontend/src/components/auth/RegisterForm.jsx`
  - ユーザー名入力フィールド
  - メールアドレス入力フィールド
  - パスワード入力フィールド
  - パスワード確認フィールド
  - 性別選択（ラジオボタン）
  - 生年月日選択（DatePicker）
  - 登録ボタン

- [ ] バリデーション実装
  - 全項目必須チェック
  - メールアドレス形式チェック
  - パスワード一致チェック
  - パスワード強度チェック（6文字以上）

- [ ] エラーメッセージ表示
  - API呼び出しエラー時の表示
  - バリデーションエラー表示

- [ ] ログインへのリンク
  - 「既にアカウントをお持ちの方はこちら」

#### 完了条件
- 新規登録画面が表示される
- アカウント登録が正常に動作する
- バリデーションが機能する
- 登録後、自動的にログインしてダッシュボードへ遷移する

#### 使用する既存コンポーネント/サービス
- `useAuth` フック
- `authService`
- `ErrorMessage` コンポーネント
- `DatePicker` コンポーネント (from `components/common/DatePicker.jsx`)
- Ant Design: Form, Input, Button, Card, Radio, DatePicker

---

## 🎨 デザイン指針

### レイアウト
- 中央寄せのカードレイアウト
- 背景: グラデーション or 単色（#f0f2f5）
- カード幅: 最大400px
- パディング: 24px

### カラースキーム
- プライマリカラー: #1890ff（Ant Designデフォルト）
- 成功: #52c41a
- エラー: #ff4d4f
- テキスト: rgba(0, 0, 0, 0.85)

### レスポンシブ対応
- PC: カード幅400px
- タブレット: カード幅90%
- スマホ: カード幅95%

---

## 📝 実装例（参考）

### LoginPage構造
```jsx
<div className="login-page">
  <Card className="login-card">
    <Title>LifeNavi</Title>
    <Text>ログイン</Text>
    <LoginForm />
    <Link to="/register">アカウント登録</Link>
  </Card>
</div>
```

### フォーム送信フロー
1. ユーザーがフォーム入力
2. バリデーション実行
3. `useAuth`の`login`メソッド呼び出し
4. 成功時: ダッシュボード（/）へリダイレクト
5. 失敗時: エラーメッセージ表示

---

## 🔗 関連ファイル

### 既に作成済み
- `frontend/src/contexts/AuthContext.jsx` - 認証コンテキスト
- `frontend/src/hooks/useAuth.js` - 認証カスタムフック
- `frontend/src/services/authService.js` - 認証API通信
- `frontend/src/components/common/ErrorMessage.jsx` - エラー表示
- `frontend/src/components/common/DatePicker.jsx` - 日付選択

### これから作成
- `frontend/src/pages/LoginPage.jsx`
- `frontend/src/pages/RegisterPage.jsx`
- `frontend/src/components/auth/LoginForm.jsx`
- `frontend/src/components/auth/RegisterForm.jsx`
- `frontend/src/pages/LoginPage.css`（オプション）
- `frontend/src/pages/RegisterPage.css`（オプション）

---

## ✅ 作業開始前のチェックリスト

1. [ ] フロントエンド開発サーバーが起動している（http://localhost:3000）
2. [ ] バックエンド開発サーバーが起動している（http://localhost:8080）
3. [ ] Phase 6のコードが正常に動作している
4. [ ] ブラウザでhttp://localhost:3000にアクセスして画面確認
5. [ ] `/login`にアクセスして仮のログイン画面が表示されることを確認

---

**作業開始時刻予定**: 15:00
**推定完了時刻**: T-701のみで16:30、T-702含めて18:00頃
