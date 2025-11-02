import { Modal } from 'antd';
import { ExclamationCircleOutlined } from '@ant-design/icons';

const { confirm } = Modal;

/**
 * 確認ダイアログコンポーネント
 */
const ConfirmDialog = {
  /**
   * 削除確認ダイアログを表示
   */
  delete: ({ title = '削除確認', content = 'この項目を削除してもよろしいですか？', onOk, onCancel }) => {
    return confirm({
      title,
      icon: <ExclamationCircleOutlined />,
      content,
      okText: '削除',
      okType: 'danger',
      cancelText: 'キャンセル',
      onOk,
      onCancel
    });
  },

  /**
   * 汎用確認ダイアログを表示
   */
  show: ({ title, content, okText = 'OK', cancelText = 'キャンセル', onOk, onCancel }) => {
    return confirm({
      title,
      icon: <ExclamationCircleOutlined />,
      content,
      okText,
      cancelText,
      onOk,
      onCancel
    });
  }
};

export default ConfirmDialog;
