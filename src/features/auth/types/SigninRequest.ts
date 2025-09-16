// 로그인 요청 타입
export interface SigninRequest {
  email: string;
  password: string;
}

// 로그인 응답 타입
export interface SigninResponse {
  code: string;                // 예: 'SIGN_IN_SUCCESS', 'SIGN_IN_FAIL'
  message?: string;
  status?: number;
  data?: {
    accessToken?: string;
    refreshToken?: string;
    // 기타 필요한 필드 추가
  };
}
