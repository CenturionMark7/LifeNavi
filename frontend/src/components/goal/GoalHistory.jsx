import React from 'react';
import { Card, Table, Tag } from 'antd';
import dayjs from 'dayjs';
import './GoalHistory.css';

/**
 * 目標履歴コンポーネント
 */
const GoalHistory = ({ goals, loading }) => {
  // 目標タイプの表示名とカラー
  const getGoalTypeDisplay = (type) => {
    switch (type) {
      case 'WEIGHT_LOSS':
        return { text: '減量', color: 'blue' };
      case 'MUSCLE_GAIN':
        return { text: '筋肉増量', color: 'green' };
      case 'MAINTENANCE':
        return { text: '体重維持', color: 'orange' };
      default:
        return { text: type, color: 'default' };
    }
  };

  const columns = [
    {
      title: '目標タイプ',
      dataIndex: 'goalType',
      key: 'goalType',
      render: (type) => {
        const display = getGoalTypeDisplay(type);
        return <Tag color={display.color}>{display.text}</Tag>;
      },
      width: '12%'
    },
    {
      title: '目標体重 (kg)',
      dataIndex: 'targetWeight',
      key: 'targetWeight',
      align: 'right',
      render: (value) => value ? value.toFixed(1) : '-',
      width: '12%'
    },
    {
      title: '目標体脂肪率 (%)',
      dataIndex: 'targetBodyFatPercentage',
      key: 'targetBodyFatPercentage',
      align: 'right',
      render: (value) => value ? value.toFixed(1) : '-',
      width: '14%'
    },
    {
      title: '開始日',
      dataIndex: 'startDate',
      key: 'startDate',
      render: (date) => dayjs(date).format('YYYY/MM/DD'),
      width: '12%'
    },
    {
      title: '目標達成日',
      dataIndex: 'targetDate',
      key: 'targetDate',
      render: (date) => dayjs(date).format('YYYY/MM/DD'),
      width: '12%'
    },
    {
      title: '目標カロリー (kcal)',
      dataIndex: 'dailyCalorieTarget',
      key: 'dailyCalorieTarget',
      align: 'right',
      render: (value) => value ? value.toLocaleString() : '-',
      width: '14%'
    },
    {
      title: 'ステータス',
      dataIndex: 'isActive',
      key: 'isActive',
      render: (isActive) => (
        <Tag color={isActive ? 'green' : 'default'}>
          {isActive ? 'アクティブ' : '終了'}
        </Tag>
      ),
      width: '12%'
    },
    {
      title: '設定日',
      dataIndex: 'createdAt',
      key: 'createdAt',
      render: (date) => dayjs(date).format('YYYY/MM/DD'),
      sorter: (a, b) => dayjs(a.createdAt).unix() - dayjs(b.createdAt).unix(),
      defaultSortOrder: 'descend',
      width: '12%'
    }
  ];

  return (
    <Card title="目標履歴" className="goal-history-card">
      <Table
        columns={columns}
        dataSource={goals}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `合計 ${total} 件`,
          pageSizeOptions: ['5', '10', '20']
        }}
        scroll={{ x: 1000 }}
      />
    </Card>
  );
};

export default GoalHistory;
