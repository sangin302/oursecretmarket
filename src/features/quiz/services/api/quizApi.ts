// src\features\quiz\services\api\quizApi.ts

import axios from 'axios';
import type { DailyQuizResponse } from '../../types/QuizQuestion';

const BASE_URL = import.meta.env.VITE_BACK_URL ?? '';

export async function fetchDailyQuizzes(token?: string): Promise<DailyQuizResponse> {
  try {
    const response = await axios.get<DailyQuizResponse>(`${BASE_URL}/api/quizzes/daily`, {
      headers: {
        Authorization: `Bearer ${token ?? ''}`, // 없으면 빈 문자열
      },
    });
    return response.data;
  } catch (error) {
    throw new Error(
      '퀴즈 데이터를 가져오는 데 실패했습니다: ' +
        (error instanceof Error ? error.message : String(error)),
    );
  }
}
