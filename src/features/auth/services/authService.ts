// features/auth/services/authService.ts
import { POST, GET } from '../../../shared/api/api';
import type {
  SignupRequest,
  NicknameDuplicateRequest,
  NicknameDuplicateResponse,
  SchoolSearchResponse,
  School,
} from '../../auth/types/SignupRequest';
import type { SigninRequest, SigninResponse } from '../../auth/types/SigninRequest';

// 회원가입 API
export async function signupApi(data: SignupRequest) {
  return await POST<SignupRequest, { success: boolean; message?: string }>('/api/users', data);
}

// 닉네임 중복 검사 API
export async function checkNicknameDuplicate(
  data: NicknameDuplicateRequest,
): Promise<NicknameDuplicateResponse> {
  const result = await POST<NicknameDuplicateRequest, NicknameDuplicateResponse>(
    '/api/users/nicknames',
    data,
  );
  console.log(`result ${JSON.stringify(result)}`);
  return result;
}

// 학교 검색 API
export async function searchSchools(query: string): Promise<SchoolSearchResponse> {
  return await GET<SchoolSearchResponse>(`/api/users/schools?name=${encodeURIComponent(query)}`);
}

export async function getSchoolId(schoolId: number): Promise<School> {
  return await GET<School>(`/api/users/schools/${schoolId}`);
}

// 사용자 로그인 API
export async function signinApi(data: SigninRequest): Promise<SigninResponse> {
  return await POST<SigninRequest, SigninResponse>('/api/auth/sign-in', data);
}

// Kakao OAuth 로그인 API
export async function kakaoSigninApi(authCode: string): Promise<SigninResponse> {
  return await POST<{ code: string }, SigninResponse>('/api/auth/kakao/sign-in', {
    code: authCode,
  });
}
