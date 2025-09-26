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
      <div className="mb-3 text-sm font-semibold text-gray-700">💬 자주 묻는 질문</div>
      <div className="grid grid-cols-2 gap-2">
        {examples.slice(0, 6).map((ex) => (
          <button
            key={ex}
            type="button"
            onClick={() => onSelect(ex)}
            className="hover:bg-brand-main-50 hover:border-brand-main-300 truncate rounded-lg border border-gray-200 bg-gray-50 px-2 py-1.5 text-left text-xs transition-all duration-200 hover:shadow-sm"
          >
            {ex}
          </button>
        ))}
      </div>
    </div>
  );
};

export default memo(ChatExamples);
