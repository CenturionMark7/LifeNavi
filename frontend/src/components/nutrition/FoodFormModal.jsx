import React, { useEffect } from 'react';
import { Modal, Form, Input, InputNumber, message } from 'antd';
import nutritionService from '../../services/nutritionService';

/**
 * 食品フォームモーダルコンポーネント
 */
const FoodFormModal = ({ visible, food, onClose, onSuccess }) => {
  const [form] = Form.useForm();

  useEffect(() => {
    if (visible) {
      if (food) {
        // 編集モード - 既存データをフォームに設定
        form.setFieldsValue({
          name: food.name,
          caloriesPer100g: food.caloriesPer100g,
          proteinPer100g: food.proteinPer100g,
          fatPer100g: food.fatPer100g,
          carbohydratesPer100g: food.carbohydratesPer100g
        });
      } else {
        // 新規作成モード - フォームをリセット
        form.resetFields();
      }
    }
  }, [visible, food, form]);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();

      if (food) {
        // 編集
        await nutritionService.updateFood(food.id, values);
        message.success('食品を更新しました');
      } else {
        // 新規作成
        await nutritionService.createFood(values);
        message.success('食品を登録しました');
      }

      if (onSuccess) onSuccess();
    } catch (error) {
      if (error.errorFields) {
        // バリデーションエラー
        return;
      }
      console.error('食品保存エラー:', error);
      message.error(food ? '食品の更新に失敗しました' : '食品の登録に失敗しました');
    }
  };

  return (
    <Modal
      title={food ? '食品を編集' : '新しい食品を登録'}
      open={visible}
      onOk={handleSubmit}
      onCancel={onClose}
      okText={food ? '更新' : '登録'}
      cancelText="キャンセル"
      destroyOnClose
      width={600}
    >
      <Form
        form={form}
        layout="vertical"
        preserve={false}
      >
        <Form.Item
          label="食品名"
          name="name"
          rules={[
            { required: true, message: '食品名を入力してください' },
            { max: 100, message: '食品名は100文字以内で入力してください' }
          ]}
        >
          <Input placeholder="例: 鶏むね肉（皮なし）" />
        </Form.Item>

        <Form.Item
          label="カロリー (kcal/100g)"
          name="caloriesPer100g"
          rules={[
            { required: true, message: 'カロリーを入力してください' },
            { type: 'number', min: 0, message: '0以上の値を入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            step={1}
            style={{ width: '100%' }}
            placeholder="例: 108"
          />
        </Form.Item>

        <Form.Item
          label="タンパク質 (g/100g)"
          name="proteinPer100g"
          rules={[
            { required: true, message: 'タンパク質を入力してください' },
            { type: 'number', min: 0, message: '0以上の値を入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 23.3"
          />
        </Form.Item>

        <Form.Item
          label="脂質 (g/100g)"
          name="fatPer100g"
          rules={[
            { required: true, message: '脂質を入力してください' },
            { type: 'number', min: 0, message: '0以上の値を入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 1.9"
          />
        </Form.Item>

        <Form.Item
          label="炭水化物 (g/100g)"
          name="carbohydratesPer100g"
          rules={[
            { required: true, message: '炭水化物を入力してください' },
            { type: 'number', min: 0, message: '0以上の値を入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 0.0"
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default FoodFormModal;
