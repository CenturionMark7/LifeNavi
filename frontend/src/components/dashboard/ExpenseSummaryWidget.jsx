import React, { useState, useEffect } from 'react';
import { Card, Statistic, List, Tag, Spin } from 'antd';
import { DollarOutlined } from '@ant-design/icons';
import expenseService from '../../services/expenseService';
import dayjs from 'dayjs';

/**
 * 支出サマリーウィジェット
 */
const ExpenseSummaryWidget = () => {
  const [loading, setLoading] = useState(true);
  const [summary, setSummary] = useState(null);

  useEffect(() => {
    fetchExpenseSummary();
  }, []);

  const fetchExpenseSummary = async () => {
    try {
      const now = dayjs();
      const year = now.year();
      const month = now.month() + 1;
      const data = await expenseService.getMonthlySummary(year, month);
      setSummary(data);
    } catch (error) {
      console.error('支出サマリー取得エラー:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Card title="今月の支出" className="dashboard-widget">
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <Spin />
        </div>
      </Card>
    );
  }

  const totalAmount = summary?.totalAmount || 0;
  const categorySummaries = summary?.categorySummaries || [];
  const topCategories = categorySummaries.slice(0, 3);

  return (
    <Card
      title="今月の支出"
      className="dashboard-widget"
      extra={<DollarOutlined style={{ fontSize: '20px', color: '#faad14' }} />}
    >
      <Statistic
        title="合計金額"
        value={totalAmount}
        suffix="円"
        precision={0}
        valueStyle={{ color: '#cf1322' }}
      />

      {topCategories.length > 0 && (
        <>
          <div style={{ marginTop: '16px', marginBottom: '8px', fontWeight: 600 }}>
            カテゴリ別トップ3
          </div>
          <List
            size="small"
            dataSource={topCategories}
            renderItem={(item, index) => (
              <List.Item>
                <span>
                  {index + 1}. {item.categoryName}
                </span>
                <span>
                  <Tag color={item.colorCode || 'blue'}>
                    {item.totalAmount?.toLocaleString()}円
                  </Tag>
                  ({item.percentage}%)
                </span>
              </List.Item>
            )}
          />
        </>
      )}

      {topCategories.length === 0 && (
        <div style={{ textAlign: 'center', padding: '20px', color: '#999' }}>
          今月の支出データがありません
        </div>
      )}
    </Card>
  );
};

export default ExpenseSummaryWidget;
