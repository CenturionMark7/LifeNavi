import React, { useState, useEffect, useCallback } from 'react';
import { Typography, Row, Col } from 'antd';
import MainLayout from '../components/layout/MainLayout';
import useAuth from '../hooks/useAuth';
import BodyDataForm from '../components/bodydata/BodyDataForm';
import BodyDataHistory from '../components/bodydata/BodyDataHistory';
import BodyDataChart from '../components/bodydata/BodyDataChart';
import bodyDataService from '../services/bodyDataService';
import dayjs from 'dayjs';
import './BodyDataPage.css';

const { Title } = Typography;

/**
 * 身体データ記録ページ
 */
const BodyDataPage = () => {
  const { user } = useAuth();
  const [selectedDate, setSelectedDate] = useState(dayjs());
  const [measurements, setMeasurements] = useState([]);
  const [loading, setLoading] = useState(false);

  const fetchMeasurements = useCallback(async () => {
    setLoading(true);
    try {
      const endDate = dayjs();
      const startDate = endDate.subtract(30, 'day');
      const data = await bodyDataService.getMeasurements(
        startDate.format('YYYY-MM-DD'),
        endDate.format('YYYY-MM-DD')
      );
      setMeasurements(data);
    } catch (error) {
      console.error('身体データ取得エラー:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchMeasurements();
  }, [fetchMeasurements]);

  const handleDataAdded = () => {
    fetchMeasurements();
  };

  const handleDelete = async (measurementId) => {
    try {
      await bodyDataService.deleteMeasurement(measurementId);
      fetchMeasurements();
    } catch (error) {
      console.error('身体データ削除エラー:', error);
    }
  };

  return (
    <MainLayout username={user?.username || 'ゲスト'}>
      <div className="body-data-page">
        <div className="page-header">
          <Title level={2}>身体データ記録</Title>
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} lg={10}>
            <BodyDataForm
              selectedDate={selectedDate}
              onDateChange={setSelectedDate}
              onDataAdded={handleDataAdded}
            />
          </Col>

          <Col xs={24} lg={14}>
            <BodyDataChart measurements={measurements} loading={loading} />
          </Col>

          <Col xs={24}>
            <BodyDataHistory
              measurements={measurements}
              loading={loading}
              onDelete={handleDelete}
            />
          </Col>
        </Row>
      </div>
    </MainLayout>
  );
};

export default BodyDataPage;
