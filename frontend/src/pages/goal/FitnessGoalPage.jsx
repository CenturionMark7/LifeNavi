import React, { useState, useEffect } from 'react';
import { Row, Col, Tabs, message, Modal } from 'antd';
import { TrophyOutlined, HistoryOutlined } from '@ant-design/icons';
import MainLayout from '../../components/layout/MainLayout';
import useAuth from '../../hooks/useAuth';
import GoalSettingForm from '../../components/goal/GoalSettingForm';
import CurrentGoalDisplay from '../../components/goal/CurrentGoalDisplay';
import GoalProgressChart from '../../components/goal/GoalProgressChart';
import GoalHistory from '../../components/goal/GoalHistory';
import fitnessGoalService from '../../services/fitnessGoalService';
import bodyDataService from '../../services/bodyDataService';
import './FitnessGoalPage.css';

/**
 * フィットネス目標設定ページ
 */
const FitnessGoalPage = () => {
  const { user } = useAuth();
  const [currentGoal, setCurrentGoal] = useState(null);
  const [goalHistory, setGoalHistory] = useState([]);
  const [measurements, setMeasurements] = useState([]);
  const [latestMeasurement, setLatestMeasurement] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showEditForm, setShowEditForm] = useState(false);

  // データを取得
  const fetchData = async () => {
    setLoading(true);
    try {
      // 現在の目標を取得
      try {
        const goal = await fitnessGoalService.getCurrentGoal();
        setCurrentGoal(goal);
      } catch (error) {
        // 目標が設定されていない場合
        setCurrentGoal(null);
      }

      // 目標履歴を取得
      const history = await fitnessGoalService.getGoalHistory();
      setGoalHistory(history);

      // 過去30日間の測定データを取得
      const endDate = new Date();
      const startDate = new Date();
      startDate.setDate(startDate.getDate() - 30);

      const measurementsData = await bodyDataService.getMeasurementHistory(
        startDate.toISOString().split('T')[0],
        endDate.toISOString().split('T')[0]
      );
      setMeasurements(measurementsData);

      // 最新の測定データを取得
      try {
        const latest = await bodyDataService.getLatestMeasurement();
        setLatestMeasurement(latest);
      } catch (error) {
        setLatestMeasurement(null);
      }
    } catch (error) {
      console.error('データ取得エラー:', error);
      message.error('データの取得に失敗しました');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  // 目標設定/更新後の処理
  const handleGoalSet = async () => {
    setShowEditForm(false);
    await fetchData();
  };

  // 目標編集ボタン押下時
  const handleEdit = () => {
    setShowEditForm(true);
  };

  // 目標非アクティブ化
  const handleDeactivate = () => {
    Modal.confirm({
      title: '目標を終了しますか？',
      content: 'この目標を終了してもよろしいですか？',
      okText: '終了',
      cancelText: 'キャンセル',
      okButtonProps: { danger: true },
      onOk: async () => {
        try {
          await fitnessGoalService.deactivateGoal(currentGoal.id);
          message.success('目標を終了しました');
          await fetchData();
        } catch (error) {
          console.error('目標終了エラー:', error);
          message.error('目標の終了に失敗しました');
        }
      }
    });
  };

  const items = [
    {
      key: 'current',
      label: (
        <span>
          <TrophyOutlined />
          現在の目標
        </span>
      ),
      children: (
        <div className="goal-content">
          <Row gutter={[24, 24]}>
            <Col xs={24} lg={12}>
              {showEditForm || !currentGoal ? (
                <GoalSettingForm
                  currentGoal={showEditForm ? currentGoal : null}
                  onGoalSet={handleGoalSet}
                />
              ) : (
                <CurrentGoalDisplay
                  goal={currentGoal}
                  currentWeight={latestMeasurement?.weight}
                  currentBodyFat={latestMeasurement?.bodyFatPercentage}
                  loading={loading}
                  onEdit={handleEdit}
                  onDeactivate={handleDeactivate}
                />
              )}
            </Col>
            <Col xs={24} lg={12}>
              <GoalProgressChart
                measurements={measurements}
                goal={currentGoal}
                loading={loading}
              />
            </Col>
          </Row>
        </div>
      )
    },
    {
      key: 'history',
      label: (
        <span>
          <HistoryOutlined />
          目標履歴
        </span>
      ),
      children: (
        <div className="goal-content">
          <GoalHistory goals={goalHistory} loading={loading} />
        </div>
      )
    }
  ];

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="fitness-goal-page">
        <h1>フィットネス目標管理</h1>
        <Tabs items={items} defaultActiveKey="current" />
      </div>
    </MainLayout>
  );
};

export default FitnessGoalPage;
