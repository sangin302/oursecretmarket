import { Badge, TrendingUp } from 'lucide-react';
import {
  Carousel,
  CarouselContent,
  CarouselItem,
  CarouselNext,
  CarouselPrevious,
} from '../../../components/blocks/Carousel';
import type { NewsArticle } from '../types/News';
import ImageWithFallback from './ImageWithFallback';

type Size = 'sm' | 'md' | 'lg';

export function CardMediaCarousel({
  article,
  size = 'md',
  className = '',
}: {
  article: NewsArticle;
  size?: Size;
  className?: string;
}) {
  // API 필드 매핑 고려
  const getImageUrl = () => article.imageURL || article.imageUrl || '';
  const images: string[] =
    article.images ?? article.gallery ?? (getImageUrl() ? [getImageUrl()] : []);

  const h = size === 'lg' ? 'h-64' : size === 'sm' ? 'h-32' : 'h-48';
  const badgeBase = size === 'lg' ? '' : 'text-xs';
  const trendIcon = size === 'lg' ? 'w-3 h-3' : 'w-2.5 h-2.5';

  return (
    <div className={`relative ${className}`}>
      {images.length > 1 ? (
        <Carousel className={`w-full ${h}`}>
          <CarouselContent>
            {images.map((src, i) => (
              <CarouselItem key={i} className={`${h}`}>
                <ImageWithFallback
                  src={src}
                  alt={`${article.title}-${i + 1}`}
                  className="h-full w-full object-cover"
                />
              </CarouselItem>
            ))}
          </CarouselContent>

          <CarouselPrevious className="absolute left-2 top-1/2 -translate-y-1/2 bg-white/90 hover:bg-white" />
          <CarouselNext className="absolute right-2 top-1/2 -translate-y-1/2 bg-white/90 hover:bg-white" />

          {/* 간단 인디케이터 */}
          <div className="pointer-events-none absolute bottom-2 left-0 right-0 flex justify-center gap-1">
            {images.map((_, idx) => (
              <span key={idx} className="h-1.5 w-1.5 rounded-full bg-white/70" />
            ))}
          </div>
        </Carousel>
      ) : (
        <div className={`w-full ${h}`}>
          <ImageWithFallback
            src={images[0]}
            alt={article.title}
            className="h-full w-full object-cover"
          />
        </div>
      )}

      {/* 좌상단 배지 */}
      <div className="absolute left-2 top-2 flex gap-1">
        {article.isBreaking && (
          <Badge className={`animate-pulse bg-red-600 text-white ${badgeBase}`}>속보</Badge>
        )}
        {article.isLive && (
          <Badge className={`flex items-center gap-1 bg-red-600 text-white ${badgeBase}`}>
            <div className="h-1.5 w-1.5 animate-ping rounded-full bg-white" />
            실시간
          </Badge>
        )}
        {article.isCrucial && (
          <Badge className={`flex items-center gap-1 bg-amber-500 text-white ${badgeBase}`}>
            <TrendingUp className={trendIcon} />
            크루셜
          </Badge>
        )}
      </div>
    </div>
  );
}
