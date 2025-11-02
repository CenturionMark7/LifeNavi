import React, { useState } from 'react';
import { Form, Input, Button, Checkbox } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import useAuth from '../../hooks/useAuth';
import ErrorMessage from '../common/ErrorMessage';

/**
 * ログインフォームコンポーネント
 */
const LoginForm = ({ onSuccess }) => {
  const { login } = useAuth();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const onFinish = async (values) => {
    setLoading(true);
    setError(null);

    try {
      await login(values.email, values.password);
      if (onSuccess) {
        onSuccess();
      }
    } catch (err) {
      setError(err.message || 'ログインに失敗しました');
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      {error && (
        <ErrorMessage
          message="ログインエラー"
          description={error}
          onClose={() => setError(null)}
        />
      )}

      <Form
        name="login"
        initialValues={{ remember: true }}
        onFinish={onFinish}
        size="large"
      >
        <Form.Item
          name="email"
          rules={[
            { required: true, message: 'メールアドレスを入力してください' },
            { type: 'email', message: '有効なメールアドレスを入力してください' }
          ]}
        >
          <Input
            prefix={<UserOutlined />}
            placeholder="メールアドレス"
          />
        </Form.Item>

        <Form.Item
          name="password"
          rules={[
            { required: true, message: 'パスワードを入力してください' },
            { min: 6, message: 'パスワードは6文字以上で入力してください' }
          ]}
        >
          <Input.Password
            prefix={<LockOutlined />}
            placeholder="パスワード"
          />
        </Form.Item>

        <Form.Item>
          <Form.Item name="remember" valuePropName="checked" noStyle>
            <Checkbox>ログイン状態を保持する</Checkbox>
          </Form.Item>
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={loading}
            block
          >
            ログイン
          </Button>
        </Form.Item>
      </Form>
    </>
  );
};

export default LoginForm;
