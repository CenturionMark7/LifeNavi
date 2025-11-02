import React from 'react';
import { Card, Empty, Spin } from 'antd';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import dayjs from 'dayjs';
import './BodyDataChart.css';

/**
 * 身体データチャートコンポーネント
 */
const BodyDataChart = ({ measurements, loading }) => {
  if (loading) {
    return (
      <Card title="推移グラフ" className="body-data-chart-card">
        <div className="chart-loading">
          <Spin />
        </div>
      </Card>
    );
  }

  if (!measurements || measurements.length === 0) {
    return (
      <Card title="推移グラフ" className="body-data-chart-card">
        <Empty description="データがありません" />
      </Card>
    );
  }

  // データを日付順にソート（古い順）
  const sortedData = [...measurements]
    .sort((a, b) => dayjs(a.measuredDate).unix() - dayjs(b.measuredDate).unix())
    .map(m => ({
      date: dayjs(m.measuredDate).format('MM/DD'),
      height: m.height,
      weight: m.weight,
      bodyFat: m.bodyFatPercentage,
      muscleMassPercentage: m.muscleMassPercentage,
      bmi: m.bmi
    }));

  return (
    <Card title="推移グラフ（過去30日間）" className="body-data-chart-card">
      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={sortedData} margin={{ top: 5, right: 30, left: 0, bottom: 5 }}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="date" />
          <YAxis />
          <Tooltip />
          <Legend />
          <Line
            type="monotone"
            dataKey="height"
            stroke="#722ed1"
            name="身長 (cm)"
            strokeWidth={2}
            dot={{ r: 4 }}
          />
          <Line
            type="monotone"
            dataKey="weight"
            stroke="#1890ff"
            name="体重 (kg)"
            strokeWidth={2}
            dot={{ r: 4 }}
          />
          <Line
            type="monotone"
            dataKey="bodyFat"
            stroke="#faad14"
            name="体脂肪率 (%)"
            strokeWidth={2}
            dot={{ r: 4 }}
          />
          <Line
            type="monotone"
            dataKey="muscleMassPercentage"
            stroke="#52c41a"
            name="骨格筋率 (%)"
            strokeWidth={2}
            dot={{ r: 4 }}
          />
        </LineChart>
      </ResponsiveContainer>
    </Card>
  );
};

export default BodyDataChart;
