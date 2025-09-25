import type { UserSummaryResponse } from '../../types/MyUserSummary';
import type { QuizRecordResponse } from '../../types/QuizRecord';
import type {
  TradeListResponse,
  TradeListRequestParams,
  ProductListResponse,
  PostListRequestParams,
  ApiResponse,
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

export async function fetchTrades(params: TradeListRequestParams): Promise<TradeListResponse> {
  const response = await GET<TradeListResponse>('/api/trades', { params });
  return response;
}

export async function fetchMyPosts(
  type: string,
  params: PostListRequestParams,
): Promise<ApiResponse<ProductListResponse>> {
  console.log('API 호출 엔드포인트:', `/api/products/list/${type}`);
  const endpoint = `/api/products/list/${encodeURIComponent(type)}`;
  console.log('encodeURIComponent 후 엔드포인트:', endpoint);
  const response = await GET<ApiResponse<ProductListResponse>>(endpoint, { params });
  console.log(`fetchMyPosts response: ${JSON.stringify(response)}`);
  return response;
}
