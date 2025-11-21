export type NewsCategory = 'all' | 'SECURITIES' | 'REAL_ESTATES' | 'ECONOMIES';

export interface NewsFilter {
  category: NewsCategory;
}

export interface NewsArticle {
  id: string;
  title: string;
  summary: string;
  category: Exclude<NewsCategory, 'all'> | string;
  newsDate: string; // API 필드
  newsUrl: string; // API 필드
  imageURL: string; // API 필드 (대문자 L)
  createdAt: string; // API 필드

  // 기존 필드들 (옵션으로 유지)
  content?: string;
  imageUrl?: string; // 하위 호환성
  images?: string[]; // 다중 이미지(옵션)
  gallery?: string[]; // 다른 키로 오는 경우(옵션)
  source?: string;
  author?: string;
  publishedAt?: string; // ISO (하위 호환성)
  tags?: string[];
  isBreaking?: boolean;
  isLive?: boolean;
  isCrucial?: boolean;
  viewCount?: number;
  likeCount?: number;
}
