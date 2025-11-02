import React, { useState, useEffect, useCallback } from 'react';
import { Input, Button, List, InputNumber, Space, Empty, Spin } from 'antd';
import { SearchOutlined, PlusOutlined } from '@ant-design/icons';
import nutritionService from '../../services/nutritionService';
import './FoodSelector.css';

/**
 * 食品選択コンポーネント
 */
const FoodSelector = ({ onFoodSelected }) => {
  const [searchText, setSearchText] = useState('');
  const [foods, setFoods] = useState([]);
  const [loading, setLoading] = useState(false);
  const [quantities, setQuantities] = useState({});

  const searchFoods = useCallback(async () => {
    setLoading(true);
    try {
      const data = await nutritionService.searchFoods(searchText);
      setFoods(data);

      // デフォルト数量を100gに設定
      const defaultQuantities = {};
      data.forEach(food => {
        defaultQuantities[food.id] = 100;
      });
      setQuantities(defaultQuantities);
    } catch (error) {
      console.error('食品検索エラー:', error);
    } finally {
      setLoading(false);
    }
  }, [searchText]);

  useEffect(() => {
    if (searchText.trim()) {
      searchFoods();
    } else {
      setFoods([]);
    }
  }, [searchText, searchFoods]);

  const handleQuantityChange = (foodId, value) => {
    setQuantities({
      ...quantities,
      [foodId]: value
    });
  };

  const handleAddFood = (food) => {
    const quantity = quantities[food.id] || 100;
    if (onFoodSelected) {
      onFoodSelected(food, quantity);
    }
    // 追加後は検索をクリア
    setSearchText('');
    setFoods([]);
  };

  return (
    <div className="food-selector">
      <Input
        placeholder="食品名で検索..."
        prefix={<SearchOutlined />}
        value={searchText}
        onChange={(e) => setSearchText(e.target.value)}
        allowClear
      />

      {loading && (
        <div className="food-selector-loading">
          <Spin />
        </div>
      )}

      {!loading && foods.length > 0 && (
        <List
          className="food-list"
          dataSource={foods}
          renderItem={(food) => (
            <List.Item
              actions={[
                <Space key="actions">
                  <InputNumber
                    min={1}
                    value={quantities[food.id]}
                    onChange={(value) => handleQuantityChange(food.id, value)}
                    addonAfter="g"
                    style={{ width: '120px' }}
                  />
                  <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={() => handleAddFood(food)}
                  >
                    追加
                  </Button>
                </Space>
              ]}
            >
              <List.Item.Meta
                title={food.name}
                description={
                  <span className="food-nutrition-info">
                    100gあたり: {food.caloriesPer100g}kcal |
                    P: {food.proteinPer100g}g |
                    F: {food.fatPer100g}g |
                    C: {food.carbohydratesPer100g}g
                  </span>
                }
              />
            </List.Item>
          )}
        />
      )}

      {!loading && searchText && foods.length === 0 && (
        <Empty
          description="食品が見つかりませんでした"
          style={{ marginTop: '20px' }}
        />
      )}
    </div>
  );
};

export default FoodSelector;
