import React from 'react';
import { Card, Button, Tag, Popconfirm, Space } from 'antd';
import { DeleteOutlined, ClockCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import './MealItem.css';

/**
 * 食事アイテムコンポーネント
 */
const MealItem = ({ meal, onDelete }) => {
  const mealTypeLabels = {
    BREAKFAST: { label: '朝食', color: 'orange' },
    LUNCH: { label: '昼食', color: 'green' },
    DINNER: { label: '夕食', color: 'blue' },
    SNACK: { label: '間食', color: 'purple' }
  };

  const mealTypeInfo = mealTypeLabels[meal.mealType] || { label: meal.mealType, color: 'default' };
  const recordedTime = meal.createdAt ? dayjs(meal.createdAt).format('HH:mm') : '';

  const handleDelete = () => {
    if (onDelete) {
      onDelete(meal.id);
    }
  };

  return (
    <Card className="meal-item-card" size="small">
      <div className="meal-item-header">
        <Space>
          <Tag color={mealTypeInfo.color}>{mealTypeInfo.label}</Tag>
          {recordedTime && (
            <span className="recorded-time">
              <ClockCircleOutlined /> {recordedTime}
            </span>
          )}
        </Space>

        <Popconfirm
          title="この食事記録を削除しますか?"
          onConfirm={handleDelete}
          okText="削除"
          cancelText="キャンセル"
          okButtonProps={{ danger: true }}
        >
          <Button
            type="text"
            danger
            icon={<DeleteOutlined />}
            size="small"
          />
        </Popconfirm>
      </div>

      <div className="meal-item-nutrition">
        <div className="nutrition-main">
          <span className="calories-badge">{meal.totalCalories || 0} kcal</span>
        </div>

        <div className="nutrition-macros">
          <div className="macro-item">
            <span className="macro-label">P</span>
            <span className="macro-value">{Math.round((meal.totalProtein || 0) * 10) / 10}g</span>
          </div>
          <div className="macro-item">
            <span className="macro-label">F</span>
            <span className="macro-value">{Math.round((meal.totalFat || 0) * 10) / 10}g</span>
          </div>
          <div className="macro-item">
            <span className="macro-label">C</span>
            <span className="macro-value">{Math.round((meal.totalCarbohydrates || 0) * 10) / 10}g</span>
          </div>
        </div>
      </div>

      {meal.foods && meal.foods.length > 0 && (
        <div className="meal-item-foods">
          <div className="foods-label">含まれる食品:</div>
          {meal.foods.map((food, index) => (
            <div key={index} className="food-detail">
              • {food.foodName || food.name} ({food.quantity}g)
            </div>
          ))}
        </div>
      )}

      {meal.notes && (
        <div className="meal-item-notes">
          <div className="notes-label">メモ:</div>
          <div className="notes-content">{meal.notes}</div>
        </div>
      )}
    </Card>
  );
};

export default MealItem;
