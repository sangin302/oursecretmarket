import { Clock, TrendingUp, Star, ExternalLink } from 'lucide-react';
import type { ReactNode } from 'react';
import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/news.models';
import { Card, CardContent } from '../../../components/blocks/Card';
import ImageWithFallback from './ImageWithFallback';
import { useNewsStore } from '../stores/useNewsStore';

// 카테고리 관련 상수와 함수들
const CATEGORY_LABELS: Record<string, string> = {
  all: '전체',
  SECURITIES: '증권',
  REAL_ESTATES: '부동산',
  ECONOMIES: '경제',
};

const CATEGORY_BASE_CLASSES: Record<string, string> = {
  all: 'bg-slate-100 text-slate-700 border-slate-200',
  SECURITIES: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REAL_ESTATES: 'bg-orange-50 text-orange-700 border-orange-200',
  ECONOMIES: 'bg-blue-50 text-blue-700 border-blue-200',
};

function getCategoryChipClasses(category: string, options: { interactive?: boolean } = {}): string {
  const { interactive = false } = options;
  const base =
    'inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold transition-all';
  const colorClasses =
    CATEGORY_BASE_CLASSES[category] ?? 'bg-gray-100 text-gray-700 border-gray-200';

  return [
    base,
    colorClasses,
    interactive
      ? 'cursor-pointer hover:-translate-y-0.5 hover:shadow-sm focus-visible:outline-none focus-visible:ring focus-visible:ring-blue-300 focus-visible:ring-offset-1'
      : 'cursor-default',
  ].join(' ');
}

function getCategoryLabel(category: string | undefined): string {
  if (!category) return '기타';
  return CATEGORY_LABELS[category] ?? String(category);
}

interface NewsCardProps {
  article: NewsArticle;
  variant?: 'default' | 'featured' | 'compact';
  onClick?: () => void;
  isActive?: boolean;
  showFavoriteButton?: boolean;
  showReadButton?: boolean;
}

const statusChip = (label: string, className: string, icon?: ReactNode) => (
  <span
    className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-xs font-semibold text-white ${className}`}
  >
    {icon}
    {label}
  </span>
);

export function NewsCard({
  article,
  variant = 'default',
  onClick,
  isActive = false,
  showFavoriteButton = true,
  showReadButton = true,
}: NewsCardProps) {
  const { isFavorite, addFavorite, removeFavorite } = useNewsStore();
  const formatTimeAgo = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffInMinutes = Math.floor((now.getTime() - date.getTime()) / (1000 * 60));

    if (diffInMinutes < 60) {
      return `${diffInMinutes}분 전`;
    }
    if (diffInMinutes < 1440) {
      return `${Math.floor(diffInMinutes / 60)}시간 전`;
    }
    return `${Math.floor(diffInMinutes / 1440)}일 전`;
  };

  const getImageUrl = () => article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';
  const getAuthor = () => article.author || '';

  const handleFavoriteClick = (e: React.MouseEvent) => {
    e.stopPropagation(); // 카드 클릭 이벤트 방지
    const articleId = Number(article.id);

    if (isFavorite(articleId)) {
      removeFavorite(articleId);
    } else {
      addFavorite(articleId);
    }
  };

  const handleReadClick = (e: React.MouseEvent) => {
    e.stopPropagation(); // 카드 클릭 이벤트 방지
    if (article.newsUrl) {
      try {
        new URL(article.newsUrl); // URL 유효성 검사
        window.open(article.newsUrl, '_blank', 'noopener,noreferrer');
      } catch (error) {
        console.warn('유효하지 않은 URL:', article.newsUrl, error);
        alert('유효하지 않은 뉴스 링크입니다.');
      }
    } else {
      console.warn('뉴스 URL이 없습니다:', article.title);
      alert('뉴스 링크를 찾을 수 없습니다.');
    }
  };

  const statusBadges = (
    <div className="flex gap-2">
      {article.isBreaking && statusChip('속보', 'bg-red-600')}
      {article.isLive &&
        statusChip(
          '생중계',
          'bg-red-500',
          <span className="h-2 w-2 animate-ping rounded-full bg-white" />,
        )}
      {article.isCrucial && statusChip('주요', 'bg-amber-500', <TrendingUp className="h-3 w-3" />)}
    </div>
  );

  if (variant === 'featured') {
    return (
      <Card
        className="cursor-pointer overflow-hidden border-2 border-amber-200 bg-gradient-to-br from-amber-50 to-yellow-50 transition-all duration-300 hover:shadow-lg"
        onClick={onClick}
      >
        <div className="relative">
          <ImageWithFallback
            src={getImageUrl()}
            alt={article.title}
            className="h-64 w-full object-cover"
          />
          <div className="absolute left-4 top-4">{statusBadges}</div>
          {showFavoriteButton && (
            <button
              onClick={handleFavoriteClick}
              className={`absolute right-4 top-4 rounded-full p-2 backdrop-blur-sm transition-all duration-200 hover:scale-110 ${
                isFavorite(Number(article.id))
                  ? 'bg-yellow-500 text-white shadow-lg hover:bg-yellow-600'
                  : 'bg-white/80 text-gray-600 hover:bg-yellow-50 hover:text-yellow-600'
              }`}
              title={isFavorite(Number(article.id)) ? '즐겨찾기에서 제거' : '즐겨찾기에 추가'}
            >
              <Star className={`h-4 w-4 ${isFavorite(Number(article.id)) ? 'fill-current' : ''}`} />
            </button>
          )}
        </div>
        <CardContent className="p-6">
          <div className="mb-3 flex items-center gap-2">
            <span className={getCategoryChipClasses(article.category, { interactive: false })}>
              {getCategoryLabel(article.category)}
            </span>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h2 className="hover:text-brand-main-600 mb-3 line-clamp-2 font-semibold transition-colors">
            {article.title}
          </h2>
          <p className="mb-4 line-clamp-3 text-gray-600">{article.summary}</p>
          <div className="flex items-center justify-between text-sm text-gray-500">
            <div className="flex items-center gap-4">
              <div className="flex items-center gap-1">
                <Clock className="h-4 w-4" />
                {formatTimeAgo(getPublishedDate())}
              </div>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-gray-400">{getAuthor()}</span>
              {showReadButton && (
                <button
                  onClick={handleReadClick}
                  className="from-brand-main-600 hover:to-brand-main-800 group flex items-center gap-1.5 rounded-full bg-gradient-to-r to-brand-main-700 px-4 py-1.5 text-xs font-semibold text-white shadow-md transition-all duration-200 hover:scale-105 hover:from-brand-main-700 hover:shadow-lg"
                  title="뉴스 원문 보기"
                >
                  <ExternalLink className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
                  본문 보러가기
                </button>
              )}
            </div>
          </div>
        </CardContent>
      </Card>
    );
  }

  if (variant === 'compact') {
    return (
      <motion.div whileHover={{ y: -1 }} transition={{ duration: 0.2 }}>
        <Card
          className={`cursor-pointer overflow-hidden transition-all duration-300 ${
            isActive ? 'shadow-lg ring-2 ring-brand-main-500/30' : 'hover:shadow-md'
          }`}
          onClick={onClick}
        >
          <div className="relative">
            <ImageWithFallback
              src={getImageUrl()}
              alt={article.title}
              className="h-32 w-full object-cover"
            />
            <div className="absolute left-2 top-2">{statusBadges}</div>
            {showFavoriteButton && (
              <button
                onClick={handleFavoriteClick}
                className={`absolute right-2 top-2 rounded-full p-1.5 backdrop-blur-sm transition-all duration-200 hover:scale-110 ${
                  isFavorite(Number(article.id))
                    ? 'bg-yellow-500 text-white shadow-md hover:bg-yellow-600'
                    : 'bg-white/80 text-gray-600 hover:bg-yellow-50 hover:text-yellow-600'
                }`}
                title={isFavorite(Number(article.id)) ? '즐겨찾기에서 제거' : '즐겨찾기에 추가'}
              >
                <Star
                  className={`h-3 w-3 ${isFavorite(Number(article.id)) ? 'fill-current' : ''}`}
                />
              </button>
            )}
          </div>
          <CardContent className="p-3">
            <div className="mb-2 flex items-center gap-1">
              <span className={getCategoryChipClasses(article.category, { interactive: false })}>
                {getCategoryLabel(article.category)}
              </span>
            </div>
            <h3 className="hover:text-brand-main-600 mb-2 line-clamp-2 text-sm font-medium transition-colors">
              {article.title}
            </h3>
            <div className="flex items-center justify-between text-xs text-gray-500">
              <span className="truncate">{getSource()}</span>
              <div className="flex items-center gap-2">
                <div className="flex items-center gap-1">
                  <Clock className="h-2 w-2" />
                  {formatTimeAgo(getPublishedDate())}
                </div>
                {showReadButton && (
                  <button
                    onClick={handleReadClick}
                    className="from-brand-main-600 hover:to-brand-main-800 group flex items-center gap-1 rounded-full bg-gradient-to-r to-brand-main-700 px-2 py-1 text-xs font-medium text-white shadow-sm transition-all duration-200 hover:scale-105 hover:from-brand-main-700 hover:shadow-md"
                    title="뉴스 원문 보기"
                  >
                    <ExternalLink className="h-2.5 w-2.5 transition-transform group-hover:translate-x-0.5" />
                    보기
                  </button>
                )}
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  }

  return (
    <motion.div whileHover={{ y: -2 }} transition={{ duration: 0.2 }}>
      <Card
        className={`cursor-pointer overflow-hidden transition-all duration-300 ${
          isActive ? 'shadow-xl ring-2 ring-brand-main-500/50' : 'hover:shadow-lg'
        }`}
        onClick={onClick}
      >
        <div className="relative">
          <ImageWithFallback
            src={getImageUrl()}
            alt={article.title}
            className="h-48 w-full object-cover"
          />
          <div className="absolute left-3 top-3">{statusBadges}</div>
          {showFavoriteButton && (
            <button
              onClick={handleFavoriteClick}
              className={`absolute right-3 top-3 rounded-full p-2 backdrop-blur-sm transition-all duration-200 hover:scale-110 ${
                isFavorite(Number(article.id))
                  ? 'bg-yellow-500 text-white shadow-lg hover:bg-yellow-600'
                  : 'bg-white/80 text-gray-600 hover:bg-yellow-50 hover:text-yellow-600'
              }`}
              title={isFavorite(Number(article.id)) ? '즐겨찾기에서 제거' : '즐겨찾기에 추가'}
            >
              <Star className={`h-4 w-4 ${isFavorite(Number(article.id)) ? 'fill-current' : ''}`} />
            </button>
          )}
        </div>
        <CardContent className="p-4">
          <div className="mb-2 flex items-center gap-2">
            <span className={getCategoryChipClasses(article.category, { interactive: false })}>
              {getCategoryLabel(article.category)}
            </span>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h3 className="hover:text-brand-main-600 mb-2 line-clamp-2 font-semibold transition-colors">
            {article.title}
          </h3>
          <p className="mb-3 line-clamp-2 text-sm text-gray-600">{article.summary}</p>
          <div className="flex items-center justify-between text-sm text-gray-500">
            <div className="flex items-center gap-3">
              <div className="flex items-center gap-1">
                <Clock className="h-3 w-3" />
                {formatTimeAgo(getPublishedDate())}
              </div>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-xs text-gray-400">{getAuthor()}</span>
              {showReadButton && (
                <button
                  onClick={handleReadClick}
                  className="flex items-center gap-1 rounded-full bg-brand-main-500 px-2.5 py-1 text-xs font-medium text-white shadow-sm duration-200"
                  title="뉴스 원문 보기"
                >
                  <ExternalLink className="h-3 w-3 transition-transform group-hover:translate-x-0.5" />
                  본문 보기
                </button>
              )}
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
