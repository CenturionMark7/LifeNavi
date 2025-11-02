import axios from '../utils/axiosConfig';

/**
 * 認証サービス
 */
const authService = {
  /**
   * ログイン
   */
  login: async (email, password) => {
    const response = await axios.post('/auth/login', { email, password });
    const { token, user } = response.data;

    // トークンを保存
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));

    return response.data;
  },

  /**
   * 新規登録
   */
  register: async (userData) => {
    const response = await axios.post('/auth/register', userData);
    const { token, user } = response.data;

    // トークンを保存
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));

    return response.data;
  },

  /**
   * ログアウト
   */
  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login';
  },

  /**
   * 現在のユーザーを取得
   */
  getCurrentUser: () => {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  },

  /**
   * トークンの有効性チェック
   */
  isAuthenticated: () => {
    return !!localStorage.getItem('token');
  }
};

export default authService;
