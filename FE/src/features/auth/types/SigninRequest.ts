// 로그인 요청 타입
export interface SigninRequest {
  email: string;
  password: string;
}

// 로그인 응답 타입
export interface SigninResponse {
  code: string; // 예: 'SIGN_IN_SUCCESS', 'SIGN_IN_FAIL'
  message?: string;
  status?: number;
  data?: {
    accessToken?: string;
    refreshToken?: string;
    user?: {
      id: number;
      nickname: string;
      grade: number;
      class: string;
      schoolId: number;
      ssal: number;
      accumulatedSsal: number;
      quizStreak: number;
      boolActive: boolean;
      boolBlocked: boolean;
      createdAt?: string | null;
      updatedAt?: string | null;
      deletedAt?: string | null;
      blockExpiredAt?: string | null;
      blockStartedAt?: string | null;
    };
  };
}
