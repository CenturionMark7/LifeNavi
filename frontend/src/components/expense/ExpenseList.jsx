import React from 'react';
import { Table, Button, Space, Popconfirm, Tag, Card, Empty } from 'antd';
import { EditOutlined, DeleteOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import './ExpenseList.css';

/**
 * 支出一覧
 */
const ExpenseList = ({ expenses, categories, loading, onEdit, onDelete }) => {
  // カテゴリIDから名前を取得
  const getCategoryName = (categoryId) => {
    const category = categories.find(c => c.id === categoryId);
    return category ? category.name : '未分類';
  };

  // カテゴリIDから色を取得
  const getCategoryColor = (categoryId) => {
    if (!categoryId) return 'default';
    const category = categories.find(c => c.id === categoryId);
    return category?.color || 'blue';
  };

  const columns = [
    {
      title: '日付',
      dataIndex: 'expenseDate',
      key: 'expenseDate',
      width: 120,
      render: (date) => dayjs(date).format('YYYY-MM-DD'),
      sorter: (a, b) => dayjs(a.expenseDate).unix() - dayjs(b.expenseDate).unix(),
      defaultSortOrder: 'descend'
    },
    {
      title: 'カテゴリ',
      dataIndex: 'categoryId',
      key: 'categoryId',
      width: 120,
      render: (categoryId) => (
        <Tag color={getCategoryColor(categoryId)}>
          {getCategoryName(categoryId)}
        </Tag>
      ),
      filters: categories.map(cat => ({
        text: cat.name,
        value: cat.id
      })),
      onFilter: (value, record) => record.categoryId === value
    },
    {
      title: '説明',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true
    },
    {
      title: '金額',
      dataIndex: 'amount',
      key: 'amount',
      width: 120,
      align: 'right',
      render: (amount) => `¥${Number(amount).toLocaleString()}`,
      sorter: (a, b) => a.amount - b.amount
    },
    {
      title: '操作',
      key: 'action',
      width: 120,
      align: 'center',
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => onEdit(record)}
            size="small"
          >
            編集
          </Button>
          <Popconfirm
            title="削除確認"
            description="この支出を削除してもよろしいですか?"
            onConfirm={() => onDelete(record.id)}
            okText="削除"
            cancelText="キャンセル"
            okButtonProps={{ danger: true }}
          >
            <Button
              type="link"
              danger
              icon={<DeleteOutlined />}
              size="small"
            >
              削除
            </Button>
          </Popconfirm>
        </Space>
      )
    }
  ];

  // 支出の合計を計算
  const totalAmount = expenses.reduce((sum, expense) => sum + Number(expense.amount), 0);

  return (
    <Card
      title="支出一覧"
      className="expense-list-card"
      extra={
        expenses.length > 0 && (
          <span className="total-amount">
            合計: <strong>¥{totalAmount.toLocaleString()}</strong>
          </span>
        )
      }
    >
      {expenses.length === 0 && !loading ? (
        <Empty
          description="支出データがありません"
          image={Empty.PRESENTED_IMAGE_SIMPLE}
        />
      ) : (
        <Table
          columns={columns}
          dataSource={expenses}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showSizeChanger: true,
            showTotal: (total) => `全 ${total} 件`,
            pageSizeOptions: ['10', '20', '50', '100']
          }}
          scroll={{ x: 800 }}
        />
      )}
    </Card>
  );
};

export default ExpenseList;
