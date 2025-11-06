import axios from '../utils/axiosConfig';

/**
 * フィットネス目標サービス
 */
const fitnessGoalService = {
  /**
   * 目標を設定
   */
  setGoal: async (goalData) => {
    const response = await axios.post('/body-data/goals', goalData);
    return response.data;
  },

  /**
   * 現在のアクティブな目標を取得
   */
  getCurrentGoal: async () => {
    const response = await axios.get('/body-data/goals/current');
    return response.data;
  },

  /**
   * 目標履歴を取得
   */
  getGoalHistory: async () => {
    const response = await axios.get('/body-data/goals/history');
    return response.data;
  },

  /**
   * 目標を更新
   */
  updateGoal: async (goalId, goalData) => {
    const response = await axios.put(`/body-data/goals/${goalId}`, goalData);
    return response.data;
  },

  /**
   * 目標を非アクティブ化
   */
  deactivateGoal: async (goalId) => {
    await axios.delete(`/body-data/goals/${goalId}/deactivate`);
  }
};

export default fitnessGoalService;
