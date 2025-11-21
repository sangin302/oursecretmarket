// src/components/blocks/CommentEditor.tsx
import React, { useState } from 'react';
import ActionButton from '../atoms/ActionButton';

interface CommentEditorProps {
  initialContent: string;
  onSave: (content: string) => void;
  onCancel: () => void;
  placeholder?: string;
  rows?: number;
}

const CommentEditor: React.FC<CommentEditorProps> = ({
  initialContent,
  onSave,
  onCancel,
  placeholder = '내용을 입력하세요',
  rows = 3,
}) => {
  const [content, setContent] = useState(initialContent);

  const handleSave = () => {
    const trimmed = content.trim();
    if (trimmed) {
      onSave(trimmed);
    }
  };

  return (
    <div className="mt-1">
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        placeholder={placeholder}
        rows={rows}
        className="w-full rounded-lg border p-2 text-sm outline-none focus:ring-2 focus:ring-emerald-300"
      />
      <div className="mt-2 flex items-center gap-2">
        <ActionButton onClick={handleSave} variant="primary">
          저장
        </ActionButton>
        <ActionButton onClick={onCancel} variant="secondary">
          취소
        </ActionButton>
      </div>
    </div>
  );
};

export default CommentEditor;
