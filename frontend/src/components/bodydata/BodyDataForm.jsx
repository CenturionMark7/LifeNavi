import React, { useState } from 'react';
import { Card, Form, DatePicker, InputNumber, Button, message } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import bodyDataService from '../../services/bodyDataService';
import './BodyDataForm.css';

/**
 * 身体データフォームコンポーネント
 */
const BodyDataForm = ({ selectedDate, onDateChange, onDataAdded }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    setLoading(true);
    try {
      const measurementData = {
        measuredDate: values.measurementDate.format('YYYY-MM-DD'),
        height: values.height,
        weight: values.weight,
        bodyFatPercentage: values.bodyFatPercentage || null,
        muscleMassPercentage: values.muscleMassPercentage || null
      };

      await bodyDataService.createMeasurement(measurementData);
      message.success('身体データを記録しました');
      form.resetFields();
      form.setFieldsValue({ measurementDate: selectedDate });
      if (onDataAdded) onDataAdded();
    } catch (error) {
      console.error('身体データ記録エラー:', error);
      message.error('身体データの記録に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="身体データを記録" className="body-data-form-card">
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{ measurementDate: selectedDate }}
      >
        <Form.Item
          label="測定日"
          name="measurementDate"
          rules={[{ required: true, message: '測定日を選択してください' }]}
        >
          <DatePicker
            style={{ width: '100%' }}
            format="YYYY年MM月DD日"
            onChange={onDateChange}
            allowClear={false}
          />
        </Form.Item>

        <Form.Item
          label="身長 (cm)"
          name="height"
          rules={[
            { required: true, message: '身長を入力してください' },
            { type: 'number', min: 50, max: 300, message: '50〜300の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={50}
            max={300}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 170.5"
          />
        </Form.Item>

        <Form.Item
          label="体重 (kg)"
          name="weight"
          rules={[
            { required: true, message: '体重を入力してください' },
            { type: 'number', min: 1, max: 500, message: '1〜500の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={1}
            max={500}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 65.5"
          />
        </Form.Item>

        <Form.Item
          label="体脂肪率 (%)"
          name="bodyFatPercentage"
          rules={[
            { type: 'number', min: 0, max: 100, message: '0〜100の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            max={100}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 18.5"
          />
        </Form.Item>

        <Form.Item
          label="骨格筋率 (%)"
          name="muscleMassPercentage"
          rules={[
            { type: 'number', min: 0, max: 100, message: '0〜100の範囲で入力してください' }
          ]}
        >
          <InputNumber
            min={0}
            max={100}
            step={0.1}
            style={{ width: '100%' }}
            placeholder="例: 35.2"
          />
        </Form.Item>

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

export default BodyDataForm;
