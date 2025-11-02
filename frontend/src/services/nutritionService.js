import axios from '../utils/axiosConfig';

/**
 * 栄養管理サービス
 */
const nutritionService = {
  // ========== 食品管理 ==========

  /**
   * 食品一覧を取得
   */
  getFoods: async () => {
    const response = await axios.get('/foods');
    return response.data;
  },

  /**
   * 全食品を取得（エイリアス）
   */
  getAllFoods: async () => {
    const response = await axios.get('/foods');
    return response.data;
  },

  /**
   * 食品を作成
   */
  createFood: async (foodData) => {
    const response = await axios.post('/foods', foodData);
    return response.data;
  },

  /**
   * 食品を更新
   */
  updateFood: async (id, foodData) => {
    const response = await axios.put(`/foods/${id}`, foodData);
    return response.data;
  },

  /**
   * 食品を削除
   */
  deleteFood: async (id) => {
    const response = await axios.delete(`/foods/${id}`);
    return response.data;
  },

  /**
   * 食品を検索
   */
  searchFoods: async (keyword) => {
    const response = await axios.get('/foods/search', { params: { keyword } });
    return response.data;
  },

  // ========== 食事記録管理 ==========

  /**
   * 食事記録一覧を取得（日付指定）
   */
  getMealsByDate: async (date) => {
    const response = await axios.get(`/meals/date/${date}`);
    return response.data;
  },

  /**
   * 食事記録を作成
   */
  createMeal: async (mealData) => {
    const response = await axios.post('/meals', mealData);
    return response.data;
  },

  /**
   * 食事記録を更新
   */
  updateMeal: async (id, mealData) => {
    const response = await axios.put(`/meals/${id}`, mealData);
    return response.data;
  },

  /**
   * 食事記録を削除
   */
  deleteMeal: async (id) => {
    const response = await axios.delete(`/meals/${id}`);
    return response.data;
  },

  /**
   * 栄養サマリーを取得（日別）
   */
  getNutritionSummary: async (date) => {
    const response = await axios.get(`/meals/summary/${date}`);
    return response.data;
  }
};

export default nutritionService;
