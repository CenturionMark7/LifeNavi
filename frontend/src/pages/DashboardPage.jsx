import React from 'react';
import { Typography, Row, Col } from 'antd';
import MainLayout from '../components/layout/MainLayout';
import useAuth from '../hooks/useAuth';
import NutritionSummaryWidget from '../components/dashboard/NutritionSummaryWidget';
import ExpenseSummaryWidget from '../components/dashboard/ExpenseSummaryWidget';
import BodyDataWidget from '../components/dashboard/BodyDataWidget';
import GoalWidget from '../components/dashboard/GoalWidget';
import QuickActions from '../components/dashboard/QuickActions';
import './DashboardPage.css';

const { Title, Text } = Typography;

/**
 * ダッシュボードページ
 */
const DashboardPage = () => {
  const { user } = useAuth();

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="dashboard-page">
        <div className="dashboard-header">
          <Title level={2}>ダッシュボード</Title>
          <Text type="secondary">
            ようこそ、{user?.username || 'ゲスト'}さん
          </Text>
        </div>

        <Row gutter={[16, 16]}>
          {/* サマリーウィジェット */}
          <Col xs={24} sm={24} md={12} lg={8}>
            <NutritionSummaryWidget />
          </Col>

          <Col xs={24} sm={24} md={12} lg={8}>
            <ExpenseSummaryWidget />
          </Col>

          <Col xs={24} sm={24} md={12} lg={8}>
            <BodyDataWidget />
          </Col>

          <Col xs={24} sm={24} md={12} lg={8}>
            <GoalWidget />
          </Col>

          {/* クイックアクション */}
          <Col xs={24}>
            <QuickActions />
          </Col>
        </Row>
      </div>
    </MainLayout>
  );
};

export default DashboardPage;
