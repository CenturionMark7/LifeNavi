import React from 'react';
import { Card, Button, Space } from 'antd';
import {
  AppleOutlined,
  DollarOutlined,
  HeartOutlined,
  PlusOutlined
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import './QuickActions.css';

/**
 * クイックアクションコンポーネント
 */
const QuickActions = () => {
  const navigate = useNavigate();

  const actions = [
    {
      key: 'meal',
      icon: <AppleOutlined />,
      label: '食事を記録',
      color: '#52c41a',
      onClick: () => navigate('/nutrition/meals')
    },
    {
      key: 'expense',
      icon: <DollarOutlined />,
      label: '支出を登録',
      color: '#faad14',
      onClick: () => navigate('/expenses')
    },
    {
      key: 'body',
      icon: <HeartOutlined />,
      label: '体重を記録',
      color: '#eb2f96',
      onClick: () => navigate('/body-data')
    }
  ];

  return (
    <Card title="クイックアクション" className="dashboard-widget quick-actions-card">
      <Space size="middle" wrap className="quick-actions-container">
        {actions.map((action) => (
          <Button
            key={action.key}
            type="primary"
            size="large"
            icon={action.icon}
            onClick={action.onClick}
            className="quick-action-button"
            style={{
              backgroundColor: action.color,
              borderColor: action.color
            }}
          >
            <PlusOutlined style={{ fontSize: '12px' }} />
            {action.label}
          </Button>
        ))}
      </Space>
    </Card>
  );
};

export default QuickActions;
