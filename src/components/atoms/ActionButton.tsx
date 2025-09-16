// src/components/atoms/ActionButton.tsx
import React from 'react';
import clsx from 'clsx';

interface ActionButtonProps {
  onClick: () => void;
  children: React.ReactNode;
  variant?: 'primary' | 'secondary' | 'ghost';
  size?: 'xs' | 'sm' | 'md';
  disabled?: boolean;
  className?: string;
}

const ActionButton: React.FC<ActionButtonProps> = ({
  onClick,
  children,
  variant = 'primary',
  size = 'sm',
  disabled = false,
  className = '',
}) => {
  const variantClasses = {
    primary: disabled
      ? 'cursor-not-allowed bg-gray-300 text-white'
      : 'bg-emerald-500 text-white hover:brightness-95',
    secondary: 'bg-gray-200 text-gray-700 hover:bg-gray-300',
    ghost: 'text-emerald-600 hover:bg-emerald-50',
  };

  const sizeClasses = {
    xs: 'px-2 py-1 text-xs',
    sm: 'px-3 py-1.5 text-xs font-extrabold',
    md: 'px-4 py-2 text-sm',
  };

  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={clsx(
        'rounded-full shadow transition-all',
        variantClasses[variant],
        sizeClasses[size],
        className,
      )}
    >
      {children}
    </button>
  );
};

export default ActionButton;
