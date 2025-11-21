// src/components/layout/DynamicBackgroundLayout.tsx
import React from 'react';
import { Outlet } from 'react-router-dom';
import BackgroundLayout from './BackgroundLayout';

interface DynamicBackgroundLayoutProps {
  children?: React.ReactNode;
}

export const DynamicBackgroundLayout: React.FC<DynamicBackgroundLayoutProps> = ({ children }) => {
  return <BackgroundLayout>{children || <Outlet />}</BackgroundLayout>;
};

export default DynamicBackgroundLayout;
