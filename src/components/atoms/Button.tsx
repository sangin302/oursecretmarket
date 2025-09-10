import React from 'react';
import clsx from 'clsx';

type Props = React.ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: 'primary' | 'ghost';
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
        'h-9 px-4 text-sm font-semibold transition-colors',
        rounded === 'full' ? 'rounded-full' : 'rounded-md',
        variant === 'primary' && 'bg-[#4CAC67] text-white hover:brightness-95 active:brightness-90',
        variant === 'ghost' && 'bg-transparent text-gray-700 hover:bg-black/5 active:bg-black/10',
        size === 'xs' && 'px-2 py-1 text-xs',
        size === 'sm' && 'px-3 py-1.5 text-sm',
        size === 'md' && 'px-4 py-2 text-sm',
        size === 'lg' && 'px-6 py-3 text-base',
        className,
      )}
      {...rest}
    >
      {children}
    </button>
  );
};
