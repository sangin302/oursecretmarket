// features/faq/components/ChatMessage.tsx
import React, { memo } from 'react';
import type { ChatMessage as ChatMessageType } from '../../faq/types/chat';

// 마크다운 렌더링 함수
function renderMarkdown(text: string): { __html: string } {
  let html = text
    // HTML 이스케이프 먼저
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    // 마크다운 렌더링
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>') // **볼드**
    .replace(/\*(.*?)\*/g, '<em>$1</em>') // *이탤릭*
    .replace(/^### (.*$)/gm, '<h3 class="text-lg font-semibold mt-3 mb-2">$1</h3>') // ### 제목
    .replace(/^## (.*$)/gm, '<h2 class="text-xl font-bold mt-4 mb-2">$1</h2>') // ## 제목
    .replace(/^# (.*$)/gm, '<h1 class="text-2xl font-bold mt-4 mb-3">$1</h1>') // # 제목
    .replace(/^- (.*$)/gm, '<li class="ml-4">$1</li>') // - 리스트
    .replace(/(<li.*<\/li>)/gm, '<ul class="list-disc ml-4 mb-2">$1</ul>') // ul 래핑
    .replace(/\n\n/g, '</p><p class="mb-2">') // 단락 분리
    .replace(/\n/g, '<br/>'); // 줄바꿈

  // 맨 앞과 뒤에 p 태그 추가
  if (!html.startsWith('<')) {
    html = '<p class="mb-2">' + html;
  }
  if (!html.endsWith('>')) {
    html = html + '</p>';
  }

  return { __html: html };
}

interface Props {
  message: ChatMessageType;
}

const ChatMessage: React.FC<Props> = ({ message }) => {
  const isUser = message.role === 'user';
  if (isUser) {
    return (
      <div className="mb-2 flex justify-end">
        <div className="max-w-[75%] rounded-lg bg-brand-main-400 px-4 py-2 text-white">
          {message.text}
        </div>
      </div>
    );
  }
  return (
    <div className="mb-2 flex justify-start">
      <div className="max-w-[75%] rounded-lg bg-gray-200 px-4 py-2">
        <div
          className="prose prose-sm max-w-none text-gray-800"
          dangerouslySetInnerHTML={renderMarkdown(message.text)}
        />
      </div>
    </div>
  );
};

export default memo(ChatMessage);
