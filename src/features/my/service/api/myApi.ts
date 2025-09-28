import type { UserSummaryResponse } from '../../types/MyUserSummary';
import type { QuizRecordResponse } from '../../types/QuizRecord';
import type {
  TradeListResponse,
  TradeListRequestParams,
  ProductListResponse,
  PostListRequestParams,
  ApiResponse,
  TaxHistoryResponse,
  FavoriteNewsResponse,
  FavoriteNewsRequestParams,
} from '../../types/Trade';
import { GET } from '../../../../shared/api/api';

export async function fetchUserSummary(): Promise<UserSummaryResponse> {
  const response = await GET<UserSummaryResponse>('/api/users/me/summary');
  return response;
}

export async function fetchQuizRecords(): Promise<QuizRecordResponse> {
  const response = await GET<QuizRecordResponse>('/api/quizzes/histories');
  return response;
}

export async function fetchTrades(
  params: TradeListRequestParams,
  type: string,
): Promise<TradeListResponse> {
  const response = await GET<TradeListResponse>(`/api/trades/${type}`, { params });
  return response;
}

export async function fetchMyPosts(
  params: PostListRequestParams,
): Promise<ApiResponse<ProductListResponse>> {
  const endpoint = `/api/products/my-list`;
  const response = await GET<ApiResponse<ProductListResponse>>(endpoint, { params });
  return response;
}

export async function fetchTaxHistory(params: PostListRequestParams): Promise<TaxHistoryResponse> {
  const endpoint = '/api/taxes';
  const response = await GET<TaxHistoryResponse>(endpoint, { params });
  return response;
}

export async function fetchFavoriteNews(params: FavoriteNewsRequestParams): Promise<FavoriteNewsResponse> {
  const endpoint = '/api/news/favorites';
  const response = await GET<FavoriteNewsResponse>(endpoint, { params });
  console.log(`fetchFavoriteNews response: ${JSON.stringify(response)}`);
  return response;
}
