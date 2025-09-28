// src/components/blocks/ConfirmModal.tsx
import React, { useEffect, useRef, useId } from 'react';
import { createPortal } from 'react-dom';
import { Button } from '../atoms/Button';

type Variant = 'success' | 'info' | 'warning' | 'danger';

type ConfirmModalProps = {
  open: boolean;
  // 상단 색 바(헤더)에 들어갈 라벨. 예: '알림'
  title?: string;
  // 본문 큰 제목(질문)
  heading: string;
  // 본문 보조 설명
  description?: string;
  // 확인 버튼 텍스트 (기본: '확인')
  confirmText?: string;
  // 취소 버튼 텍스트 (기본: '취소')
  cancelText?: string;
  onCancel?: () => void;
  // 닫기(취소) 핸들러
  onConfirm?: () => void;
  // 헤더/버튼 컬러 테마
  variant?: Variant;
  // 배경 클릭 시 닫기 (기본 true)
  dismissOnBackdrop?: boolean;
  // 추가 className (패널)
  className?: string;
};

const VARIANT: Record<
  Variant,
  {
    header: string; // 상단 헤더 바
    border: string; // 패널 보더
    confirm: string; // 확인 버튼 배경/호버
    ring: string; // 확인 버튼 링색
  }
> = {
  success: {
    header: 'bg-emerald-600',
    border: 'border-emerald-500',
    confirm: 'bg-emerald-600 hover:bg-emerald-700',
    ring: 'focus-visible:ring-emerald-300',
  },
  info: {
    header: 'bg-sky-600',
    border: 'border-sky-500',
    confirm: 'bg-sky-600 hover:bg-sky-700',
    ring: 'focus-visible:ring-sky-300',
  },
  warning: {
    header: 'bg-amber-600',
    border: 'border-amber-500',
    confirm: 'bg-amber-600 hover:bg-amber-700',
    ring: 'focus-visible:ring-amber-300',
  },
  danger: {
    header: 'bg-rose-600',
    border: 'border-rose-500',
    confirm: 'bg-rose-600 hover:bg-rose-700',
    ring: 'focus-visible:ring-rose-300',
  },
};

export const ConfirmModal: React.FC<ConfirmModalProps> = ({
  open,
  title = '알림',
  heading,
  description,
  confirmText = '확인',
  cancelText = '취소',
  onCancel,
  onConfirm,
  variant = 'success',
  dismissOnBackdrop = true,
  className,
}) => {
  const panelRef = useRef<HTMLDivElement>(null);
  const labelId = useId();
  const descId = useId();

  // ESC/Enter 키
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onCancel?.();
      if (e.key === 'Enter') onConfirm?.();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onCancel, onConfirm]);

  // body 스크롤 잠금
  useEffect(() => {
    if (!open) return;
    const prev = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = prev;
    };
  }, [open]);

  if (!open) return null;

  const theme = VARIANT[variant];

  const content = (
    <div className="fixed inset-0 z-50">
      {/* Backdrop */}
      <div
        className="absolute inset-0 bg-black/40"
        onClick={() => dismissOnBackdrop && onCancel?.()}
        aria-hidden
      />

      {/* Panel */}
      <div className="absolute inset-0 flex items-center justify-center p-4">
        <div
          ref={panelRef}
          role="dialog"
          aria-modal="true"
          aria-labelledby={labelId}
          aria-describedby={description ? descId : undefined}
          className={[
            'w-full max-w-md overflow-hidden rounded-2xl border bg-white shadow-xl',
            theme.border,
            className || '',
          ].join(' ')}
        >
          {/* Header */}
          <div
            className={['px-4 py-4 text-base font-semibold text-white', theme.header].join(' ')}
            id={labelId}
          >
            {title}
          </div>

          {/* Body */}
          <div className="px-5 py-5">
            <h3 className="text-base font-semibold text-neutral-900 md:text-lg">{heading}</h3>
            {description && (
              <p id={descId} className="mt-1.5 text-sm text-neutral-500">
                {description}
              </p>
            )}
          </div>

          {/* Divider */}
          <div className="h-px bg-gray-100" />

          {/* Footer */}
          <div className="flex items-center justify-center gap-2 bg-gray-50 px-5 py-4">
            <Button
              autoFocus
              type="button"
              onClick={onConfirm}
              className={[
                'h-10 rounded-full px-5 text-sm font-semibold text-white',
                theme.confirm,
                // variant별 ring 색상
                'focus:outline-none focus-visible:ring-2 focus-visible:ring-offset-2',
                theme.ring,
              ].join(' ')}
            >
              {confirmText}
            </Button>

            {onCancel && (
              <Button
                type="button"
                onClick={onCancel}
                className={[
                  'h-10 rounded-full px-5 text-sm font-semibold',
                  'bg-gray-200 text-gray-700 hover:bg-gray-300',
                  'focus:outline-none focus-visible:ring-2 focus-visible:ring-gray-300 focus-visible:ring-offset-2',
                ].join(' ')}
              >
                {cancelText}
              </Button>
            )}
          </div>
        </div>
      </div>
    </div>
  );

  // 포털 렌더(없으면 현재 트리에 바로)
  const root = typeof document !== 'undefined' ? document.body : null;
  return root ? createPortal(content, root) : content;
};
