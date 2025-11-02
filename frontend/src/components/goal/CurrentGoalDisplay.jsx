import React from 'react';
import { Card, Descriptions, Tag, Progress, Button, Empty, Spin } from 'antd';
import { EditOutlined, StopOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import './CurrentGoalDisplay.css';

/**
 * 現在の目標表示コンポーネント
 */
const CurrentGoalDisplay = ({ goal, currentWeight, currentBodyFat, loading, onEdit, onDeactivate }) => {
  if (loading) {
    return (
      <Card title="現在の目標" className="current-goal-card">
        <div className="goal-loading">
          <Spin />
        </div>
      </Card>
    );
  }

  if (!goal) {
    return (
      <Card title="現在の目標" className="current-goal-card">
        <Empty description="設定された目標がありません" />
      </Card>
    );
  }

  // 目標タイプの表示名とカラー
  const getGoalTypeDisplay = (type) => {
    switch (type) {
      case 'WEIGHT_LOSS':
        return { text: '減量', color: 'blue' };
      case 'MUSCLE_GAIN':
        return { text: '筋肉増量', color: 'green' };
      case 'MAINTENANCE':
        return { text: '体重維持', color: 'orange' };
      default:
        return { text: type, color: 'default' };
    }
  };

  // 進捗率を計算（体重ベース）
  const calculateProgress = () => {
    if (!goal.targetWeight || !currentWeight) return 0;

    const startWeight = currentWeight; // 理想的には開始時の体重を保存しておくべき
    const targetWeight = goal.targetWeight;
    const currentDiff = Math.abs(startWeight - currentWeight);
    const totalDiff = Math.abs(startWeight - targetWeight);

    if (totalDiff === 0) return 100;
    return Math.min(Math.round((currentDiff / totalDiff) * 100), 100);
  };

  // 残り日数を計算
  const getDaysRemaining = () => {
    const today = dayjs();
    const target = dayjs(goal.targetDate);
    return target.diff(today, 'day');
  };

  const goalTypeDisplay = getGoalTypeDisplay(goal.goalType);
  const progress = calculateProgress();
  const daysRemaining = getDaysRemaining();

  return (
    <Card
      title="現在の目標"
      className="current-goal-card"
      extra={
        <div className="goal-actions">
          <Button
            type="primary"
            icon={<EditOutlined />}
            onClick={onEdit}
            style={{ marginRight: 8 }}
          >
            編集
          </Button>
          <Button
            danger
            icon={<StopOutlined />}
            onClick={onDeactivate}
          >
            終了
          </Button>
        </div>
      }
    >
      <Descriptions column={2} bordered>
        <Descriptions.Item label="目標タイプ" span={2}>
          <Tag color={goalTypeDisplay.color}>{goalTypeDisplay.text}</Tag>
        </Descriptions.Item>

        {goal.targetWeight && (
          <Descriptions.Item label="目標体重">
            {goal.targetWeight} kg
          </Descriptions.Item>
        )}

        {currentWeight && (
          <Descriptions.Item label="現在の体重">
            {currentWeight} kg
          </Descriptions.Item>
        )}

        {goal.targetBodyFatPercentage && (
          <Descriptions.Item label="目標体脂肪率">
            {goal.targetBodyFatPercentage} %
          </Descriptions.Item>
        )}

        {currentBodyFat && (
          <Descriptions.Item label="現在の体脂肪率">
            {currentBodyFat} %
          </Descriptions.Item>
        )}

        <Descriptions.Item label="開始日">
          {dayjs(goal.startDate).format('YYYY年MM月DD日')}
        </Descriptions.Item>

        <Descriptions.Item label="目標達成日">
          {dayjs(goal.targetDate).format('YYYY年MM月DD日')}
        </Descriptions.Item>

        <Descriptions.Item label="残り日数" span={2}>
          <Tag color={daysRemaining > 0 ? 'blue' : 'red'}>
            {daysRemaining > 0 ? `あと ${daysRemaining} 日` : '期限切れ'}
          </Tag>
        </Descriptions.Item>

        {goal.dailyCalorieTarget && (
          <Descriptions.Item label="1日の目標カロリー" span={2}>
            {goal.dailyCalorieTarget} kcal
          </Descriptions.Item>
        )}

        {goal.targetWeight && currentWeight && (
          <Descriptions.Item label="達成度" span={2}>
            <Progress
              percent={progress}
              status={progress >= 100 ? 'success' : 'active'}
            />
          </Descriptions.Item>
        )}

        {goal.notes && (
          <Descriptions.Item label="メモ" span={2}>
            {goal.notes}
          </Descriptions.Item>
        )}
      </Descriptions>
    </Card>
  );
};

export default CurrentGoalDisplay;
