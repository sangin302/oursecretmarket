// src\features\quiz\services\api\quizApi.ts

import type {
  DailyQuizResponse,
  QuizSubmitRequestBody,
  QuizSubmitResponse,
  QuizHistoryResponse,
} from '../../types/QuizQuestion';
import { GET, POST } from '../../../../shared/api/api';

export async function fetchDailyQuizzes(): Promise<DailyQuizResponse> {
  try {
    const response = await GET<DailyQuizResponse>('/api/quizzes/daily');
    return response;
  } catch (error) {
    throw new Error(
      '퀴즈 데이터를 가져오는 데 실패했습니다: ' +
        (error instanceof Error ? error.message : String(error)),
    );
  }
}

export async function submitQuizAnswers(body: QuizSubmitRequestBody): Promise<QuizSubmitResponse> {
  try {
    const data = await POST<QuizSubmitRequestBody, QuizSubmitResponse>('/api/quizzes/submit', body);
    console.log('submitQuizAnswers response data:', data);

    if (
      !data ||
      !('code' in data) ||
      !('message' in data) ||
      !('status' in data) ||
      !('data' in data) ||
      !('timestamp' in data)
    ) {
      throw new Error('서버로부터 올바른 응답을 받지 못했습니다');
    }

    return data;
  } catch (error) {
    // 상세 에러 로깅
    const err: any = error;
    const status = err?.response?.status;
    const respData = err?.response?.data;
    console.error('submitQuizAnswers error:', status, respData ?? err?.message ?? err);
    const serverMsg =
      (respData && (respData.message || respData.error || respData.msg)) || err?.message;
    throw new Error(serverMsg || '퀴즈 제출 실패');
  }
}

export async function fetchQuizHistories(params?: {
  page?: number;
  size?: number;
  fromDate?: string;
  toDate?: string;
}): Promise<QuizHistoryResponse> {
  try {
    const queryParams = new URLSearchParams();
    if (params?.page) queryParams.append('page', params.page.toString());
    if (params?.size) queryParams.append('size', params.size.toString());
    if (params?.fromDate) queryParams.append('fromDate', params.fromDate);
    if (params?.toDate) queryParams.append('toDate', params.toDate);
    console.log('fetchQuizHistories queryParams:', queryParams.toString());
    const url = `/api/quizzes/histories${queryParams.toString() ? `?${queryParams.toString()}` : ''}`;
    const response = await GET<QuizHistoryResponse>(url);
    console.log('fetchQuizHistories response data:', response);
    return response;
  } catch (error) {
    throw new Error(
      '퀴즈 히스토리 데이터를 가져오는 데 실패했습니다: ' +
        (error instanceof Error ? error.message : String(error)),
    );
  }
}
