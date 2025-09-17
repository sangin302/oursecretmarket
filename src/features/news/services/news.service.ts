import { GET } from '../../../shared/api/api';
import type { NewsArticle } from '../types/News';

// API 응답 타입 정의
export interface RandomNewsResponse {
  data: NewsArticle[];
}

export interface CategoryNewsResponse {
  data: NewsArticle[];
  totalPages: number;
  totalItems: number;
  currentPage: number;
  itemsPerPage: number;
}

// 랜덤 뉴스 조회 (캐러셀용 - 3개)
export async function getRandomNews(): Promise<RandomNewsResponse> {
  return await GET<RandomNewsResponse>('/api/news/random');
}

// 카테고리별 뉴스 조회 (그리드용 - 6개씩 페이징)
export async function getCategoryNews(
  category: string = 'all',
  page: number = 0,
  size: number = 6,
): Promise<CategoryNewsResponse> {
  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
  });

  // category가 'all'이 아닌 경우에만 파라미터 추가
  if (category !== 'all') {
    params.append('category', category);
  }

  return await GET<CategoryNewsResponse>(`/api/news/category?${params.toString()}`);
}
