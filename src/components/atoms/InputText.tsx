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
  errorMessage?: string;
  hintText?: string;
};

const baseInputStyles = 'border focus:outline-none focus:ring-2 resize-none';
const getInputBorderColor = (hasError: boolean) =>
  hasError ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-green-500';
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
  errorMessage = '',
  hintText = '',
}) => {
  // password면 반드시 input으로 렌더 (textarea 금지)
  const renderTextarea = type !== 'password' && (size === 'md' || size === 'xlg');
  const hasError = Boolean(errorMessage);

  return (
    <div className="flex flex-col">
      {showLabel && label && (
        <label htmlFor={id} className="mb-1 select-none font-semibold text-gray-700">
          {label}
          {required && <sup className="text-red-500">*</sup>}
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
          className={`${baseInputStyles} ${getInputBorderColor(hasError)} ${textareaBorderRadius} ${inputSizes[size]} ${className}`}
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
          className={`${baseInputStyles} ${getInputBorderColor(hasError)} ${inputBorderRadius} ${inputSizes[size]} ${className} ${
            type === 'password' ? 'font-mono tracking-wider' : ''
          }`}
        />
      )}

      {/* 에러 메시지 */}
      {errorMessage && <div className="mt-1 text-sm text-red-500">{errorMessage}</div>}

      {/* 힌트 텍스트 (에러가 없을 때만 표시) */}
      {!errorMessage && hintText && (
        <div className="mt-1 text-xs text-gray-500">{hintText}</div>
      )}
    </div>
  );
};

export default InputText;
