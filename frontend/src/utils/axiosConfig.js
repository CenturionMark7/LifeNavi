import axios from 'axios';

/**
 * Axiosインスタンスの作成
 */
const axiosInstance = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

/**
 * リクエストインターセプター
 * JWTトークンを自動付与
 */
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * レスポンスインターセプター
 * エラーハンドリング
 */
axiosInstance.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response) {
      // サーバーからエラーレスポンスが返ってきた場合
      const { status, data } = error.response;

      if (status === 401) {
        // 認証エラー - ログイン画面へリダイレクト
        localStorage.removeItem('token');
        window.location.href = '/login';
      } else if (status === 403) {
        // 権限エラー
        console.error('アクセスが拒否されました');
      } else if (status === 404) {
        // Not Found
        console.error('リソースが見つかりません');
      } else if (status >= 500) {
        // サーバーエラー
        console.error('サーバーエラーが発生しました');
      }

      // エラーメッセージを統一フォーマットで返す
      return Promise.reject({
        status,
        message: data.message || 'エラーが発生しました',
        errors: data.errors || []
      });
    } else if (error.request) {
      // リクエストは送信されたがレスポンスが返ってこない
      return Promise.reject({
        message: 'サーバーに接続できません'
      });
    } else {
      // リクエスト設定時にエラーが発生
      return Promise.reject({
        message: error.message || 'エラーが発生しました'
      });
    }
  }
);

export default axiosInstance;
