import React from 'react';
import { DatePicker as AntDatePicker } from 'antd';
import dayjs from 'dayjs';
import 'dayjs/locale/ja';

dayjs.locale('ja');

/**
 * 日付ピッカーコンポーネント
 */
const DatePicker = ({ value, onChange, format = 'YYYY-MM-DD', ...props }) => {
  const handleChange = (date, dateString) => {
    if (onChange) {
      onChange(date ? date.format(format) : null, dateString);
    }
  };

  const dateValue = value ? dayjs(value) : null;

  return (
    <AntDatePicker
      value={dateValue}
      onChange={handleChange}
      format={format}
      {...props}
    />
  );
};

export default DatePicker;
