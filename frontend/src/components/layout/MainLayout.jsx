import React from 'react';
import { Layout } from 'antd';
import Header from './Header';
import Drawer from '../drawer/Drawer';
import './MainLayout.css';

const { Content } = Layout;

/**
 * メインレイアウトコンポーネント
 */
const MainLayout = ({ children, username }) => {
  return (
    <Layout className="main-layout">
      <Header username={username} />
      <Drawer />
      <Content className="main-content">
        {children}
      </Content>
    </Layout>
  );
};

export default MainLayout;
