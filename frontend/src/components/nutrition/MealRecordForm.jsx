import React, { useState } from 'react';
import { Card, Form, Select, Button, Tabs, InputNumber, Input, message } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import FoodSelector from './FoodSelector';
import nutritionService from '../../services/nutritionService';
import dayjs from 'dayjs';
import './MealRecordForm.css';

const { Option } = Select;

/**
 * 食事記録フォームコンポーネント
 */
const MealRecordForm = ({ selectedDate, onMealAdded }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [mealType, setMealType] = useState('BREAKFAST');
  const [inputMode, setInputMode] = useState('food'); // 'food' or 'custom'
  const [selectedFoods, setSelectedFoods] = useState([]);

  const mealTypeOptions = [
    { value: 'BREAKFAST', label: '朝食' },
    { value: 'LUNCH', label: '昼食' },
    { value: 'DINNER', label: '夕食' },
    { value: 'SNACK', label: '間食' }
  ];

  const handleFoodSelected = (food, quantity) => {
    setSelectedFoods([
      ...selectedFoods,
      {
        foodId: food.id,
        foodName: food.foodName,
        quantity,
        calories: (food.calories * quantity) / 100,
        protein: (food.protein * quantity) / 100,
        fat: (food.fat * quantity) / 100,
        carbohydrate: (food.carbohydrate * quantity) / 100
      }
    ]);
  };

  const handleRemoveFood = (index) => {
    setSelectedFoods(selectedFoods.filter((_, i) => i !== index));
  };

  const onFinish = async (values) => {
    setLoading(true);
    try {
      // 現在の日時を使用（selectedDateの日付 + 現在の時刻）
      const recordedAt = dayjs(selectedDate).set('hour', dayjs().hour()).set('minute', dayjs().minute()).set('second', dayjs().second());

      if (inputMode === 'food') {
        // 食品選択モード
        if (selectedFoods.length === 0) {
          message.warning('食品を選択してください');
          setLoading(false);
          return;
        }

        // 1. 食事記録を作成
        const mealRecordData = {
          mealType,
          recordedAt: recordedAt.format('YYYY-MM-DDTHH:mm:ss'),
          notes: values.notes || null
        };
        const mealRecord = await nutritionService.createMeal(mealRecordData);

        // 2. 各食品を食事項目として追加
        for (const food of selectedFoods) {
          const itemData = {
            foodId: food.foodId,
            itemName: food.foodName,
            quantity: food.quantity,
            calories: food.calories,
            protein: food.protein,
            fat: food.fat,
            carbohydrate: food.carbohydrate,
            dietaryFiber: 0,
            salt: 0
          };
          await nutritionService.addMealItem(mealRecord.id, itemData);
        }
      } else {
        // カスタム入力モード
        // 1. 食事記録を作成
        const mealRecordData = {
          mealType,
          recordedAt: recordedAt.format('YYYY-MM-DDTHH:mm:ss'),
          notes: values.notes || null
        };
        const mealRecord = await nutritionService.createMeal(mealRecordData);

        // 2. カスタム項目を追加
        const itemData = {
          foodId: null,
          itemName: 'カスタム入力',
          quantity: 100, // ダミー値
          calories: values.totalCalories,
          protein: values.totalProtein,
          fat: values.totalFat,
          carbohydrate: values.totalCarbohydrates,
          dietaryFiber: 0,
          salt: 0
        };
        await nutritionService.addMealItem(mealRecord.id, itemData);
      }

      message.success('食事を記録しました');
      form.resetFields();
      setSelectedFoods([]);
      if (onMealAdded) onMealAdded();
    } catch (error) {
      console.error('食事記録エラー:', error);
      message.error('食事の記録に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  const tabItems = [
    {
      key: 'food',
      label: '食品から選択',
      children: (
        <div className="food-selector-container">
          <Form.Item
            label="メモ"
            name="notes"
          >
            <Input.TextArea rows={2} placeholder="食事の内容など" />
          </Form.Item>

          <FoodSelector onFoodSelected={handleFoodSelected} />

          {selectedFoods.length > 0 && (
            <div className="selected-foods">
              <h4>選択した食品:</h4>
              {selectedFoods.map((food, index) => (
                <div key={index} className="selected-food-item">
                  <span>
                    {food.foodName} ({food.quantity}g) - {Math.round(food.calories)}kcal
                  </span>
                  <Button
                    type="link"
                    danger
                    size="small"
                    onClick={() => handleRemoveFood(index)}
                  >
                    削除
                  </Button>
                </div>
              ))}
              <div className="total-nutrition">
                <strong>合計:</strong> {Math.round(selectedFoods.reduce((sum, f) => sum + f.calories, 0))}kcal
              </div>
            </div>
          )}
        </div>
      )
    },
    {
      key: 'custom',
      label: '栄養素を直接入力',
      children: (
        <div className="custom-input-container">
          <Form.Item
            label="メモ"
            name="notes"
          >
            <Input.TextArea rows={2} placeholder="食事の内容など" />
          </Form.Item>

          <Form.Item
            label="カロリー (kcal)"
            name="totalCalories"
            rules={[{ required: true, message: 'カロリーを入力してください' }]}
          >
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            label="タンパク質 (g)"
            name="totalProtein"
            rules={[{ required: true, message: 'タンパク質を入力してください' }]}
          >
            <InputNumber min={0} step={0.1} style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            label="脂質 (g)"
            name="totalFat"
            rules={[{ required: true, message: '脂質を入力してください' }]}
          >
            <InputNumber min={0} step={0.1} style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            label="炭水化物 (g)"
            name="totalCarbohydrates"
            rules={[{ required: true, message: '炭水化物を入力してください' }]}
          >
            <InputNumber min={0} step={0.1} style={{ width: '100%' }} />
          </Form.Item>
        </div>
      )
    }
  ];

  return (
    <Card title="食事を記録" className="meal-record-form-card">
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
      >
        <Form.Item label="食事タイプ">
          <Select
            value={mealType}
            onChange={setMealType}
          >
            {mealTypeOptions.map(option => (
              <Option key={option.value} value={option.value}>
                {option.label}
              </Option>
            ))}
          </Select>
        </Form.Item>

        <Tabs
          items={tabItems}
          onChange={setInputMode}
          activeKey={inputMode}
        />

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            icon={<PlusOutlined />}
            loading={loading}
            block
          >
            記録する
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
};

export default MealRecordForm;
