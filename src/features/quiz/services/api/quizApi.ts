// src\features\quiz\services\api\quizApi.ts

import type {
  DailyQuizResponse,
  QuizSubmitRequest,
  QuizSubmitResponse,
} from '../../types/QuizQuestion';
import { GET } from '../../../../shared/api/api';
import { POST } from '../../../../shared/api/api';

const BASE_URL = import.meta.env.VITE_BACK_URL ?? '';

export async function fetchDailyQuizzes(): Promise<DailyQuizResponse> {
  try {
    const response = await GET<DailyQuizResponse>(`${BASE_URL}/api/quizzes/daily`);
    return response;
  } catch (error) {
    throw new Error(
      '퀴즈 데이터를 가져오는 데 실패했습니다: ' +
        (error instanceof Error ? error.message : String(error)),
    );
  }
}

export async function submitQuizAnswers(answers: QuizSubmitRequest[]): Promise<QuizSubmitResponse> {
  try {
    console.log('submitQuizAnswers - request payload:', answers);

    const data = await POST('/api/quizzes/submit', answers);
    console.log('fetchDailyQuizzes response data:', data);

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

    return data as QuizSubmitResponse;
  } catch (error) {
    console.error('submitQuizAnswers error:', error);
    throw new Error('퀴즈 제출 실패');
  }
}
