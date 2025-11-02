import React, { useState } from 'react';
import {
  HomeOutlined,
  AppleOutlined,
  HeartOutlined,
  TrophyOutlined,
  DollarOutlined,
  BarChartOutlined,
  SettingOutlined,
  DatabaseOutlined
} from '@ant-design/icons';
import DrawerMenuGroup from './DrawerMenuGroup';
import DrawerMenuItem from './DrawerMenuItem';
import './Drawer.css';

/**
 * ドロワーコンポーネント（ホバーで展開）
 */
const Drawer = () => {
  const [expanded, setExpanded] = useState(false);

  return (
    <div
      className={`app-drawer ${expanded ? 'expanded' : 'collapsed'}`}
      onMouseEnter={() => setExpanded(true)}
      onMouseLeave={() => setExpanded(false)}
    >
      {/* ホーム */}
      <DrawerMenuGroup expanded={expanded}>
        <DrawerMenuItem
          icon={<HomeOutlined />}
          label="ダッシュボード"
          path="/"
          expanded={expanded}
        />
      </DrawerMenuGroup>

      {/* 栄養・健康管理 */}
      <DrawerMenuGroup title="栄養・健康管理" expanded={expanded}>
        <DrawerMenuItem
          icon={<AppleOutlined />}
          label="食事記録"
          path="/nutrition/meals"
          expanded={expanded}
        />
        <DrawerMenuItem
          icon={<DatabaseOutlined />}
          label="食品管理"
          path="/nutrition/foods"
          expanded={expanded}
        />
        <DrawerMenuItem
          icon={<HeartOutlined />}
          label="身体データ"
          path="/body-data"
          expanded={expanded}
        />
        <DrawerMenuItem
          icon={<TrophyOutlined />}
          label="目標設定"
          path="/fitness-goals"
          expanded={expanded}
        />
      </DrawerMenuGroup>

      {/* 家計簿 */}
      <DrawerMenuGroup title="家計簿" expanded={expanded}>
        <DrawerMenuItem
          icon={<DollarOutlined />}
          label="支出管理"
          path="/expenses"
          expanded={expanded}
        />
        <DrawerMenuItem
          icon={<BarChartOutlined />}
          label="統計・分析"
          path="/expenses/statistics"
          expanded={expanded}
        />
      </DrawerMenuGroup>

      {/* 設定 */}
      <DrawerMenuGroup expanded={expanded}>
        <DrawerMenuItem
          icon={<SettingOutlined />}
          label="設定"
          path="/settings"
          expanded={expanded}
        />
      </DrawerMenuGroup>
    </div>
  );
};

export default Drawer;
