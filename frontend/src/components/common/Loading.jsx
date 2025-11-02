import React from 'react';
import { Spin } from 'antd';
import { LoadingOutlined } from '@ant-design/icons';

/**
 * ローディングコンポーネント
 */
const Loading = ({ size = 'default', tip = '読み込み中...' }) => {
  const icon = <LoadingOutlined style={{ fontSize: size === 'large' ? 48 : 24 }} spin />;

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      padding: '50px'
    }}>
      <Spin indicator={icon} tip={tip} />
    </div>
  );
};

export default Loading;
