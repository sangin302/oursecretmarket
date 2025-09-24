import type { NewsCategory } from './enum/news.category.enum';

export interface NewsFilter {
  category: NewsCategory | 'all';
}

export interface NewsArticle {
  id: number; // API에서 number로 반환
  title: string;
  summary: string;
  category: Exclude<NewsCategory, 'all'> | string;
  newsDate: string; // "2025-01-01" 형식
  newsUrl: string;
  imageUrl: string; // API 필드명이 imageUrl (소문자 l)
  createdAt: string; // ISO datetime format

  // 기존 필드들 (하위 호환성을 위해 옵션으로 유지)
  content?: string;
  images?: string[];
  gallery?: string[];
  source?: string;
  author?: string;
  publishedAt?: string;
  tags?: string[];
  isBreaking?: boolean;
  isLive?: boolean;
  isCrucial?: boolean;
  viewCount?: number;
  likeCount?: number;
}

// 카테고리별 뉴스 응답 타입 (NewsListApiResponse와 동일한 구조)
export interface CategoryNewsResponse {
  code: string;
  message: string;
  status: number;
  data: {
    content: NewsArticle[];
    pageable: {
      pageNumber: number;
      pageSize: number;
      sort: { empty: boolean; sorted: boolean; unsorted: boolean };
      offset: number;
      paged: boolean;
      unpaged: boolean;
    };
    last: boolean;
    totalPages: number;
    totalElements: number;
    first: boolean;
    size: number;
    number: number;
    sort: { empty: boolean; sorted: boolean; unsorted: boolean };
    numberOfElements: number;
    empty: boolean;
  };
  timestamp: string;
}

// API 응답 타입
export interface RecentNewsResponse {
  code: string;
  message: string;
  status: number;
  data: { ['data']: NewsArticle[] };
  timestamp: string;
}

// 에러 응답 타입
export interface NewsErrorResponse {
  code: string;
  message: string;
  status: number;
  timestamp: string;
}

// /api/news (페이지네이션) 응답 타입
export interface NewsListApiResponse {
  code: string;
  message: string;
  status: number;
  data: {
    content: NewsArticle[];
    pageable: {
      pageNumber: number;
      pageSize: number;
      sort: { empty: boolean; sorted: boolean; unsorted: boolean };
      offset: number;
      paged: boolean;
      unpaged: boolean;
    };
    last: boolean;
    totalPages: number;
    totalElements: number;
    first: boolean;
    size: number;
    number: number;
    sort: { empty: boolean; sorted: boolean; unsorted: boolean };
    numberOfElements: number;
    empty: boolean;
  };
  timestamp: string;
}

export interface FavoritesNewsResponse {
  code: string;
  message: string;
  status: number;
  data: FavoritesNewsArticle[];
  timestamp: string;
}

export interface FavoritesNewsArticle {
  id: number;
  title: string;
  newsDate: string;
  newsUrl: string;
  imageUrl: string;
}
