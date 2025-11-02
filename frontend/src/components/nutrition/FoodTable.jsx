import React, { useState } from 'react';
import { Table, Button, Space, Popconfirm, Input } from 'antd';
import { EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import './FoodTable.css';

/**
 * 食品テーブルコンポーネント
 */
const FoodTable = ({ foods, loading, onEdit, onDelete }) => {
  const [searchText, setSearchText] = useState('');

  // 検索フィルター
  const filteredFoods = foods.filter(food =>
    food.name.toLowerCase().includes(searchText.toLowerCase())
  );

  const columns = [
    {
      title: '食品名',
      dataIndex: 'name',
      key: 'name',
      sorter: (a, b) => a.name.localeCompare(b.name),
      width: '30%'
    },
    {
      title: 'カロリー (kcal/100g)',
      dataIndex: 'caloriesPer100g',
      key: 'caloriesPer100g',
      align: 'right',
      sorter: (a, b) => a.caloriesPer100g - b.caloriesPer100g,
      render: (value) => Math.round(value)
    },
    {
      title: 'タンパク質 (g/100g)',
      dataIndex: 'proteinPer100g',
      key: 'proteinPer100g',
      align: 'right',
      sorter: (a, b) => a.proteinPer100g - b.proteinPer100g,
      render: (value) => value.toFixed(1)
    },
    {
      title: '脂質 (g/100g)',
      dataIndex: 'fatPer100g',
      key: 'fatPer100g',
      align: 'right',
      sorter: (a, b) => a.fatPer100g - b.fatPer100g,
      render: (value) => value.toFixed(1)
    },
    {
      title: '炭水化物 (g/100g)',
      dataIndex: 'carbohydratesPer100g',
      key: 'carbohydratesPer100g',
      align: 'right',
      sorter: (a, b) => a.carbohydratesPer100g - b.carbohydratesPer100g,
      render: (value) => value.toFixed(1)
    },
    {
      title: '操作',
      key: 'action',
      align: 'center',
      width: '150px',
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => onEdit && onEdit(record)}
          >
            編集
          </Button>
          <Popconfirm
            title="この食品を削除しますか?"
            description="この操作は取り消せません。"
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
        </Space>
      )
    }
  ];

  return (
    <div className="food-table-container">
      <div className="table-toolbar">
        <Input
          placeholder="食品名で検索..."
          prefix={<SearchOutlined />}
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
          allowClear
          style={{ width: 300 }}
        />
        <span className="food-count">
          {filteredFoods.length} / {foods.length} 件
        </span>
      </div>

      <Table
        columns={columns}
        dataSource={filteredFoods}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 20,
          showSizeChanger: true,
          showTotal: (total) => `合計 ${total} 件`,
          pageSizeOptions: ['10', '20', '50', '100']
        }}
        scroll={{ x: 800 }}
      />
    </div>
  );
};

export default FoodTable;
