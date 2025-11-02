import React from 'react';
import { Card, Table, Button, Popconfirm, Tag } from 'antd';
import { DeleteOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import './BodyDataHistory.css';

/**
 * 身体データ履歴コンポーネント
 */
const BodyDataHistory = ({ measurements, loading, onDelete }) => {
  // BMIステータス判定
  const getBmiStatus = (bmi) => {
    if (!bmi) return { text: '-', color: 'default' };
    if (bmi < 18.5) return { text: '低体重', color: 'orange' };
    if (bmi < 25) return { text: '普通', color: 'green' };
    if (bmi < 30) return { text: '肥満(1度)', color: 'red' };
    return { text: '肥満(2度以上)', color: 'red' };
  };

  const columns = [
    {
      title: '測定日',
      dataIndex: 'measuredDate',
      key: 'measuredDate',
      sorter: (a, b) => dayjs(a.measuredDate).unix() - dayjs(b.measuredDate).unix(),
      defaultSortOrder: 'descend',
      render: (date) => dayjs(date).format('YYYY/MM/DD'),
      width: '12%'
    },
    {
      title: '身長 (cm)',
      dataIndex: 'height',
      key: 'height',
      align: 'right',
      render: (value) => value.toFixed(1),
      width: '12%'
    },
    {
      title: '体重 (kg)',
      dataIndex: 'weight',
      key: 'weight',
      align: 'right',
      render: (value) => value.toFixed(1),
      width: '12%'
    },
    {
      title: 'BMI',
      dataIndex: 'bmi',
      key: 'bmi',
      align: 'right',
      render: (value) => {
        if (!value) return '-';
        const status = getBmiStatus(value);
        return (
          <div>
            <div>{value.toFixed(1)}</div>
            <Tag color={status.color} style={{ marginTop: 4 }}>
              {status.text}
            </Tag>
          </div>
        );
      },
      width: '16%'
    },
    {
      title: '体脂肪率 (%)',
      dataIndex: 'bodyFatPercentage',
      key: 'bodyFatPercentage',
      align: 'right',
      render: (value) => value ? value.toFixed(1) : '-',
      width: '14%'
    },
    {
      title: '骨格筋率 (%)',
      dataIndex: 'muscleMassPercentage',
      key: 'muscleMassPercentage',
      align: 'right',
      render: (value) => value ? value.toFixed(1) : '-',
      width: '14%'
    },
    {
      title: '操作',
      key: 'action',
      align: 'center',
      width: '16%',
      render: (_, record) => (
        <Popconfirm
          title="このデータを削除しますか?"
          onConfirm={() => onDelete && onDelete(record.id)}
          okText="削除"
          cancelText="キャンセル"
          okButtonProps={{ danger: true }}
        >
          <Button
            type="link"
            danger
            icon={<DeleteOutlined />}
          >
            削除
          </Button>
        </Popconfirm>
      )
    }
  ];

  return (
    <Card title="測定履歴" className="body-data-history-card">
      <Table
        columns={columns}
        dataSource={measurements}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `合計 ${total} 件`,
          pageSizeOptions: ['5', '10', '20', '50']
        }}
        scroll={{ x: 800 }}
      />
    </Card>
  );
};

export default BodyDataHistory;
