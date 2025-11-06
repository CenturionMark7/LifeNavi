import React, { useState, useEffect, useCallback } from 'react';
import { Typography, Row, Col, DatePicker, Button, Space } from 'antd';
import { UploadOutlined } from '@ant-design/icons';
import MainLayout from '../components/layout/MainLayout';
import useAuth from '../hooks/useAuth';
import ExpenseForm from '../components/expense/ExpenseForm';
import ExpenseList from '../components/expense/ExpenseList';
import CsvImportModal from '../components/expense/CsvImportModal';
import expenseService from '../services/expenseService';
import dayjs from 'dayjs';
import './ExpensePage.css';

const { Title } = Typography;

/**
 * 支出管理ページ
 */
const ExpensePage = () => {
  const { user } = useAuth();
  const [selectedDate, setSelectedDate] = useState(
    dayjs().subtract(1, 'month') // デフォルトを前月に設定
  );
  const [expenses, setExpenses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [editingExpense, setEditingExpense] = useState(null);
  const [csvImportVisible, setCsvImportVisible] = useState(false);

  // カテゴリを取得
  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    try {
      const data = await expenseService.getCategories();
      setCategories(data);
    } catch (error) {
      console.error('カテゴリ取得エラー:', error);
    }
  };

  const fetchExpenses = useCallback(async () => {
    setLoading(true);
    try {
      // 選択された月の支出を取得
      const year = selectedDate.year();
      const month = selectedDate.month() + 1;
      const data = await expenseService.getExpensesByYearMonth(year, month);
      setExpenses(data);
    } catch (error) {
      console.error('支出取得エラー:', error);
    } finally {
      setLoading(false);
    }
  }, [selectedDate]);

  useEffect(() => {
    fetchExpenses();
  }, [fetchExpenses]);

  const handleExpenseAdded = () => {
    fetchExpenses();
  };

  const handleEdit = (expense) => {
    setEditingExpense(expense);
  };

  const handleCancelEdit = () => {
    setEditingExpense(null);
  };

  const handleDelete = async (expenseId) => {
    try {
      await expenseService.deleteExpense(expenseId);
      fetchExpenses();
    } catch (error) {
      console.error('支出削除エラー:', error);
    }
  };

  const handleCsvImport = () => {
    setCsvImportVisible(true);
  };

  const handleCsvImportComplete = () => {
    fetchExpenses();
  };

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="expense-page">
        <div className="page-header">
          <Title level={2}>支出管理</Title>
          <Space>
            <DatePicker
              value={selectedDate}
              onChange={setSelectedDate}
              picker="month"
              format="YYYY年MM月"
              allowClear={false}
            />
            <Button
              type="default"
              icon={<UploadOutlined />}
              onClick={handleCsvImport}
            >
              CSVインポート
            </Button>
          </Space>
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} lg={10}>
            <ExpenseForm
              selectedDate={selectedDate}
              onDateChange={setSelectedDate}
              onExpenseAdded={handleExpenseAdded}
              editingExpense={editingExpense}
              onCancelEdit={handleCancelEdit}
            />
          </Col>

          <Col xs={24} lg={14}>
            <ExpenseList
              expenses={expenses}
              categories={categories}
              loading={loading}
              onEdit={handleEdit}
              onDelete={handleDelete}
            />
          </Col>
        </Row>

        <CsvImportModal
          visible={csvImportVisible}
          onClose={() => setCsvImportVisible(false)}
          onImportComplete={handleCsvImportComplete}
        />
      </div>
    </MainLayout>
  );
};

export default ExpensePage;
