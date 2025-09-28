// src/components/atoms/Avatar.tsx
import React from 'react';
import { avatarInitial } from '../../shared/utils/commentUtils';

interface AvatarProps {
  nickname?: string;
  size?: 'sm' | 'md' | 'lg';
  className?: string;
}

const Avatar: React.FC<AvatarProps> = ({ nickname, size = 'md', className = '' }) => {
  const sizeClasses = {
    sm: 'h-6 w-6 text-xs',
    md: 'h-8 w-8 text-sm',
    lg: 'h-10 w-10 text-base',
  };

  return (
    <div
      className={`grid shrink-0 place-items-center rounded-full bg-emerald-50 font-bold text-emerald-700 ${sizeClasses[size]} ${className}`}
    >
      {avatarInitial(nickname)}
    </div>
  );
};

export default Avatar;
