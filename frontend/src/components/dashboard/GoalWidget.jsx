import React, { useState, useEffect } from 'react';
import { Card, Statistic, Progress, Spin, Tag } from 'antd';
import { TrophyOutlined } from '@ant-design/icons';
import bodyDataService from '../../services/bodyDataService';
import dayjs from 'dayjs';

/**
 * 目標ウィジェット
 */
const GoalWidget = () => {
  const [loading, setLoading] = useState(true);
  const [goal, setGoal] = useState(null);
  const [currentWeight, setCurrentWeight] = useState(null);

  useEffect(() => {
    fetchGoalData();
  }, []);

  const fetchGoalData = async () => {
    try {
      const [goalData, measurementData] = await Promise.all([
        bodyDataService.getCurrentGoal(),
        bodyDataService.getLatestMeasurement()
      ]);
      setGoal(goalData);
      setCurrentWeight(measurementData?.weight);
    } catch (error) {
      console.error('目標データ取得エラー:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Card title="現在の目標" className="dashboard-widget">
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <Spin />
        </div>
      </Card>
    );
  }

  if (!goal) {
    return (
      <Card
        title="現在の目標"
        className="dashboard-widget"
        extra={<TrophyOutlined style={{ fontSize: '20px', color: '#faad14' }} />}
      >
        <div style={{ textAlign: 'center', padding: '20px', color: '#999' }}>
          目標が設定されていません
        </div>
      </Card>
    );
  }

  const goalTypeLabels = {
    WEIGHT_LOSS: '減量',
    WEIGHT_GAIN: '増量',
    MUSCLE_GAIN: '筋肉増量',
    MAINTENANCE: '維持'
  };

  const targetWeight = goal.targetWeight || 0;
  const targetDate = goal.targetDate ? dayjs(goal.targetDate) : null;
  const daysRemaining = targetDate ? targetDate.diff(dayjs(), 'day') : 0;

  // 進捗率を計算（体重ベース）
  let progress = 0;
  if (currentWeight && targetWeight) {
    const initialWeight = goal.initialWeight || currentWeight;
    const totalChange = Math.abs(targetWeight - initialWeight);
    const currentChange = Math.abs(currentWeight - initialWeight);
    progress = totalChange > 0 ? Math.min((currentChange / totalChange) * 100, 100) : 0;
  }

  return (
    <Card
      title="現在の目標"
      className="dashboard-widget"
      extra={<TrophyOutlined style={{ fontSize: '20px', color: '#faad14' }} />}
    >
      <div style={{ marginBottom: '16px' }}>
        <Tag color="blue">{goalTypeLabels[goal.goalType] || goal.goalType}</Tag>
      </div>

      <Statistic
        title="目標体重"
        value={targetWeight}
        suffix="kg"
        precision={1}
      />

      {currentWeight && (
        <div style={{ marginTop: '16px' }}>
          <Statistic
            title="現在の体重"
            value={currentWeight}
            suffix="kg"
            precision={1}
          />
        </div>
      )}

      <Progress
        percent={progress}
        strokeColor={{
          '0%': '#108ee9',
          '100%': '#87d068',
        }}
        style={{ marginTop: '16px' }}
      />

      {daysRemaining > 0 && (
        <div style={{ marginTop: '16px', textAlign: 'center', color: '#666' }}>
          残り {daysRemaining} 日
        </div>
      )}
    </Card>
  );
};

export default GoalWidget;
