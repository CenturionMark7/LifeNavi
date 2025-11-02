import React from 'react';
import { Card, Empty, Spin } from 'antd';
import MealItem from './MealItem';
import './MealList.css';

/**
 * 食事リストコンポーネント
 */
const MealList = ({ meals, loading, onDelete }) => {
  const mealTypeOrder = {
    BREAKFAST: 1,
    LUNCH: 2,
    DINNER: 3,
    SNACK: 4
  };

  // 食事タイプ順にソート
  const sortedMeals = [...meals].sort((a, b) => {
    return (mealTypeOrder[a.mealType] || 99) - (mealTypeOrder[b.mealType] || 99);
  });

  // 合計栄養素を計算
  const totalNutrition = meals.reduce(
    (acc, meal) => ({
      calories: acc.calories + (meal.totalCalories || 0),
      protein: acc.protein + (meal.totalProtein || 0),
      fat: acc.fat + (meal.totalFat || 0),
      carbohydrates: acc.carbohydrates + (meal.totalCarbohydrates || 0)
    }),
    { calories: 0, protein: 0, fat: 0, carbohydrates: 0 }
  );

  return (
    <Card
      title="記録された食事"
      className="meal-list-card"
      extra={
        meals.length > 0 && (
          <span className="total-calories">
            合計: {Math.round(totalNutrition.calories)}kcal
          </span>
        )
      }
    >
      {loading ? (
        <div className="meal-list-loading">
          <Spin />
        </div>
      ) : meals.length === 0 ? (
        <Empty description="食事記録がありません" />
      ) : (
        <div className="meal-list">
          {sortedMeals.map((meal) => (
            <MealItem
              key={meal.id}
              meal={meal}
              onDelete={onDelete}
            />
          ))}

          {meals.length > 0 && (
            <div className="nutrition-summary">
              <h4>本日の栄養素合計</h4>
              <div className="nutrition-details">
                <div className="nutrition-item">
                  <span className="label">カロリー:</span>
                  <span className="value">{Math.round(totalNutrition.calories)} kcal</span>
                </div>
                <div className="nutrition-item">
                  <span className="label">タンパク質:</span>
                  <span className="value">{Math.round(totalNutrition.protein * 10) / 10} g</span>
                </div>
                <div className="nutrition-item">
                  <span className="label">脂質:</span>
                  <span className="value">{Math.round(totalNutrition.fat * 10) / 10} g</span>
                </div>
                <div className="nutrition-item">
                  <span className="label">炭水化物:</span>
                  <span className="value">{Math.round(totalNutrition.carbohydrates * 10) / 10} g</span>
                </div>
              </div>
            </div>
          )}
        </div>
      )}
    </Card>
  );
};

export default MealList;
