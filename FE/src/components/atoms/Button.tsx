import React from 'react';
import clsx from 'clsx';

type Props = React.ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: 'primary' | 'ghost' | 'error';
  rounded?: 'full' | 'md';
  size?: 'xs' | 'sm' | 'md' | 'lg';
};

export const Button: React.FC<Props> = ({
  className,
  children,
  variant = 'primary',
  rounded = 'full',
  size = 'md',
  ...rest
}) => {
  return (
    <button
      className={clsx(
        'flex h-9 items-center justify-center px-4 text-sm font-semibold transition-colors',
        rounded === 'full' ? 'rounded-full' : 'rounded-md',
        variant === 'primary' && 'bg-[#4CAC67] text-white hover:brightness-95 active:brightness-90',
        variant === 'ghost' && 'bg-gray-100 text-gray-700 hover:bg-gray-200 active:bg-gray-300',
        variant === 'error' && 'bg-error-600 text-white hover:brightness-95 active:brightness-90',
        size === 'xs' && 'px-2 py-1 text-sm',
        size === 'sm' && 'px-3 py-1.5 text-base',
        size === 'md' && 'px-4 py-2 text-lg',
        size === 'lg' && 'px-6 py-3 text-xl',
        className,
      )}
      {...rest}
    >
      {children}
    </button>
  );
};
