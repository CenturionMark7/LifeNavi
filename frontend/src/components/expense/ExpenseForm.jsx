import React, { useState, useEffect } from 'react';
import { Form, Input, InputNumber, DatePicker, Select, Button, Card, message, AutoComplete } from 'antd';
import { SaveOutlined } from '@ant-design/icons';
import expenseService from '../../services/expenseService';
import dayjs from 'dayjs';
import './ExpenseForm.css';

const { TextArea } = Input;
const { Option } = Select;

/**
 * 支出登録フォーム
 */
const ExpenseForm = ({ selectedDate, onDateChange, onExpenseAdded, editingExpense, onCancelEdit }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [categories, setCategories] = useState([]);
  const [items, setItems] = useState([]);
  const [itemOptions, setItemOptions] = useState([]);

  // カテゴリと項目を取得
  useEffect(() => {
    fetchCategories();
    fetchItems();
  }, []);

  // 編集時にフォームに値をセット
  useEffect(() => {
    if (editingExpense) {
      form.setFieldsValue({
        expenseDate: dayjs(editingExpense.expenseDate),
        categoryId: editingExpense.categoryId,
        itemId: editingExpense.itemId,
        description: editingExpense.description,
        amount: editingExpense.amount,
        memo: editingExpense.memo
      });
    } else {
      form.resetFields();
      form.setFieldsValue({
        expenseDate: selectedDate
      });
    }
  }, [editingExpense, selectedDate, form]);

  const fetchCategories = async () => {
    try {
      const data = await expenseService.getCategories();
      setCategories(data);
    } catch (error) {
      console.error('カテゴリ取得エラー:', error);
      message.error('カテゴリの取得に失敗しました');
    }
  };

  const fetchItems = async () => {
    try {
      const data = await expenseService.getItems();
      setItems(data);
      setItemOptions(data.map(item => ({
        value: item.name,
        label: item.name,
        id: item.id
      })));
    } catch (error) {
      console.error('項目取得エラー:', error);
    }
  };

  const onFinish = async (values) => {
    setLoading(true);
    try {
      const expenseData = {
        expenseDate: values.expenseDate.format('YYYY-MM-DD'),
        categoryId: values.categoryId || null,
        itemId: values.itemId || null,
        description: values.description,
        amount: values.amount,
        memo: values.memo || null
      };

      if (editingExpense) {
        await expenseService.updateExpense(editingExpense.id, expenseData);
        message.success('支出を更新しました');
        onCancelEdit();
      } else {
        await expenseService.createExpense(expenseData);
        message.success('支出を登録しました');
        form.resetFields();
        form.setFieldsValue({ expenseDate: selectedDate });
      }

      onExpenseAdded();
    } catch (error) {
      console.error('支出登録エラー:', error);
      message.error(editingExpense ? '支出の更新に失敗しました' : '支出の登録に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  const handleItemSearch = (searchText) => {
    if (!searchText) {
      setItemOptions(items.map(item => ({
        value: item.name,
        label: item.name,
        id: item.id
      })));
    } else {
      const filtered = items
        .filter(item => item.name.toLowerCase().includes(searchText.toLowerCase()))
        .map(item => ({
          value: item.name,
          label: item.name,
          id: item.id
        }));
      setItemOptions(filtered);
    }
  };

  const handleItemSelect = (value, option) => {
    // 項目を選択した場合、その項目のIDをセット
    form.setFieldsValue({ itemId: option.id });
    // 項目に紐づくカテゴリがあれば自動セット
    const selectedItem = items.find(item => item.id === option.id);
    if (selectedItem && selectedItem.categoryId) {
      form.setFieldsValue({ categoryId: selectedItem.categoryId });
    }
  };

  const handleCancel = () => {
    form.resetFields();
    form.setFieldsValue({ expenseDate: selectedDate });
    if (onCancelEdit) {
      onCancelEdit();
    }
  };

  return (
    <Card title={editingExpense ? "支出編集" : "支出登録"} className="expense-form-card">
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{
          expenseDate: selectedDate
        }}
      >
        <Form.Item
          label="支出日"
          name="expenseDate"
          rules={[{ required: true, message: '支出日を選択してください' }]}
        >
          <DatePicker
            style={{ width: '100%' }}
            format="YYYY-MM-DD"
            onChange={(date) => onDateChange && onDateChange(date)}
          />
        </Form.Item>

        <Form.Item
          label="カテゴリ"
          name="categoryId"
        >
          <Select
            placeholder="カテゴリを選択"
            allowClear
          >
            {categories.map(category => (
              <Option key={category.id} value={category.id}>
                {category.name}
              </Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item
          label="項目"
          name="itemId"
          hidden
        >
          <Input />
        </Form.Item>

        <Form.Item
          label="説明"
          name="description"
          rules={[
            { required: true, message: '説明を入力してください' },
            { max: 500, message: '説明は500文字以内で入力してください' }
          ]}
        >
          <AutoComplete
            options={itemOptions}
            onSearch={handleItemSearch}
            onSelect={handleItemSelect}
            placeholder="支出の説明を入力（既存項目から選択可）"
          />
        </Form.Item>

        <Form.Item
          label="金額"
          name="amount"
          rules={[
            { required: true, message: '金額を入力してください' },
            { type: 'number', min: 0.01, message: '金額は0.01以上で入力してください' }
          ]}
        >
          <InputNumber
            style={{ width: '100%' }}
            min={0.01}
            step={1}
            precision={2}
            placeholder="金額を入力"
          />
        </Form.Item>

        <Form.Item
          label="メモ"
          name="memo"
          rules={[
            { max: 1000, message: 'メモは1000文字以内で入力してください' }
          ]}
        >
          <TextArea
            rows={3}
            placeholder="メモを入力（任意）"
          />
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={loading}
            icon={<SaveOutlined />}
            block
          >
            {editingExpense ? '更新' : '登録'}
          </Button>
          {editingExpense && (
            <Button
              onClick={handleCancel}
              style={{ marginTop: '8px' }}
              block
            >
              キャンセル
            </Button>
          )}
        </Form.Item>
      </Form>
    </Card>
  );
};

export default ExpenseForm;
