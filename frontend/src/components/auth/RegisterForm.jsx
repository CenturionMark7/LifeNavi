import React, { useState } from 'react';
import { Form, Input, Button, Radio, DatePicker } from 'antd';
import { UserOutlined, MailOutlined, LockOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import useAuth from '../../hooks/useAuth';
import ErrorMessage from '../common/ErrorMessage';

/**
 * 新規登録フォームコンポーネント
 */
const RegisterForm = ({ onSuccess }) => {
  const { register } = useAuth();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [form] = Form.useForm();

  const onFinish = async (values) => {
    setLoading(true);
    setError(null);

    try {
      // DatePickerの日付をフォーマット
      const userData = {
        ...values,
        birthDate: values.birthDate ? values.birthDate.format('YYYY-MM-DD') : null
      };

      await register(userData);
      if (onSuccess) {
        onSuccess();
      }
    } catch (err) {
      setError(err.message || 'アカウント登録に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      {error && (
        <ErrorMessage
          message="登録エラー"
          description={error}
          onClose={() => setError(null)}
        />
      )}

      <Form
        form={form}
        name="register"
        onFinish={onFinish}
        size="large"
        layout="vertical"
      >
        <Form.Item
          name="username"
          label="ユーザー名"
          rules={[
            { required: true, message: 'ユーザー名を入力してください' },
            { min: 2, message: 'ユーザー名は2文字以上で入力してください' },
            { max: 50, message: 'ユーザー名は50文字以内で入力してください' }
          ]}
        >
          <Input
            prefix={<UserOutlined />}
            placeholder="ユーザー名"
          />
        </Form.Item>

        <Form.Item
          name="email"
          label="メールアドレス"
          rules={[
            { required: true, message: 'メールアドレスを入力してください' },
            { type: 'email', message: '有効なメールアドレスを入力してください' }
          ]}
        >
          <Input
            prefix={<MailOutlined />}
            placeholder="メールアドレス"
          />
        </Form.Item>

        <Form.Item
          name="password"
          label="パスワード"
          rules={[
            { required: true, message: 'パスワードを入力してください' },
            { min: 8, message: 'パスワードは8文字以上で入力してください' }
          ]}
        >
          <Input.Password
            prefix={<LockOutlined />}
            placeholder="パスワード（8文字以上）"
          />
        </Form.Item>

        <Form.Item
          name="confirmPassword"
          label="パスワード（確認）"
          dependencies={['password']}
          rules={[
            { required: true, message: 'パスワード（確認）を入力してください' },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue('password') === value) {
                  return Promise.resolve();
                }
                return Promise.reject(new Error('パスワードが一致しません'));
              }
            })
          ]}
        >
          <Input.Password
            prefix={<LockOutlined />}
            placeholder="パスワード（確認）"
          />
        </Form.Item>

        <Form.Item
          name="gender"
          label="性別"
          rules={[{ required: true, message: '性別を選択してください' }]}
        >
          <Radio.Group>
            <Radio value="MALE">男性</Radio>
            <Radio value="FEMALE">女性</Radio>
            <Radio value="OTHER">その他</Radio>
          </Radio.Group>
        </Form.Item>

        <Form.Item
          name="birthDate"
          label="生年月日"
          rules={[{ required: true, message: '生年月日を選択してください' }]}
        >
          <DatePicker
            style={{ width: '100%' }}
            placeholder="生年月日を選択"
            format="YYYY-MM-DD"
            disabledDate={(current) => current && current > dayjs().endOf('day')}
          />
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={loading}
            block
          >
            アカウント登録
          </Button>
        </Form.Item>
      </Form>
    </>
  );
};

export default RegisterForm;
