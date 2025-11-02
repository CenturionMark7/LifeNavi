import axios from '../utils/axiosConfig';

/**
 * 家計簿サービス
 */
const expenseService = {
  // ========== 支出管理 ==========

  /**
   * 支出一覧を取得
   */
  getExpenses: async () => {
    const response = await axios.get('/expenses');
    return response.data;
  },

  /**
   * 支出を作成
   */
  createExpense: async (expenseData) => {
    const response = await axios.post('/expenses', expenseData);
    return response.data;
  },

  /**
   * 支出を更新
   */
  updateExpense: async (id, expenseData) => {
    const response = await axios.put(`/expenses/${id}`, expenseData);
    return response.data;
  },

  /**
   * 支出を削除
   */
  deleteExpense: async (id) => {
    const response = await axios.delete(`/expenses/${id}`);
    return response.data;
  },

  /**
   * 期間指定で支出を取得
   */
  getExpensesByDateRange: async (startDate, endDate) => {
    const response = await axios.get('/expenses/date-range', {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * 年月指定で支出を取得
   */
  getExpensesByYearMonth: async (year, month) => {
    const response = await axios.get(`/expenses/year/${year}/month/${month}`);
    return response.data;
  },

  /**
   * 月次サマリーを取得
   */
  getMonthlySummary: async (year, month) => {
    const response = await axios.get(`/expenses/summary/year/${year}/month/${month}`);
    return response.data;
  },

  // ========== カテゴリ管理 ==========

  /**
   * カテゴリ一覧を取得
   */
  getCategories: async () => {
    const response = await axios.get('/expenses/categories');
    return response.data;
  },

  /**
   * カテゴリを作成
   */
  createCategory: async (categoryData) => {
    const response = await axios.post('/expenses/categories', categoryData);
    return response.data;
  },

  /**
   * カテゴリを更新
   */
  updateCategory: async (id, categoryData) => {
    const response = await axios.put(`/expenses/categories/${id}`, categoryData);
    return response.data;
  },

  /**
   * カテゴリを削除
   */
  deleteCategory: async (id) => {
    const response = await axios.delete(`/expenses/categories/${id}`);
    return response.data;
  },

  // ========== 支出項目管理 ==========

  /**
   * 項目一覧を取得
   */
  getItems: async () => {
    const response = await axios.get('/expenses/items');
    return response.data;
  },

  /**
   * 項目を検索
   */
  searchItems: async (keyword) => {
    const response = await axios.get('/expenses/items/search', {
      params: { keyword }
    });
    return response.data;
  },

  // ========== CSVインポート ==========

  /**
   * CSVをインポート
   */
  importCsv: async (csvContent, defaultCategoryId) => {
    const response = await axios.post('/expenses/import/csv', {
      csvContent,
      defaultCategoryId
    });
    return response.data;
  }
};

export default expenseService;
