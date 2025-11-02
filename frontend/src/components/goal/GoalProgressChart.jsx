import React from 'react';
import { Card, Empty, Spin } from 'antd';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, ReferenceLine } from 'recharts';
import dayjs from 'dayjs';
import './GoalProgressChart.css';

/**
 * 目標達成度グラフコンポーネント
 */
const GoalProgressChart = ({ measurements, goal, loading }) => {
  if (loading) {
    return (
      <Card title="目標達成度グラフ" className="goal-progress-chart-card">
        <div className="chart-loading">
          <Spin />
        </div>
      </Card>
    );
  }

  if (!measurements || measurements.length === 0 || !goal) {
    return (
      <Card title="目標達成度グラフ" className="goal-progress-chart-card">
        <Empty description="データがありません" />
      </Card>
    );
  }

  // データを日付順にソート（古い順）
  const sortedData = [...measurements]
    .filter(m => {
      const measuredDate = dayjs(m.measuredDate);
      const startDate = dayjs(goal.startDate);
      return measuredDate.isAfter(startDate) || measuredDate.isSame(startDate);
    })
    .sort((a, b) => dayjs(a.measuredDate).unix() - dayjs(b.measuredDate).unix())
    .map(m => ({
      date: dayjs(m.measuredDate).format('MM/DD'),
      weight: m.weight,
      bodyFat: m.bodyFatPercentage
    }));

  return (
    <Card title="目標達成度グラフ" className="goal-progress-chart-card">
      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={sortedData} margin={{ top: 5, right: 30, left: 0, bottom: 5 }}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="date" />
          <YAxis />
          <Tooltip />
          <Legend />

          {/* 目標体重のライン */}
          {goal.targetWeight && (
            <ReferenceLine
              y={goal.targetWeight}
              label="目標体重"
              stroke="#ff4d4f"
              strokeDasharray="5 5"
            />
          )}

          {/* 体重のライン */}
          <Line
            type="monotone"
            dataKey="weight"
            stroke="#1890ff"
            name="体重 (kg)"
            strokeWidth={2}
            dot={{ r: 4 }}
          />

          {/* 体脂肪率のライン */}
          {goal.targetBodyFatPercentage && (
            <>
              <ReferenceLine
                y={goal.targetBodyFatPercentage}
                label="目標体脂肪率"
                stroke="#faad14"
                strokeDasharray="5 5"
              />
              <Line
                type="monotone"
                dataKey="bodyFat"
                stroke="#faad14"
                name="体脂肪率 (%)"
                strokeWidth={2}
                dot={{ r: 4 }}
              />
            </>
          )}
        </LineChart>
      </ResponsiveContainer>
    </Card>
  );
};

export default GoalProgressChart;
