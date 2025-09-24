// src/features/news/components/NewsGrid.tsx
import * as React from 'react';
import type { NewsArticle } from '../types/News';

import { motion } from 'framer-motion';
import { DraggableNewsCard } from './DraggableNewsCard';
import { DndProvider } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import {
  Carousel,
  CarouselContent,
  CarouselItem,
  CarouselNext,
  CarouselPrevious,
  type CarouselApi,
} from '../../../components/blocks/Carousel';

interface Props {
  articles: NewsArticle[];
  onArticleClick: (article: NewsArticle) => void;
  onArticlesReorder?: (articles: NewsArticle[]) => void;
}

export function NewsGrid({ articles, onArticleClick, onArticlesReorder }: Props) {
  const [api, setApi] = React.useState<CarouselApi>();
  const [current, setCurrent] = React.useState(0);
  const [count, setCount] = React.useState(0);
  const [localArticles, setLocalArticles] = React.useState<NewsArticle[]>(articles);

  const isEmpty = localArticles.length === 0;

  // 외부 변경 반영
  React.useEffect(() => {
    setLocalArticles(articles);
  }, [articles]);

  // 대표(메인) 기사 1개 + 나머지(캐러셀)
  const featuredArticle = React.useMemo(() => {
    if (isEmpty) return undefined;
    return localArticles.find((a) => a.isCrucial || a.isBreaking) ?? localArticles[0];
  }, [localArticles, isEmpty]);

  const carouselArticles = React.useMemo(() => {
    if (isEmpty || !featuredArticle) return [];
    return localArticles.filter((a) => a.id !== featuredArticle.id);
  }, [localArticles, isEmpty, featuredArticle]);

  // 드래그로 순서 변경
  const moveArticle = React.useCallback(
    (dragIndex: number, hoverIndex: number) => {
      const dragArticle = carouselArticles[dragIndex];
      const newCarouselArticles = [...carouselArticles];
      newCarouselArticles.splice(dragIndex, 1);
      newCarouselArticles.splice(hoverIndex, 0, dragArticle);

      const newAllArticles = featuredArticle
        ? [featuredArticle, ...newCarouselArticles]
        : newCarouselArticles;

      setLocalArticles(newAllArticles);
      onArticlesReorder?.(newAllArticles);
    },
    [carouselArticles, featuredArticle, onArticlesReorder],
  );

  // 캐러셀 api 연결 + 인덱스 추적
  React.useEffect(() => {
    if (!api) return;

    setCount(api.scrollSnapList().length);
    setCurrent(api.selectedScrollSnap());

    const handleSelect = () => setCurrent(api.selectedScrollSnap());
    api.on('select', handleSelect);

    // ⬇️ 옵셔널 호출 제거
    return () => {
      if (api) api.off('select', handleSelect);
    };
  }, [api]);

  // 가운데/양옆 판별
  const neighbors = React.useMemo(() => {
    if (count === 0) return { left: -1, right: -1 };
    const left = (current - 1 + count) % count;
    const right = (current + 1) % count;
    return { left, right };
  }, [current, count]);

  return (
    <DndProvider backend={HTML5Backend}>
      <div className="space-y-10">
        {isEmpty ? (
          <div className="py-12 text-center">
            <div className="mb-4 text-gray-500">
              <svg
                className="mx-auto mb-4 h-16 w-16 text-gray-300"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M19 20H5a2 2 0 01-2-2V6a2 2 0 012-2h10a2 2 0 012 2v1m2 13a2 2 0 01-2-2V7m2 13a2 2 0 002-2V9a2 2 0 00-2-2h-2m-4-3H9M7 16h6M7 8h6v4H7V8z"
                />
              </svg>
              <p className="text-lg">뉴스 기사가 없습니다</p>
              <p className="text-sm">다른 필터 조건을 시도해보세요</p>
            </div>
          </div>
        ) : (
          <>
            {/* 최신 뉴스 캐러셀 */}
            {carouselArticles.length > 0 && (
              <div className="relative px-10 pt-8 md:px-16 lg:px-20">
                <div className="flex items-center justify-between">
                  <h2 className="text-2xl font-bold text-gray-900 md:text-3xl">최신 뉴스</h2>
                  {count > 0 && (
                    <div className="rounded-full bg-gray-100 px-3 py-1 text-sm text-gray-500">
                      {current + 1} / {count}
                    </div>
                  )}
                </div>

                <Carousel
                  setApi={setApi}
                  className="w-full overflow-visible py-4"
                  // 가운데 정렬 + 3장 뷰를 위한 옵션
                  opts={{
                    align: 'center',
                    loop: true,
                    containScroll: 'trimSnaps',
                    slidesToScroll: 1,
                  }}
                >
                  <CarouselContent className="-ml-4 items-stretch py-2">
                    {carouselArticles.map((article, index) => {
                      const isCenter = index === current;
                      const isSide = index === neighbors.left || index === neighbors.right;

                      // 사진처럼: 가운데 큼(살짝 떠오름), 좌우는 조금 작게/투명도 ↓
                      const scale = isCenter ? 1.05 : isSide ? 0.98 : 0.92;
                      const opacity = isCenter ? 1 : isSide ? 0.9 : 0.7;
                      const y = isCenter ? -4 : 4;

                      // 카드 높이(중앙 > 양옆) : DraggableNewsCard가 className을 받으므로 래퍼에서 제어
                      const cardHeight = isCenter
                        ? 'h-[430px] md:h-[460px] lg:h-[480px]'
                        : 'h-[410px] md:h-[440px] lg:h-[460px]';

                      return (
                        <CarouselItem
                          key={article.id}
                          // 데스크톱 3장, 태블릿 2장, 모바일 1장
                          className="basis-full pl-4 sm:basis-1/2 lg:basis-1/3"
                        >
                          <motion.div
                            animate={{ scale, opacity, y }}
                            transition={{ type: 'spring', stiffness: 320, damping: 26 }}
                            className={`transform-gpu ${isCenter ? 'z-20' : 'z-10'} ${cardHeight}`}
                            style={{ transformOrigin: 'center center' }}
                          >
                            <DraggableNewsCard
                              article={article}
                              variant={isCenter ? 'default' : 'compact'}
                              isActive={isCenter}
                              onClick={onArticleClick}
                              className="h-full" // 내부 카드도 래퍼 높이에 맞춤
                              index={index}
                              onMove={moveArticle}
                            />
                          </motion.div>
                        </CarouselItem>
                      );
                    })}
                  </CarouselContent>

                  {carouselArticles.length > 1 && (
                    <>
                      <CarouselPrevious className="hover:border-brand-main-300 hover:bg-brand-main-50 absolute -left-12 top-1/2 h-12 w-12 -translate-y-1/2 border border-gray-200 bg-white shadow-xl transition-all duration-200 md:-left-16 lg:-left-20" />
                      <CarouselNext className="hover:border-brand-main-300 hover:bg-brand-main-50 absolute -right-12 top-1/2 h-12 w-12 -translate-y-1/2 border border-gray-200 bg-white shadow-xl transition-all duration-200 md:-right-16 lg:-right-20" />
                    </>
                  )}
                </Carousel>

                {/* 인디케이터 */}
                {count > 1 && (
                  <div className="mt-6 flex justify-center space-x-2">
                    {Array.from({ length: count }).map((_, index) => (
                      <button
                        key={index}
                        className={`rounded-full transition-all duration-300 ${
                          index === current
                            ? 'h-2.5 w-6 bg-brand-main-500 shadow-lg'
                            : 'h-2.5 w-2.5 bg-gray-300 hover:scale-110 hover:bg-gray-400'
                        }`}
                        onClick={() => api?.scrollTo(index)}
                      />
                    ))}
                  </div>
                )}
              </div>
            )}
          </>
        )}
      </div>
    </DndProvider>
  );
}
