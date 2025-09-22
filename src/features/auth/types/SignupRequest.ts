// types/SignupRequest.ts

export interface SignupRequest {
  name: string; // 이름
  email: string; // 이메일 주소
  nickname: string; // 별명
  password: string; // 비밀번호
  passwordConfirm: string; // 비밀번호 확인
  schoolId: number | null; // 학교 이름
  schoolName: string;
  grade: number; // 학년
  className: string; // 반(클래스 이름/번호)
  provider?: string; // LOCAL OR KAKAO
  agreePrivacy: boolean; // 개인정보 보호 동의
  agreeTerms: boolean; // 이용약관 동의
  imageUrl: string; // 프로필 이미지 URL
}

// 닉네임 중복 검사 요청 타입
export interface NicknameDuplicateRequest {
  nickname: string;
}

// 닉네임 중복 검사 응답 타입
export interface NicknameDuplicateResponse {
  isDuplicate: boolean;
}

// 학교 검색 응답 타입
// 단일 학교 정보 타입
export interface School {
  schoolId: number | null;
  name: string;
  city?: string;
  level?: string;
}

// 학교 검색 응답 전체 타입
export interface SchoolSearchResponse {
  code: string;
  message: string;
  status: number;
  timestamp: string;
  data: {
    items: School[];
  };
}
