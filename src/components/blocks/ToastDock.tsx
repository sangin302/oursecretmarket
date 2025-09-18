// src/components/blocks/ToastDock.tsx
import React from 'react';
import { ToastMessage } from './ToastMessage';

type Props = {
  open?: boolean;
  variant: 'success' | 'warning' | 'error' | 'hint';
  title?: string;
  message: string;
  offsetPx?: number; // Navbar 하단과 간격 (기본 8px)
  onClose?: () => void;
};

export const ToastDock: React.FC<Props> = ({
  open = true,
  variant,
  title,
  message,
  offsetPx = 8,
  onClose,
}) => {
  return (
    <div
      className="fixed left-1/2 z-[60] -translate-x-1/2"
      style={{ top: `calc(var(--navbar-h, 64px) + ${offsetPx}px)` }}
    >
      <ToastMessage
        open={open}
        variant={variant}
        title={title}
        message={message}
        onClose={onClose}
      />
    </div>
  );
};
