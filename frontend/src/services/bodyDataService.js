import axios from '../utils/axiosConfig';

/**
 * 身体データ・目標管理サービス
 */
const bodyDataService = {
  // ========== 身体測定データ ==========

  /**
   * 測定データを記録
   */
  recordMeasurement: async (measurementData) => {
    const response = await axios.post('/body-data/measurements', measurementData);
    return response.data;
  },

  /**
   * 測定データを作成（recordMeasurementのエイリアス）
   */
  createMeasurement: async (measurementData) => {
    const response = await axios.post('/body-data/measurements', measurementData);
    return response.data;
  },

  /**
   * 最新の測定データを取得
   */
  getLatestMeasurement: async () => {
    const response = await axios.get('/body-data/measurements/latest');
    return response.data;
  },

  /**
   * 測定データ履歴を取得
   */
  getMeasurementHistory: async (startDate, endDate) => {
    const response = await axios.get('/body-data/measurements/history', {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * 測定データを取得（getMeasurementHistoryのエイリアス）
   */
  getMeasurements: async (startDate, endDate) => {
    const response = await axios.get('/body-data/measurements/history', {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * 測定データを更新
   */
  updateMeasurement: async (id, measurementData) => {
    const response = await axios.put(`/body-data/measurements/${id}`, measurementData);
    return response.data;
  },

  /**
   * 測定データを削除
   */
  deleteMeasurement: async (id) => {
    const response = await axios.delete(`/body-data/measurements/${id}`);
    return response.data;
  },

  // ========== フィットネス目標 ==========

  /**
   * 目標を設定
   */
  setGoal: async (goalData) => {
    const response = await axios.post('/body-data/goals', goalData);
    return response.data;
  },

  /**
   * 現在の目標を取得
   */
  getCurrentGoal: async () => {
    const response = await axios.get('/body-data/goals/current');
    return response.data;
  },

  /**
   * 目標を更新
   */
  updateGoal: async (id, goalData) => {
    const response = await axios.put(`/body-data/goals/${id}`, goalData);
    return response.data;
  },

  /**
   * 目標を削除
   */
  deleteGoal: async (id) => {
    const response = await axios.delete(`/body-data/goals/${id}`);
    return response.data;
  }
};

export default bodyDataService;
