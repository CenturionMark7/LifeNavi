import React from 'react';
import { Alert } from 'antd';

/**
 * 成功メッセージコンポーネント
 */
const SuccessMessage = ({ message, description, onClose, closable = true }) => {
  return (
    <Alert
      message={message || '成功しました'}
      description={description}
      type="success"
      showIcon
      closable={closable}
      onClose={onClose}
      style={{ marginBottom: '16px' }}
    />
  );
};

export default SuccessMessage;
