import React, { useState, useEffect } from 'react';
import { Card, Statistic, Row, Col, Spin } from 'antd';
import { HeartOutlined } from '@ant-design/icons';
import bodyDataService from '../../services/bodyDataService';

/**
 * 身体データウィジェット
 */
const BodyDataWidget = () => {
  const [loading, setLoading] = useState(true);
  const [measurement, setMeasurement] = useState(null);

  useEffect(() => {
    fetchLatestMeasurement();
  }, []);

  const fetchLatestMeasurement = async () => {
    try {
      const data = await bodyDataService.getLatestMeasurement();
      setMeasurement(data);
    } catch (error) {
      console.error('身体データ取得エラー:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Card title="身体データ" className="dashboard-widget">
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <Spin />
        </div>
      </Card>
    );
  }

  const weight = measurement?.weight || 0;
  const bmi = measurement?.bmi || 0;
  const bodyFatPercentage = measurement?.bodyFatPercentage || 0;

  // BMIの評価
  let bmiStatus = '普通';
  let bmiColor = '#52c41a';
  if (bmi < 18.5) {
    bmiStatus = '低体重';
    bmiColor = '#faad14';
  } else if (bmi >= 25) {
    bmiStatus = '肥満';
    bmiColor = '#ff4d4f';
  }

  return (
    <Card
      title="身体データ"
      className="dashboard-widget"
      extra={<HeartOutlined style={{ fontSize: '20px', color: '#eb2f96' }} />}
    >
      {measurement ? (
        <>
          <Row gutter={16}>
            <Col span={12}>
              <Statistic
                title="体重"
                value={weight}
                suffix="kg"
                precision={1}
              />
            </Col>
            <Col span={12}>
              <Statistic
                title="BMI"
                value={bmi}
                precision={1}
                valueStyle={{ color: bmiColor }}
              />
            </Col>
          </Row>

          <div style={{ marginTop: '16px', textAlign: 'center' }}>
            <span style={{ color: bmiColor, fontWeight: 600 }}>
              {bmiStatus}
            </span>
          </div>

          {bodyFatPercentage > 0 && (
            <div style={{ marginTop: '16px' }}>
              <Statistic
                title="体脂肪率"
                value={bodyFatPercentage}
                suffix="%"
                precision={1}
              />
            </div>
          )}
        </>
      ) : (
        <div style={{ textAlign: 'center', padding: '20px', color: '#999' }}>
          身体データがありません
        </div>
      )}
    </Card>
  );
};

export default BodyDataWidget;
