import React from 'react';
import { Layout, Typography, Space, Avatar, Dropdown } from 'antd';
import {
  UserOutlined,
  SettingOutlined,
  LogoutOutlined
} from '@ant-design/icons';
import './Header.css';

const { Header: AntHeader } = Layout;
const { Title } = Typography;

/**
 * ヘッダーコンポーネント
 */
const Header = ({ username = 'ユーザー' }) => {
  const handleMenuClick = ({ key }) => {
    switch (key) {
      case 'settings':
        // TODO: 設定画面へ遷移
        console.log('設定画面へ');
        break;
      case 'logout':
        // TODO: ログアウト処理
        console.log('ログアウト');
        localStorage.removeItem('token');
        window.location.href = '/login';
        break;
      default:
        break;
    }
  };

  const menuItems = [
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: '設定'
    },
    {
      type: 'divider'
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: 'ログアウト',
      danger: true
    }
  ];

  return (
    <AntHeader className="app-header">
      <div className="header-left">
        <Title level={3} className="app-title">
          LifeNavi
        </Title>
      </div>
      <div className="header-right">
        <Dropdown
          menu={{ items: menuItems, onClick: handleMenuClick }}
          placement="bottomRight"
          trigger={['click']}
        >
          <Space className="user-menu" style={{ cursor: 'pointer' }}>
            <Avatar icon={<UserOutlined />} />
            <span className="username">{username}</span>
          </Space>
        </Dropdown>
      </div>
    </AntHeader>
  );
};

export default Header;
