// JWT 디코딩 유틸리티

export interface JWTPayload {
  sub: string; // 이메일
  providerId: string; // 카카오 ID
  provider: string; // "KAKAO"
  imageUrl: string; // 프로필 이미지 URL
  exp: number; // 만료 시간
  [key: string]: any; // 추가 필드들
}

/**
 * JWT 토큰을 디코딩하여 페이로드 반환
 */
export function decodeJWT(token: string): JWTPayload | null {
  try {
    // JWT는 header.payload.signature로 구성
    const parts = token.split('.');
    if (parts.length !== 3) {
      throw new Error('Invalid JWT format');
    }

    // Base64 URL 디코딩
    const payload = parts[1];
    const decodedPayload = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));

    return JSON.parse(decodedPayload) as JWTPayload;
  } catch (error) {
    console.error('JWT 디코딩 실패:', error);
    return null;
  }
}

/**
 * JWT 토큰이 만료되었는지 확인
 */
export function isJWTExpired(token: string): boolean {
  const payload = decodeJWT(token);
  if (!payload || !payload.exp) {
    return true;
  }

  const currentTime = Math.floor(Date.now() / 1000);
  return payload.exp < currentTime;
}

/**
 * JWT 토큰에서 사용자 정보 추출
 */
export function extractUserInfoFromJWT(token: string) {
  const payload = decodeJWT(token);
  if (!payload) {
    return null;
  }

  return {
    email: payload.sub, // JWT의 sub를 email로 매핑
    provider: payload.provider, // JWT의 provider를 그대로 사용
    imageUrl: payload.imageUrl, // JWT의 imageUrl을 그대로 사용
    providerId: payload.providerId, // 추가 정보
    // 카카오 정보를 회원가입 폼에 맞게 변환
    name: '', // JWT에 이름 정보가 없으므로 빈 값
    nickname: '', // JWT에 닉네임 정보가 없으므로 빈 값
  };
}
