import { GET } from '../../../shared/api/api';
import { NewsCategory } from '../types/enum/news.category.enum';
import type {
  RecentNewsResponse,
  NewsErrorResponse,
  RandomNewsResponse,
  CategoryNewsResponse,
  NewsListApiResponse,
  FavoritesNewsResponse,
} from '../types/news.models';

/**
 * 최신 뉴스 목록 조회 (/api/news)
 * - page: 1 이상
 * - size: 1~10 (기본 6)
 */
export async function getNewsList(page = 1, size = 6): Promise<NewsListApiResponse> {
  // 간단 프론트 검증 (명세 준수)
  const validPage = Number.isInteger(page) && page >= 1 ? page : 1;
  const validSize = Number.isInteger(size) ? Math.min(10, Math.max(1, size)) : 6;

  const params = new URLSearchParams({ page: String(validPage), size: String(validSize) });
  return await GET<NewsListApiResponse>(`/api/news?${params.toString()}`);
}

// 최근 뉴스 조회 (그리드용 - 카테고리별 필터링 지원)
export async function getRecentNews(category: NewsCategory): Promise<RecentNewsResponse> {
  try {
    // API 스펙에 맞게 카테고리 파라미터 처리
    const params = new URLSearchParams();
    if (category !== NewsCategory.ALL) {
      params.append('category', category);
    }

    const url = params.toString() ? `/api/news/recent?${params.toString()}` : '/api/news/recent';
    const response = await GET<RecentNewsResponse>(url);

    console.log(`getRecentNews 호출 성공:`, {
      url,
      category,
      count: response.data?.length || 0,
    });

    return response;
  } catch (error: any) {
    console.warn(`getRecentNews API 호출 실패:`, {
      category,
      error: error?.message || error,
    });

    if (error?.response?.data) {
      throw error.response.data as NewsErrorResponse;
    }
    throw error;
  }
}

// 랜덤 뉴스 조회 (캐러셀용 - 3개, 기존 호환성 유지)
export async function getRandomNews(): Promise<RandomNewsResponse> {
  return await GET<RandomNewsResponse>('/api/news/random');
}

// 카테고리별 뉴스 조회 (그리드용 - 6개씩 페이징, 기존 호환성 유지)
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

export async function getFavoritesNews(ids: number[]): Promise<FavoritesNewsResponse['data']> {
  try {
    const response = await GET<FavoritesNewsResponse>('/api/news/favorites', {
      params: { ids: ids.join(',') },
    });
    console.log(`getFavoritesNews: ${JSON.stringify(response)}`);
    return response.data;
  } catch (error: any) {
    if (error?.response?.data) {
      throw error.response.data as NewsErrorResponse;
    }
    throw error;
  }
}
