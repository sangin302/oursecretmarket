import { useDrag, useDrop } from 'react-dnd';
import type { NewsArticle } from '../types/news.models';
import { NewsCard } from './NewsCard';
import { motion } from 'framer-motion';
import { useCallback, useRef } from 'react';
import type {
  PointerEvent as ReactPointerEvent,
  MouseEvent as ReactMouseEvent,
  TouchEvent as ReactTouchEvent,
} from 'react';

export function DraggableNewsCard({
  article,
  variant = 'default',
  isActive = false,
  onClick,
  className = '',
  index = 0,
  onMove,
}: {
  article: NewsArticle;
  variant?: 'default' | 'compact' | 'featured';
  isActive?: boolean;
  onClick: (article: NewsArticle) => void;
  className?: string;
  index?: number;
  onMove?: (dragIndex: number, hoverIndex: number) => void;
}) {
  const panelRef = useRef<HTMLDivElement>(null);

  const [{ isDragging }, drag] = useDrag(() => ({
    type: 'news-article',
    item: { article, index },
    collect: (monitor) => ({ isDragging: monitor.isDragging() }),
  }));

  const [{ isOver }, drop] = useDrop({
    accept: 'news-article',
    collect: (monitor) => ({
      isOver: monitor.isOver(),
    }),
    hover: (item: { article: NewsArticle; index: number }) => {
      if (!panelRef.current || !onMove) return;

      const dragIndex = item.index;
      const hoverIndex = index;

      if (dragIndex === hoverIndex) return;

      onMove(dragIndex, hoverIndex);
      item.index = hoverIndex;
    },
  });

  drag(drop(panelRef));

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
      className={`cursor-grab touch-manipulation select-none active:cursor-grabbing ${
        isDragging ? 'z-50' : 'z-auto'
      } ${isOver ? 'border-2 border-dashed border-blue-300' : ''} ${className}`}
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
      </div>
    </motion.div>
  );
}
