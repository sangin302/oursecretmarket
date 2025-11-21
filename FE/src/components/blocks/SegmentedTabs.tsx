// src/components/blocks/SegmentedTabs.tsx
import React from 'react';
import clsx from 'clsx';

type Size = 'sm' | 'md' | 'lg';

type Option<T extends string> = {
  value: T;
  label: React.ReactNode;
};

type SegmentedTabsProps<T extends string> = {
  value: T;
  onChange: (v: T) => void;
  options: Option<T>[];
  size?: Size; // py/글자 크기
  fullWidth?: boolean; // true면 각 탭이 flex-1
  className?: string;
};

const sizeClasses: Record<Size, string> = {
  sm: 'py-1 text-sm',
  md: 'py-2 text-base',
  lg: 'py-3 text-lg',
};

export function SegmentedTabs<T extends string>({
  value,
  onChange,
  options,
  size = 'md',
  fullWidth = true,
  className,
}: SegmentedTabsProps<T>) {
  return (
    <div className={clsx('flex border-b', className)} role="tablist" aria-orientation="horizontal">
      {options.map((opt) => {
        const active = opt.value === value;
        return (
          <button
            key={String(opt.value)}
            role="tab"
            aria-selected={active}
            onClick={() => onChange(opt.value)}
            className={clsx(
              'border-b-2 text-center transition',
              sizeClasses[size],
              fullWidth ? 'flex-1' : 'px-4',
              active
                ? 'border-green-600 font-semibold text-green-600'
                : 'border-transparent text-gray-500 hover:text-green-500',
            )}
          >
            {opt.label}
          </button>
        );
      })}
    </div>
  );
}

export default SegmentedTabs;
