import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Result, Button } from 'antd';

/**
 * 404 Not Found ページ
 */
const NotFoundPage = () => {
  const navigate = useNavigate();

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      minHeight: '100vh'
    }}>
      <Result
        status="404"
        title="404"
        subTitle="お探しのページは見つかりませんでした。"
        extra={
          <Button type="primary" onClick={() => navigate('/')}>
            ホームに戻る
          </Button>
        }
      />
    </div>
  );
};

export default NotFoundPage;
