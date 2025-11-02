import React, { useState, useEffect } from 'react';
import { Card, Statistic, Progress, Row, Col, Spin } from 'antd';
import { FireOutlined } from '@ant-design/icons';
import nutritionService from '../../services/nutritionService';
import dayjs from 'dayjs';

/**
 * 栄養サマリーウィジェット
 */
const NutritionSummaryWidget = () => {
  const [loading, setLoading] = useState(true);
  const [summary, setSummary] = useState(null);

  useEffect(() => {
    fetchNutritionSummary();
  }, []);

  const fetchNutritionSummary = async () => {
    try {
      const today = dayjs().format('YYYY-MM-DD');
      const data = await nutritionService.getNutritionSummary(today);
      setSummary(data);
    } catch (error) {
      console.error('栄養サマリー取得エラー:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Card title="今日の栄養" className="dashboard-widget">
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <Spin />
        </div>
      </Card>
    );
  }

  const calories = summary?.totalCalories || 0;
  const protein = summary?.totalProtein || 0;
  const fat = summary?.totalFat || 0;
  const carbs = summary?.totalCarbohydrates || 0;

  // 目標カロリー（仮）
  const targetCalories = 2000;
  const caloriesPercent = Math.min((calories / targetCalories) * 100, 100);

  return (
    <Card
      title="今日の栄養"
      className="dashboard-widget"
      extra={<FireOutlined style={{ fontSize: '20px', color: '#ff4d4f' }} />}
    >
      <Statistic
        title="摂取カロリー"
        value={calories}
        suffix={`/ ${targetCalories} kcal`}
        valueStyle={{ color: calories > targetCalories ? '#ff4d4f' : '#3f8600' }}
      />
      <Progress
        percent={caloriesPercent}
        strokeColor={{
          '0%': '#108ee9',
          '100%': '#87d068',
        }}
        style={{ marginTop: '16px', marginBottom: '16px' }}
      />

      <Row gutter={8}>
        <Col span={8}>
          <Statistic
            title="タンパク質"
            value={protein}
            suffix="g"
            valueStyle={{ fontSize: '16px' }}
          />
        </Col>
        <Col span={8}>
          <Statistic
            title="脂質"
            value={fat}
            suffix="g"
            valueStyle={{ fontSize: '16px' }}
          />
        </Col>
        <Col span={8}>
          <Statistic
            title="炭水化物"
            value={carbs}
            suffix="g"
            valueStyle={{ fontSize: '16px' }}
          />
        </Col>
      </Row>
    </Card>
  );
};

export default NutritionSummaryWidget;
