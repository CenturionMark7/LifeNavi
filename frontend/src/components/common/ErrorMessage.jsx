import React from 'react';
import { Alert } from 'antd';

/**
 * エラーメッセージコンポーネント
 */
const ErrorMessage = ({ message, description, onClose, closable = true }) => {
  return (
    <Alert
      message={message || 'エラーが発生しました'}
      description={description}
      type="error"
      showIcon
      closable={closable}
      onClose={onClose}
      style={{ marginBottom: '16px' }}
    />
  );
};

export default ErrorMessage;
