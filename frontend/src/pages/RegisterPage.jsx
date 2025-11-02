import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Card, Typography, Space } from 'antd';
import RegisterForm from '../components/auth/RegisterForm';
import './RegisterPage.css';

const { Title, Text } = Typography;

/**
 * 新規登録ページ
 */
const RegisterPage = () => {
  const navigate = useNavigate();

  const handleRegisterSuccess = () => {
    // 登録成功時、ダッシュボードへリダイレクト
    navigate('/');
  };

  return (
    <div className="register-page">
      <Card className="register-card">
        <Space direction="vertical" size="large" style={{ width: '100%', textAlign: 'center' }}>
          <div className="register-header">
            <Title level={2} style={{ color: '#1890ff', marginBottom: 8 }}>
              LifeNavi
            </Title>
            <Text type="secondary">新規アカウント登録</Text>
          </div>

          <RegisterForm onSuccess={handleRegisterSuccess} />

          <div className="register-footer">
            <Text type="secondary">
              既にアカウントをお持ちの方は{' '}
              <Link to="/login">こちら</Link>
            </Text>
          </div>
        </Space>
      </Card>
    </div>
  );
};

export default RegisterPage;
