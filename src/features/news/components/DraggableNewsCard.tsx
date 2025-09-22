import { useDrag } from 'react-dnd';
import type { NewsArticle } from '../types/News';
import { NewsCard } from './NewsCard';
import { motion } from 'framer-motion';
import { useCallback, useRef } from 'react';
import type { PointerEvent as ReactPointerEvent, MouseEvent as ReactMouseEvent, TouchEvent as ReactTouchEvent } from 'react';

export function DraggableNewsCard({
  article,
  variant = 'default',
  isActive = false,
  onClick,
  className = '',
}: {
  article: NewsArticle;
  variant?: 'default' | 'compact' | 'featured';
  isActive?: boolean;
  onClick: (article: NewsArticle) => void;
  className?: string;
}) {
  const panelRef = useRef<HTMLDivElement>(null);
  const [{ isDragging }, drag] = useDrag(() => ({
    type: 'news-article',
    item: { article, index: 0 },
    collect: (monitor) => ({ isDragging: monitor.isDragging() }),
  }));
  drag(panelRef);

  type DragBlockEvent =
    | ReactPointerEvent<HTMLDivElement>
    | ReactMouseEvent<HTMLDivElement>
    | ReactTouchEvent<HTMLDivElement>;

  const handlePointerBlock = useCallback((event: DragBlockEvent) => {
    event.stopPropagation();
  }, []);

  return (
    <motion.div
      ref={panelRef}
      animate={{
        opacity: isDragging ? 0.6 : 1,
        scale: isDragging ? 0.95 : 1,
      }}
      transition={{ duration: 0.2 }}
      className={`cursor-grab select-none touch-manipulation active:cursor-grabbing ${
        isDragging ? 'z-50' : 'z-auto'
      } ${className}`}
      whileHover={{ y: -2 }}
      onPointerDownCapture={handlePointerBlock}
      onPointerMoveCapture={handlePointerBlock}
      onPointerUpCapture={handlePointerBlock}
      onMouseDownCapture={handlePointerBlock}
      onMouseMoveCapture={handlePointerBlock}
      onMouseUpCapture={handlePointerBlock}
      onTouchStartCapture={handlePointerBlock}
      onTouchMoveCapture={handlePointerBlock}
      onTouchEndCapture={handlePointerBlock}
    >
      <div className="relative">
        {/* 드래그 인디케이터 */}
        {isDragging && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="pointer-events-none absolute inset-0 z-10 flex items-center justify-center rounded-lg border-2 border-dashed border-blue-500 bg-blue-500 bg-opacity-20"
          >
            <div className="rounded-lg bg-white bg-opacity-90 px-4 py-2 shadow-lg">
              <span className="text-sm font-medium text-blue-600">📰 드래그 중...</span>
            </div>
          </motion.div>
        )}

        <NewsCard
          article={article}
          variant={variant}
          isActive={isActive}
          onClick={() => onClick(article)}
        />

        {/* 드래그 힌트 */}
        <motion.div
          initial={{ opacity: 0, scale: 0.8 }}
          animate={{
            opacity: isDragging ? 0 : 1,
            scale: isDragging ? 0.8 : 1,
          }}
          className="absolute right-2 top-2 z-10 rounded-full bg-blue-600 px-2 py-1 text-xs text-white opacity-0 shadow-lg transition-all duration-200 group-hover:opacity-100"
        >
          🔄 드래그
        </motion.div>
      </div>
    </motion.div>
  );
}
