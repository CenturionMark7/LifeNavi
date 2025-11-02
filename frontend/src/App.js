import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import jaJP from 'antd/locale/ja_JP';
import { AuthProvider } from './contexts/AuthContext';
import PrivateRoute from './components/PrivateRoute';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import MealRecordPage from './pages/MealRecordPage';
import FoodManagementPage from './pages/FoodManagementPage';
import BodyDataPage from './pages/BodyDataPage';
import FitnessGoalPage from './pages/goal/FitnessGoalPage';
import NotFoundPage from './pages/NotFoundPage';
import './App.css';

/**
 * メインアプリケーションコンポーネント
 */
function App() {
  return (
    <ConfigProvider locale={jaJP}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* 公開ルート */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* プライベートルート */}
            <Route
              path="/"
              element={
                <PrivateRoute>
                  <DashboardPage />
                </PrivateRoute>
              }
            />

            <Route
              path="/nutrition/meals"
              element={
                <PrivateRoute>
                  <MealRecordPage />
                </PrivateRoute>
              }
            />

            <Route
              path="/nutrition/foods"
              element={
                <PrivateRoute>
                  <FoodManagementPage />
                </PrivateRoute>
              }
            />

            <Route
              path="/body-data"
              element={
                <PrivateRoute>
                  <BodyDataPage />
                </PrivateRoute>
              }
            />

            <Route
              path="/fitness-goals"
              element={
                <PrivateRoute>
                  <FitnessGoalPage />
                </PrivateRoute>
              }
            />

            {/* デフォルトリダイレクト */}
            <Route path="/home" element={<Navigate to="/" replace />} />

            {/* 404 */}
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ConfigProvider>
  );
}

export default App;
