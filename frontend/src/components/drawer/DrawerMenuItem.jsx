import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import './DrawerMenuItem.css';

/**
 * ドロワーメニュー項目コンポーネント
 */
const DrawerMenuItem = ({ icon, label, path, expanded }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const isActive = location.pathname === path;

  const handleClick = () => {
    if (path) {
      navigate(path);
    }
  };

  return (
    <div
      className={`drawer-menu-item ${isActive ? 'active' : ''}`}
      onClick={handleClick}
    >
      <div className="menu-item-icon">{icon}</div>
      <div className={`menu-item-label ${expanded ? 'visible' : 'hidden'}`}>
        {label}
      </div>
    </div>
  );
};

export default DrawerMenuItem;
