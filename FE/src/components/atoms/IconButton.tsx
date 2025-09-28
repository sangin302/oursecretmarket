// src/components/atoms/IconButton.tsx
import React from 'react';
import clsx from 'clsx';

interface IconButtonProps {
  onClick: () => void;
  children: React.ReactNode;
  variant?: 'edit' | 'delete' | 'default';
  size?: 'sm' | 'md';
  className?: string;
  'aria-label'?: string;
  title?: string;
}

const IconButton: React.FC<IconButtonProps> = ({
  onClick,
  children,
  variant = 'default',
  size = 'md',
  className = '',
  ...props
}) => {
  const variantClasses = {
    edit: 'text-emerald-600 hover:bg-emerald-50',
    delete: 'text-rose-600 hover:bg-rose-50',
    default: 'text-gray-600 hover:bg-gray-50',
  };

  const sizeClasses = {
    sm: 'p-1',
    md: 'p-1.5',
  };

  return (
    <button
      onClick={onClick}
      className={clsx(
        'rounded-full transition-colors',
        variantClasses[variant],
        sizeClasses[size],
        className,
      )}
      {...props}
    >
      {children}
    </button>
  );
};

export default IconButton;
