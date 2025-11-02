import React from 'react';
import './DrawerMenuGroup.css';

/**
 * ドロワーメニューグループコンポーネント
 */
const DrawerMenuGroup = ({ title, children, expanded }) => {
  return (
    <div className="drawer-menu-group">
      {expanded && (
        <div className="menu-group-title">{title}</div>
      )}
      <div className="menu-group-items">{children}</div>
    </div>
  );
};

export default DrawerMenuGroup;
