import React from 'react';

type InputSize = 'sm' | 'md' | 'lg' | 'xlg';

type InputTextProps = {
  label?: string; // 추가: 라벨 텍스트
  showLabel?: boolean; // 추가: 라벨 보임 여부 (기본 true)
  size?: InputSize;
  value: string;
  onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => void;
  placeholder?: string;
  disabled?: boolean;
  inputMode?: string;
  className?: string;
};

const baseInputStyles =
  'border border-gray-300 focus:outline-none focus:ring-2 focus:ring-green-500 resize-none';

const inputSizes = {
  sm: 'text-sm w-48 py-1 px-3',
  md: 'text-sm w-64 py-2 px-3 min-h-[6rem]', // 최소 높이 지정
  lg: 'text-sm w-full py-2 px-3',
  xlg: 'text-sm w-full py-2 px-3 h-[20rem]',
};

const inputBorderRadius = 'rounded-full'; // input 위한 타원형
const textareaBorderRadius = 'rounded-lg';

const InputText: React.FC<InputTextProps> = ({
  label = '',
  showLabel = true,
  size = 'md',
  value,
  onChange,
  placeholder = '',
  disabled = false,
  inputMode = '',
  className = '',
}) => {
  return (
    <div className="flex flex-col">
      {showLabel && label && (
        <label className="mb-1 select-none font-semibold text-gray-700">{label}</label>
      )}
      {size === 'md' || size === 'xlg' ? (
        <textarea
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          inputMode={inputMode as any}
          className={`${baseInputStyles} ${textareaBorderRadius} ${inputSizes[size]} ${className}`}
          rows={size === 'md' ? 4 : 6}
        />
      ) : (
        <input
          type="text"
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          inputMode={inputMode as any}
          className={`${baseInputStyles} ${inputBorderRadius} ${inputSizes[size]} ${className}`}
        />
      )}
    </div>
  );
};

export default InputText;
