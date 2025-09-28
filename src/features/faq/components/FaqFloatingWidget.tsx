// features/faq/components/FaqFloatingWidget.tsx
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useFaqChatStore } from '../stores/useFaqChatStore';
import { getCannedAnswer, getExampleQuestions } from '../services/faqUtils';
import { askFaq } from '../services/faqApi';
import type { ChatMessage } from '../types/chat';
import ChatExamples from './ChatExamples';
import ChatMessageItem from './ChatMessage';
import FaqIcon from '../../../assets/faq.png';
import { X } from 'lucide-react';

// 깔끔한 버튼 스타일
const MAIN_BTN_CLASS =
  'flex items-center justify-center w-16 h-16 bg-white shadow-lg rounded-full hover:bg-brand-point-400 transition-colors duration-200';

const FaqFloatingWidget: React.FC = () => {
  const { isOpen, toggle, push, messages, isLoading, setLoading } = useFaqChatStore();
  const [input, setInput] = useState('');
  const scrollRef = useRef<HTMLDivElement>(null);

  const examples = useMemo(() => getExampleQuestions(6), []);

  const scrollToBottom = useCallback(() => {
    const el = scrollRef.current;
    if (el) el.scrollTop = el.scrollHeight;
  }, []);
  useEffect(scrollToBottom, [messages, scrollToBottom]);

  const pushMsg = useCallback(
    (role: 'user' | 'assistant', text: string) => {
      const m: ChatMessage = { id: `${role}_${Date.now()}`, role, text };
      push(m);
    },
    [push],
  );

  const handleSend = useCallback(
    async (forced?: string) => {
      const q = (forced ?? input).trim();
      if (!q || isLoading) return;

      pushMsg('user', q);
      setLoading(true);
      setInput('');

      try {
        // 1) 고정 FAQ 우선
        const canned = getCannedAnswer(q);
        if (canned) {
          pushMsg('assistant', canned);
          return;
        }
        // 2) 서버 호출
        const r = await askFaq(q);
        if (r.code === 'CHATBOT_RESPONSE_SUCCESS' && r.data?.answer) {
          pushMsg('assistant', r.data.answer);
        } else {
          pushMsg(
            'assistant',
            r.message || '답변 생성에 실패했습니다. 잠시 후 다시 시도해 주세요.',
          );
        }
      } catch {
        pushMsg('assistant', '네트워크 오류가 발생했습니다. 인터넷 연결을 확인해 주세요.');
      } finally {
        setLoading(false);
      }
    },
    [input, isLoading, setLoading, pushMsg],
  );

  const handleSelectExample = useCallback(
    (q: string) => {
      if (isLoading) return;
      setInput(q);
      void handleSend(q); // 상태 반영 기다리지 않고 즉시 전송
    },
    [isLoading, handleSend],
  );

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') useFaqChatStore.getState().toggle();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  return (
    // 버튼 위치 고정 (이 컨테이너 자체는 항상 같은 자리에 유지)
    <div className="fixed bottom-10 right-10 z-[9999]">
      {/* Floating Button (항상 같은 자리) */}
      <button
        onClick={toggle}
        className={MAIN_BTN_CLASS}
        aria-label={isOpen ? 'FAQ 닫기' : 'FAQ 열기'}
        title={isOpen ? 'FAQ 닫기' : 'FAQ 열기'}
      >
        <img src={FaqIcon} alt="FAQ Icon" className="h-16 w-16" />
      </button>

      {/* Chat Window - 버튼 기준 위쪽에 뜨도록 절대 배치 */}
      {isOpen && (
        <div
          className="absolute bottom-20 right-0 flex h-[600px] w-96 flex-col rounded-xl border border-gray-200 bg-white shadow-xl"
          role="dialog"
          aria-modal
        >
          {/* 헤더: 가운데 제목 + 우측 닫기(X) 버튼 */}
          <div className="relative rounded-t-xl bg-brand-main-500 px-4 py-3">
            <h3 className="text-center font-semibold text-white">우비장 FAQ</h3>
            <button
              onClick={toggle}
              aria-label="닫기"
              title="닫기"
              className="absolute right-2 top-1.5 inline-flex h-8 w-8 items-center justify-center rounded-full text-white hover:bg-white/15 focus:outline-none focus:ring-2 focus:ring-white/40"
            >
              {/* X 아이콘 (SVG) */}
              <X />
            </button>
          </div>

          <ChatExamples examples={examples} onSelect={handleSelectExample} />

          <div ref={scrollRef} className="flex-1 space-y-3 overflow-y-auto p-4" aria-live="polite">
            {messages.map((m) => (
              <ChatMessageItem key={m.id} message={m} />
            ))}
            {isLoading && (
              <div className="flex items-center space-x-2 text-gray-500">
                <div className="h-2 w-2 animate-pulse rounded-full bg-brand-main-400"></div>
                <div
                  className="h-2 w-2 animate-pulse rounded-full bg-brand-main-400"
                  style={{ animationDelay: '0.2s' }}
                ></div>
                <div
                  className="h-2 w-2 animate-pulse rounded-full bg-brand-main-400"
                  style={{ animationDelay: '0.4s' }}
                ></div>
                <span className="text-sm">답변 생성 중...</span>
              </div>
            )}
          </div>

          <div className="border-t border-gray-200 p-4">
            <div className="flex items-center gap-2">
              <input
                id="faq-input"
                type="text"
                value={input}
                onChange={(e) => setInput(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && handleSend()}
                placeholder="질문을 입력하세요"
                disabled={isLoading}
                aria-label="질문 입력"
                className="h-10 flex-1 rounded-lg border border-gray-300 px-3 placeholder:text-gray-300 focus:border-brand-main-500 focus:outline-none focus:ring-2 focus:ring-brand-main-500/20"
              />
              <button
                onClick={() => handleSend()}
                disabled={isLoading || !input.trim()}
                className="h-10 rounded-lg bg-brand-main-500 px-4 text-white transition-colors hover:bg-brand-main-400 disabled:cursor-not-allowed disabled:opacity-50"
              >
                전송
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default FaqFloatingWidget;
