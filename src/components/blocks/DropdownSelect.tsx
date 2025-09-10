// src/components/blocks/DropdownSelect.tsx
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { HiChevronDown } from 'react-icons/hi';
import clsx from 'clsx';

export type Option = { label: string; value: string };

type Props = {
  options: Option[];
  value?: string;
  defaultValue?: string;
  placeholder?: string;
  onChange?: (value: string) => void;
  className?: string;
  menuClassName?: string;
  disabled?: boolean;
};

export const DropdownSelect: React.FC<Props> = ({
  options,
  value,
  defaultValue,
  placeholder = '선택하세요',
  onChange,
  className,
  menuClassName,
  disabled = false,
}) => {
  const [open, setOpen] = useState(false);
  const isControlled = typeof value !== 'undefined';
  const [internal, setInternal] = useState(defaultValue);
  const selectedValue = isControlled ? value : internal;

  const selected = useMemo(
    () => options.find((o) => o.value === selectedValue),
    [options, selectedValue],
  );

  const [highlight, setHighlight] = useState(
    Math.max(
      0,
      options.findIndex((o) => o.value === selectedValue),
    ),
  );

  const wrapRef = useRef<HTMLDivElement>(null);
  const btnRef = useRef<HTMLButtonElement>(null);
  const listRef = useRef<HTMLUListElement>(null);

  // 🔸 메뉴 폭을 버튼 폭과 동기화
  const [menuWidth, setMenuWidth] = useState<number | undefined>(undefined);
  const syncWidth = () => {
    if (btnRef.current) setMenuWidth(btnRef.current.offsetWidth);
  };
  useEffect(syncWidth, []); // 최초 1회
  useEffect(() => {
    // 열릴 때도 동기화
    if (open) syncWidth();
  }, [open]);
  useEffect(() => {
    // 리사이즈 대응
    const onResize = () => syncWidth();
    window.addEventListener('resize', onResize);
    return () => window.removeEventListener('resize', onResize);
  }, []);

  // 바깥 클릭 닫기
  useEffect(() => {
    if (!open) return;
    const onDoc = (e: MouseEvent) => {
      if (!wrapRef.current?.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener('mousedown', onDoc);
    return () => document.removeEventListener('mousedown', onDoc);
  }, [open]);
  // 항목 선택 (useCallback으로 안정화)
  const select = useCallback(
    (v: string) => {
      if (!isControlled) setInternal(v);
      onChange?.(v);
      setOpen(false);
      btnRef.current?.focus();
    },
    [isControlled, onChange],
  );
  // 키보드 조작
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (!open) return;
      if (e.key === 'Escape') {
        setOpen(false);
        btnRef.current?.focus();
      }
      if (e.key === 'ArrowDown') {
        e.preventDefault();
        setHighlight((i) => Math.min(options.length - 1, i + 1));
      }
      if (e.key === 'ArrowUp') {
        e.preventDefault();
        setHighlight((i) => Math.max(0, i - 1));
      }
      if (e.key === 'Enter') {
        e.preventDefault();
        const opt = options[highlight];
        if (opt) select(opt.value);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, options, highlight, select]);

  return (
    <div ref={wrapRef} className={clsx('relative inline-block', className)}>
      {/* 트리거 버튼 (원하는 기본 폭은 여기서 결정) */}
      <button
        ref={btnRef}
        type="button"
        disabled={disabled}
        aria-haspopup="listbox"
        aria-expanded={open}
        onClick={() => setOpen((o) => !o)}
        className={clsx(
          'flex items-center justify-between gap-3',
          'w-56', // ← 기본 폭 (원하면 w-48 등으로 변경)
          'rounded-full border border-border px-4 py-2',
          'text-neutral-500 shadow-sm transition',
          'hover:shadow focus:outline-none focus:ring-2 focus:ring-emerald-300',
          disabled && 'pointer-events-none opacity-60',
        )}
      >
        <span className={clsx(!selected && 'text-neutral-400')}>
          {selected?.label ?? placeholder}
        </span>
        <HiChevronDown
          className={clsx('h-5 w-5 text-brand-main-400 transition-transform', open && 'rotate-180')}
          aria-hidden
        />
      </button>

      {/* 드롭다운 메뉴: 버튼 폭과 동일하게 */}
      {open && (
        <div
          className={clsx(
            'absolute left-0 z-50 mt-1',
            'rounded-xl border border-border bg-white shadow-[0_8px_24px_rgba(0,0,0,0.12)]',
            'overflow-hidden',
            menuClassName,
          )}
          style={{ width: menuWidth }} // ← 버튼의 offsetWidth 적용
        >
          <div className="border-b border-border px-4 py-2 text-sm text-neutral-400">
            {selected?.label ?? placeholder}
          </div>

          <ul ref={listRef} role="listbox" aria-label="카테고리 선택" className="py-1">
            {options.map((opt, idx) => {
              const active = idx === highlight;
              const selected = opt.value === selectedValue;
              return (
                <li key={opt.value}>
                  <button
                    role="option"
                    aria-selected={selected}
                    onMouseEnter={() => setHighlight(idx)}
                    onClick={() => select(opt.value)}
                    className={clsx(
                      'w-full px-4 py-2.5 text-left text-lg', // ← 항목은 항상 메뉴폭 100%
                      'transition-colors',
                      active ? 'bg-brand-point-500/40' : 'bg-white',
                      selected ? 'font-semibold text-neutral-900' : 'text-neutral-900',
                      'focus:bg-brand-point-500/50 focus:outline-none',
                    )}
                  >
                    {opt.label}
                  </button>
                </li>
              );
            })}
          </ul>
        </div>
      )}
    </div>
  );
};
