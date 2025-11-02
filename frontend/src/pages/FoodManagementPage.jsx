import React, { useState, useEffect, useCallback } from 'react';
import { Typography, Button, message } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import MainLayout from '../components/layout/MainLayout';
import useAuth from '../hooks/useAuth';
import FoodTable from '../components/nutrition/FoodTable';
import FoodFormModal from '../components/nutrition/FoodFormModal';
import nutritionService from '../services/nutritionService';
import './FoodManagementPage.css';

const { Title } = Typography;

/**
 * 食品管理ページ
 */
const FoodManagementPage = () => {
  const { user } = useAuth();
  const [foods, setFoods] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingFood, setEditingFood] = useState(null);

  const fetchFoods = useCallback(async () => {
    setLoading(true);
    try {
      const data = await nutritionService.getAllFoods();
      setFoods(data);
    } catch (error) {
      console.error('食品一覧取得エラー:', error);
      message.error('食品一覧の取得に失敗しました');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchFoods();
  }, [fetchFoods]);

  const handleAdd = () => {
    setEditingFood(null);
    setModalVisible(true);
  };

  const handleEdit = (food) => {
    setEditingFood(food);
    setModalVisible(true);
  };

  const handleDelete = async (foodId) => {
    try {
      await nutritionService.deleteFood(foodId);
      message.success('食品を削除しました');
      fetchFoods();
    } catch (error) {
      console.error('食品削除エラー:', error);
      message.error('食品の削除に失敗しました');
    }
  };

  const handleModalClose = () => {
    setModalVisible(false);
    setEditingFood(null);
  };

  const handleSaveSuccess = () => {
    setModalVisible(false);
    setEditingFood(null);
    fetchFoods();
  };

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="food-management-page">
        <div className="page-header">
          <Title level={2}>食品管理</Title>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={handleAdd}
          >
            新しい食品を登録
          </Button>
        </div>

        <FoodTable
          foods={foods}
          loading={loading}
          onEdit={handleEdit}
          onDelete={handleDelete}
        />

        <FoodFormModal
          visible={modalVisible}
          food={editingFood}
          onClose={handleModalClose}
          onSuccess={handleSaveSuccess}
        />
      </div>
    </MainLayout>
  );
};

export default FoodManagementPage;
