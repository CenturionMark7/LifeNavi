import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Card, Typography, Space } from 'antd';
import LoginForm from '../components/auth/LoginForm';
import './LoginPage.css';

const { Title, Text } = Typography;

/**
 * ログインページ
 */
const LoginPage = () => {
  const navigate = useNavigate();

  const handleLoginSuccess = () => {
    // ログイン成功時、ダッシュボードへリダイレクト
    navigate('/');
  };

  return (
    <div className="login-page">
      <Card className="login-card">
        <Space direction="vertical" size="large" style={{ width: '100%', textAlign: 'center' }}>
          <div className="login-header">
            <Title level={2} style={{ color: '#1890ff', marginBottom: 8 }}>
              LifeNavi
            </Title>
            <Text type="secondary">あなたの生活をナビゲート</Text>
          </div>

          <LoginForm onSuccess={handleLoginSuccess} />

          <div className="login-footer">
            <Text type="secondary">
              アカウントをお持ちでない方は{' '}
              <Link to="/register">こちら</Link>
            </Text>
          </div>
        </Space>
      </Card>
    </div>
  );
};

export default LoginPage;
