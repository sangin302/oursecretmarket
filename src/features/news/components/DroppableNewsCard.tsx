// src/features/news/components/DroppableNewsCard.tsx
import * as React from 'react';
import { useDrop } from 'react-dnd';
import { motion, AnimatePresence } from 'framer-motion';
import type { NewsArticle } from '../types/news.models';
import { NewsCard } from './NewsCard';
import { Card, CardContent } from '../../../components/blocks/Card';
import { ArrowDown, FileText, Plus } from 'lucide-react';
import { useRef } from 'react';

interface DroppableNewsCardProps {
  onArticleDrop: (article: NewsArticle | null) => void;
  droppedArticle?: NewsArticle | null;
  title?: string;
  description?: string;
  isMaxReached?: boolean;
}

export function DroppableNewsCard({
  onArticleDrop,
  droppedArticle,
  title = '즐겨찾기',
  description = '기사를 드래그해서 여기에 추가해보세요',
  isMaxReached = false,
}: DroppableNewsCardProps) {
  const [isJustDropped, setIsJustDropped] = React.useState(false);
  const panelRef = useRef<HTMLDivElement>(null);
  const [{ isOver, canDrop }, drop] = useDrop(
    () => ({
      accept: 'news-article',
      drop: (item: { article: NewsArticle; index?: number }) => {
        if (!isMaxReached) {
          onArticleDrop(item.article);
          setIsJustDropped(true);
          setTimeout(() => setIsJustDropped(false), 500);
        }
      },
      canDrop: () => !isMaxReached,
      collect: (monitor) => ({
        isOver: monitor.isOver(),
        canDrop: monitor.canDrop() && !isMaxReached,
      }),
    }),
    [isMaxReached, onArticleDrop],
  );
  drop(panelRef);

  const isActive = isOver && canDrop;

  if (droppedArticle) {
    return (
      <motion.div
        initial={{ scale: 0.95, opacity: 0 }}
        animate={{ scale: isJustDropped ? 1.03 : 1, opacity: 1 }}
        transition={{ duration: 0.25 }}
        className="relative"
      >
        <div className="mb-2 flex items-center justify-between">
          <h3 className="font-semibold text-gray-900">{title}</h3>
          <motion.div
            initial={{ scale: 0 }}
            animate={{ scale: 1 }}
            className="rounded-full bg-green-100 px-2 py-1 text-xs text-green-800"
          >
            추가됨
          </motion.div>
        </div>

        <NewsCard
          article={droppedArticle}
          variant="featured"
          onClick={() => console.log('드롭된 기사 클릭:', droppedArticle.title)}
        />

        <motion.button
          whileHover={{ scale: 1.1 }}
          whileTap={{ scale: 0.9 }}
          onClick={() => onArticleDrop(null)}
          className="absolute right-2 top-8 flex h-6 w-6 items-center justify-center rounded-full bg-red-500 text-xs text-white shadow-lg transition-colors hover:bg-red-600"
          title="기사 제거"
        >
          ×
        </motion.button>
      </motion.div>
    );
  }

  return (
    <motion.div
      ref={panelRef}
      animate={{ scale: isActive ? 1.02 : 1, borderColor: isActive ? '#3B82F6' : '#E5E7EB' }}
      transition={{ duration: 0.2 }}
      className="relative"
    >
      <h3 className="mb-2 font-semibold text-gray-900">{title}</h3>

      <Card
        className={`overflow-hidden transition-all duration-300 ${
          isMaxReached
            ? 'border-2 border-dashed border-red-200 bg-red-50'
            : isActive
              ? 'bg-brand-main-50 border-2 border-dashed border-brand-main-500'
              : 'border-2 border-dashed border-gray-200 hover:border-gray-300'
        }`}
      >
        <CardContent className="p-8">
          <div className="text-center">
            <motion.div
              animate={{ scale: isActive ? 1.1 : 1, rotate: isActive ? 5 : 0 }}
              transition={{ duration: 0.2 }}
              className={`mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full ${
                isMaxReached
                  ? 'bg-red-100 text-red-600'
                  : isActive
                    ? 'bg-brand-main-100 text-brand-main-600'
                    : 'bg-gray-100 text-gray-400'
              }`}
            >
              {isMaxReached ? (
                <span className="text-2xl">⚠️</span>
              ) : isActive ? (
                <ArrowDown className="h-8 w-8 animate-bounce" />
              ) : (
                <Plus className="h-8 w-8" />
              )}
            </motion.div>

            <h4
              className={`mb-2 font-medium ${
                isMaxReached ? 'text-red-900' : isActive ? 'text-brand-main-900' : 'text-gray-700'
              }`}
            >
              {isMaxReached ? '최대 개수 도달' : isActive ? '여기에 놓아주세요!' : description}
            </h4>

            <p
              className={`text-sm ${
                isMaxReached ? 'text-red-600' : isActive ? 'text-brand-main-600' : 'text-gray-500'
              }`}
            >
              {isMaxReached
                ? '5개 모두 저장되었습니다'
                : isActive
                  ? '기사가 이 카드에 추가됩니다'
                  : '관심있는 기사를 저장해보세요'}
            </p>

            <AnimatePresence>
              {isActive && (
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                  className="text-brand-main-600 mt-4 flex items-center justify-center gap-2"
                >
                  <FileText className="h-4 w-4" />
                  <span className="text-sm font-medium">드롭하여 추가하기</span>
                </motion.div>
              )}
            </AnimatePresence>
          </div>
        </CardContent>
      </Card>

      {/* 활성 상태 시 글로우 */}
      {isActive && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          className="bg-brand-main-50/10 pointer-events-none absolute inset-0 rounded-lg"
        />
      )}
    </motion.div>
  );
}
