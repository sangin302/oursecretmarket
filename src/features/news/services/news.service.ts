import { GET } from '../../../shared/api/api';
import type {
  RecentNewsResponse,
  NewsErrorResponse,
  CategoryNewsResponse,
  NewsListApiResponse,
} from '../types/news.models';

/**
 * 전체 뉴스 목록 조회 (/api/news)
 * - page: 1 이상
 * - size: 1~10 (기본 6)
 * - startDate: 필수 (YYYY-MM-DD)
 * - endDate: 필수 (YYYY-MM-DD)
 */
export async function getNewsList(
  page = 1,
  size = 6,
  startDate: string,
  endDate: string,
): Promise<NewsListApiResponse> {
  try {
    const validPage = Number.isInteger(page) && page >= 1 ? page : 1;
    const validSize = Number.isInteger(size) ? Math.min(10, Math.max(1, size)) : 6;

    const params = new URLSearchParams({
      page: String(validPage),
      size: String(validSize),
      startDate,
      endDate,
    });
    const response = await GET<NewsListApiResponse>(`/api/news?${params.toString()}`);
    console.log(`getNewsList API 호출 성공:`, response);
    return response;
  } catch (error: any) {
    console.warn(`getNewsList API 호출 실패:`, {
      error: error?.message || error,
    });

    if (error?.response?.data) {
      throw error.response.data as NewsErrorResponse;
    }
    throw error;
  }
}

// 최근 뉴스 조회 (그리드용 - 카테고리별 필터링 지원)
export async function getRecentNews(): Promise<RecentNewsResponse> {
  try {
    const url = `/api/news/recent`;
    const response = await GET<RecentNewsResponse>(url);
    return response;
  } catch (error: any) {
    console.warn(`getRecentNews API 호출 실패:`, {
      error: error?.message || error,
    });

    if (error?.response?.data) {
      throw error.response.data as NewsErrorResponse;
    }
    throw error;
  }
}

/**
 * 카테고리별 뉴스 조회 (/api/news/{category})
 * - page: 1 이상
 * - size: 1~10 (기본 6)
 * - startDate: 필수 (YYYY-MM-DD)
 * - endDate: 필수 (YYYY-MM-DD)
 */
export async function getCategoryNews(
  category: string,
  page: number = 1,
  size: number = 6,
  startDate: string,
  endDate: string,
): Promise<CategoryNewsResponse> {
  try {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      startDate,
      endDate,
    });

    return await GET<CategoryNewsResponse>(`/api/news/${category}?${params.toString()}`);
  } catch (error: any) {
    console.warn(`getCategoryNews API 호출 실패:`, {
      error: error?.message || error,
    });

    if (error?.response?.data) {
      throw error.response.data as NewsErrorResponse;
    }
    throw error;
  }
}
