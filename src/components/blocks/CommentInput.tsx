// src/components/blocks/CommentInput.tsx
import React, { useState } from 'react';
import ActionButton from '../atoms/ActionButton';

interface CommentInputProps {
  onSubmit: (content: string) => void;
  placeholder?: string;
  buttonText?: string;
  size?: 'sm' | 'md';
}

const CommentInput: React.FC<CommentInputProps> = ({
  onSubmit,
  placeholder = '댓글을 입력하세요',
  buttonText = '등록',
  size = 'md'
}) => {
  const [content, setContent] = useState('');

  const handleSubmit = () => {
    const trimmed = content.trim();
    if (trimmed) {
      onSubmit(trimmed);
      setContent('');
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSubmit();
    }
  };

  const inputClasses = size === 'sm' 
    ? 'px-3 py-2 text-sm' 
    : 'px-4 py-2';

  return (
    <div className="flex items-center gap-2">
      <input
        value={content}
        onChange={(e) => setContent(e.target.value)}
        onKeyDown={handleKeyDown}
        placeholder={placeholder}
        className={`flex-1 rounded-full border border-border outline-none focus:ring-2 focus:ring-emerald-300 ${inputClasses}`}
      />
      <ActionButton 
        onClick={handleSubmit} 
        disabled={!content.trim()}
      >
        {buttonText}
      </ActionButton>
    </div>
  );
};

export default CommentInput;