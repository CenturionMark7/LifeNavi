import React, { useState } from 'react';
import { Card, Form, Select, InputNumber, DatePicker, Input, Button, message } from 'antd';
import { SaveOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import fitnessGoalService from '../../services/fitnessGoalService';
import './GoalSettingForm.css';

const { TextArea } = Input;

/**
 * 目標設定フォームコンポーネント
 */
const GoalSettingForm = ({ currentGoal, onGoalSet }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);

  // 既存の目標がある場合、フォームに設定
  const initialValues = currentGoal ? {
    goalType: currentGoal.goalType,
    targetWeight: currentGoal.targetWeight,
    targetBodyFatPercentage: currentGoal.targetBodyFatPercentage,
    startDate: dayjs(currentGoal.startDate),
    targetDate: dayjs(currentGoal.targetDate),
    dailyCalorieTarget: currentGoal.dailyCalorieTarget,
    notes: currentGoal.notes
  } : {
    startDate: dayjs()
  };

  const onFinish = async (values) => {
    setLoading(true);
    try {
      const goalData = {
        goalType: values.goalType,
        targetWeight: values.targetWeight || null,
        targetBodyFatPercentage: values.targetBodyFatPercentage || null,
        startDate: values.startDate.format('YYYY-MM-DD'),
        targetDate: values.targetDate.format('YYYY-MM-DD'),
        dailyCalorieTarget: values.dailyCalorieTarget || null,
        notes: values.notes || null
      };

      if (currentGoal) {
        await fitnessGoalService.updateGoal(currentGoal.id, goalData);
        message.success('目標を更新しました');
      } else {
        await fitnessGoalService.setGoal(goalData);
        message.success('目標を設定しました');
      }

      if (onGoalSet) onGoalSet();
    } catch (error) {
      console.error('目標設定エラー:', error);
      message.error('目標の設定に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title={currentGoal ? "目標を編集" : "新しい目標を設定"} className="goal-setting-form-card">
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={initialValues}
      >
        <Form.Item
          label="目標タイプ"
          name="goalType"
          rules={[{ required: true, message: '目標タイプを選択してください' }]}
        >
          <Select placeholder="目標タイプを選択">
            <Select.Option value="WEIGHT_LOSS">減量</Select.Option>
            <Select.Option value="MUSCLE_GAIN">筋肉増量</Select.Option>
            <Select.Option value="MAINTENANCE">体重維持</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item
          label="目標体重 (kg)"
          name="targetWeight"
          rules={[
            { type: 'number', min: 30, max: 200, message: '30〜200の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={30}
            max={200}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 65.0"
          />
        </Form.Item>

        <Form.Item
          label="目標体脂肪率 (%)"
          name="targetBodyFatPercentage"
          rules={[
            { type: 'number', min: 0, max: 100, message: '0〜100の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            max={100}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 18.0"
          />
        </Form.Item>

        <Form.Item
          label="開始日"
          name="startDate"
          rules={[{ required: true, message: '開始日を選択してください' }]}
        >
          <DatePicker
            style={{ width: '100%' }}
            format="YYYY年MM月DD日"
          />
        </Form.Item>

        <Form.Item
          label="目標達成日"
          name="targetDate"
          rules={[{ required: true, message: '目標達成日を選択してください' }]}
        >
          <DatePicker
            style={{ width: '100%' }}
            format="YYYY年MM月DD日"
          />
        </Form.Item>

        <Form.Item
          label="1日の目標カロリー (kcal)"
          name="dailyCalorieTarget"
          rules={[
            { type: 'number', min: 500, max: 5000, message: '500〜5000の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={500}
            max={5000}
            step={10}
            style={{ width: '100%' }}
            placeholder="例: 2000"
          />
        </Form.Item>

        <Form.Item
          label="メモ"
          name="notes"
        >
          <TextArea
            rows={4}
            placeholder="目標達成のためのメモや計画を記入してください"
          />
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            icon={<SaveOutlined />}
            loading={loading}
            block
          >
            {currentGoal ? '目標を更新' : '目標を設定'}
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
};

export default GoalSettingForm;
