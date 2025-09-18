import React from 'react';

type InputSize = 'sm' | 'md' | 'lg' | 'xlg';

type InputTextProps = {
  id: string;
  type?: string;
  label?: string;
  showLabel?: boolean;
  size?: InputSize;
  value: string;
  onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => void;
  placeholder?: string;
  disabled?: boolean;
  inputMode?: string;
  required?: boolean;
  className?: string;
};

const baseInputStyles =
  'border border-gray-300 focus:outline-none focus:ring-2 focus:ring-green-500 resize-none';
const inputSizes = {
  sm: 'text-sm w-48 py-1 px-3',
  md: 'text-sm w-64 py-2 px-3 min-h-[6rem]',
  lg: 'text-sm w-full py-2 px-3',
  xlg: 'text-sm w-full py-2 px-3 h-[20rem]',
};
const inputBorderRadius = 'rounded-full';
const textareaBorderRadius = 'rounded-lg';

const InputText: React.FC<InputTextProps> = ({
  id,
  type = 'text',
  label = '',
  showLabel = true,
  size = 'md',
  value,
  onChange,
  placeholder = '',
  disabled = false,
  inputMode = '',
  required = false,
  className = '',
}) => {
  // password면 반드시 input으로 렌더 (textarea 금지)
  const renderTextarea = type !== 'password' && (size === 'md' || size === 'xlg');

  return (
    <div className="flex flex-col">
      {showLabel && label && (
        <label htmlFor={id} className="mb-1 select-none font-semibold text-gray-700">
          {label}
        </label>
      )}

      {renderTextarea ? (
        <textarea
          id={id}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          inputMode={inputMode as any}
          required={required}
          className={`${baseInputStyles} ${textareaBorderRadius} ${inputSizes[size]} ${className}`}
          rows={size === 'md' ? 4 : 6}
          spellCheck={false}
        />
      ) : (
        <input
          id={id}
          type={type}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          inputMode={inputMode as any}
          required={required}
          autoComplete={type === 'password' ? 'current-password' : undefined}
          className={`${baseInputStyles} ${inputBorderRadius} ${inputSizes[size]} ${className} ${
            type === 'password' ? 'font-mono tracking-wider' : ''
          }`}
        />
      )}
    </div>
  );
};

export default InputText;
