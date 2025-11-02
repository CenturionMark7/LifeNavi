import React from 'react';
import { DatePicker } from 'antd';
import dayjs from 'dayjs';
import 'dayjs/locale/ja';

dayjs.locale('ja');

/**
 * 月ピッカーコンポーネント
 */
const MonthPicker = ({ value, onChange, format = 'YYYY-MM', ...props }) => {
  const handleChange = (date, dateString) => {
    if (onChange) {
      onChange(date ? date.format(format) : null, dateString);
    }
  };

  const dateValue = value ? dayjs(value) : null;

  return (
    <DatePicker
      picker="month"
      value={dateValue}
      onChange={handleChange}
      format={format}
      {...props}
    />
  );
};

export default MonthPicker;
