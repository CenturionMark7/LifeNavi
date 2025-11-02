import axios from '../utils/axiosConfig';

/**
 * ユーザーサービス
 */
const userService = {
  /**
   * ユーザー情報を取得
   */
  getProfile: async () => {
    const response = await axios.get('/users/profile');
    return response.data;
  },

  /**
   * ユーザー情報を更新
   */
  updateProfile: async (userData) => {
    const response = await axios.put('/users/profile', userData);
    return response.data;
  },

  /**
   * パスワードを変更
   */
  changePassword: async (oldPassword, newPassword) => {
    const response = await axios.put('/users/password', {
      oldPassword,
      newPassword
    });
    return response.data;
  },

  /**
   * アカウントを削除
   */
  deleteAccount: async () => {
    const response = await axios.delete('/users/profile');
    return response.data;
  }
};

export default userService;
