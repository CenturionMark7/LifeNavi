import React, { useState, useEffect, useCallback } from 'react';
import { Typography, Row, Col, DatePicker } from 'antd';
import MainLayout from '../components/layout/MainLayout';
import useAuth from '../hooks/useAuth';
import MealRecordForm from '../components/nutrition/MealRecordForm';
import MealList from '../components/nutrition/MealList';
import nutritionService from '../services/nutritionService';
import dayjs from 'dayjs';
import './MealRecordPage.css';

const { Title } = Typography;

/**
 * 食事記録ページ
 */
const MealRecordPage = () => {
  const { user } = useAuth();
  const [selectedDate, setSelectedDate] = useState(dayjs());
  const [meals, setMeals] = useState([]);
  const [loading, setLoading] = useState(false);

  const fetchMeals = useCallback(async () => {
    setLoading(true);
    try {
      const data = await nutritionService.getMealsByDate(
        selectedDate.format('YYYY-MM-DD')
      );
      setMeals(data);
    } catch (error) {
      console.error('食事記録取得エラー:', error);
    } finally {
      setLoading(false);
    }
  }, [selectedDate]);

  useEffect(() => {
    fetchMeals();
  }, [fetchMeals]);

  const handleMealAdded = () => {
    fetchMeals();
  };

  const handleMealDeleted = async (mealId) => {
    try {
      await nutritionService.deleteMeal(mealId);
      fetchMeals();
    } catch (error) {
      console.error('食事削除エラー:', error);
    }
  };

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="meal-record-page">
        <div className="page-header">
          <Title level={2}>食事記録</Title>
          <DatePicker
            value={selectedDate}
            onChange={setSelectedDate}
            format="YYYY年MM月DD日"
            allowClear={false}
          />
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} lg={10}>
            <MealRecordForm
              selectedDate={selectedDate}
              onMealAdded={handleMealAdded}
            />
          </Col>

          <Col xs={24} lg={14}>
            <MealList
              meals={meals}
              loading={loading}
              onDelete={handleMealDeleted}
            />
          </Col>
        </Row>
      </div>
    </MainLayout>
  );
};

export default MealRecordPage;
