import * as React from 'react';
import type { NewsArticle } from '../types/News';

import { motion } from 'framer-motion';
import { DraggableNewsCard } from './DraggableNewsCard';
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
}

export function NewsGrid({ articles, onArticleClick }: Props) {
  const [api, setApi] = React.useState<CarouselApi>();
  const [current, setCurrent] = React.useState(0);
  const [count, setCount] = React.useState(0);

  // 🚫 early return 금지 → 렌더링에서 조건 분기
  const isEmpty = articles.length === 0;

  // 기사 계산은 훅이 아님 → 조건적으로 계산해도 OK
  const featuredArticle = React.useMemo(() => {
    if (isEmpty) return undefined;
    return articles.find((a) => a.isCrucial || a.isBreaking) ?? articles[0];
  }, [articles, isEmpty]);

  const carouselArticles = React.useMemo(() => {
    if (isEmpty || !featuredArticle) return [];
    return articles.filter((a) => a.id !== featuredArticle.id);
  }, [articles, isEmpty, featuredArticle]);

  // ✅ 훅은 항상 호출
  React.useEffect(() => {
    if (!api) return;
    setCount(api.scrollSnapList().length);
    setCurrent(api.selectedScrollSnap());

    const handleSelect = () => setCurrent(api.selectedScrollSnap());
    api.on('select', handleSelect);
    return () => {
      // embla v8+는 off 지원. 타입에 따라 optional chaining.
      api.off?.('select', handleSelect);
    };
  }, [api]);

  return (
    <div className="space-y-8">
      {isEmpty ? (
        // 빈 상태 렌더링만 JSX에서 분기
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
          {/* Feature (드래그 가능) */}
          {featuredArticle && (
            <div className="mb-8">
              <DraggableNewsCard
                article={featuredArticle}
                variant="featured"
                onClick={onArticleClick}
              />
            </div>
          )}

          {/* Carousel (드래그 가능) */}
          {carouselArticles.length > 0 && (
            <div className="relative px-20">
              <div className="mb-10 flex items-center justify-between">
                <h2 className="text-3xl font-bold text-gray-900">최신 뉴스</h2>
                {count > 0 && (
                  <div className="rounded-full bg-gray-100 px-3 py-1 text-sm text-gray-500">
                    {current + 1} / {count}
                  </div>
                )}
              </div>

              <Carousel
                setApi={setApi}
                className="w-full"
                opts={{ align: 'center', loop: true, skipSnaps: false, slidesToScroll: 1 }}
              >
                <CarouselContent className="-ml-6">
                  {carouselArticles.map((article, index) => (
                    <CarouselItem key={article.id} className="basis-1/3 pl-6">
                      <motion.div
                        animate={{
                          scale: current === index ? 1.1 : 0.9,
                          opacity: current === index ? 1 : 0.7,
                        }}
                        transition={{ duration: 0.35, ease: 'easeInOut' }}
                        className={`transform-gpu ${current === index ? 'z-20' : 'z-10'}`}
                      >
                        <DraggableNewsCard
                          article={article}
                          variant={current === index ? 'default' : 'compact'}
                          isActive={current === index}
                          onClick={onArticleClick}
                        />
                      </motion.div>
                    </CarouselItem>
                  ))}
                </CarouselContent>

                {carouselArticles.length > 1 && (
                  <>
                    <CarouselPrevious className="absolute -left-20 top-1/2 h-14 w-14 -translate-y-1/2 border border-gray-200 bg-white shadow-xl transition-all duration-200 hover:border-blue-300 hover:bg-blue-50" />
                    <CarouselNext className="absolute -right-20 top-1/2 h-14 w-14 -translate-y-1/2 border border-gray-200 bg-white shadow-xl transition-all duration-200 hover:border-blue-300 hover:bg-blue-50" />
                  </>
                )}
              </Carousel>

              {/* 인디케이터 */}
              {count > 1 && (
                <div className="mt-8 flex justify-center space-x-3">
                  {Array.from({ length: count }).map((_, index) => (
                    <button
                      key={index}
                      className={`rounded-full transition-all duration-300 ${
                        index === current
                          ? 'h-3 w-8 bg-blue-600 shadow-lg'
                          : 'h-3 w-3 bg-gray-300 hover:scale-110 hover:bg-gray-400'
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
  );
}
