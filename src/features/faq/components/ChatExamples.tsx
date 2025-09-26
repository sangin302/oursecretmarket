// features/faq/components/ChatExamples.tsx
import React, { memo } from 'react';

interface Props {
  examples: readonly string[];
  onSelect: (q: string) => void;
}

const ChatExamples: React.FC<Props> = ({ examples, onSelect }) => {
  if (!examples?.length) return null;
  return (
    <div className="border-b border-gray-200 bg-white p-4">
      <div className="text-sm font-semibold text-gray-700 mb-3">💬 자주 묻는 질문</div>
      <div className="grid grid-cols-2 gap-2">
        {examples.slice(0, 6).map((ex) => (
          <button
            key={ex}
            type="button"
            onClick={() => onSelect(ex)}
            className="text-left text-xs bg-gray-50 hover:bg-brand-main-50 border border-gray-200 hover:border-brand-main-300 px-2 py-1.5 rounded-lg transition-all duration-200 hover:shadow-sm truncate"
          >
            {ex}
          </button>
        ))}
      </div>
    </div>
  );
};

export default memo(ChatExamples);
