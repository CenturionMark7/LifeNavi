import React from 'react';
import { Navigate } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import Loading from './common/Loading';

/**
 * プライベートルート - 認証が必要なページをラップする
 */
const PrivateRoute = ({ children }) => {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return <Loading size="large" tip="認証情報を確認中..." />;
  }

  if (!isAuthenticated) {
    // 未認証の場合はログイン画面へリダイレクト
    return <Navigate to="/login" replace />;
  }

  return children;
};

export default PrivateRoute;
