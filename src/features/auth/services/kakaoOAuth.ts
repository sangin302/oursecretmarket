// Kakao OAuth 서비스 (Spring Security OAuth2 사용)
export class KakaoOAuthService {
  private static readonly BACK_URL =
    import.meta.env.VITE_BACK_URL || 'https://api.fintech-osm.store';

  /**
   * 백엔드 OAuth2 엔드포인트로 리다이렉트 (로그인/회원가입 공통)
   */
  static login(): void {
    const authUrl = `${this.BACK_URL}/oauth2/authorization/kakao`;
    console.log('카카오 OAuth2 URL:', authUrl);
    window.location.href = authUrl;
  }

  /**
   * 회원가입도 동일한 OAuth2 엔드포인트 사용
   */
  static signup(): void {
    this.login(); // 동일한 엔드포인트 사용
  }

  /**
   * URL에서 signupToken 추출
   */
  static getSignupTokenFromUrl(): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('signupToken');
  }

  /**
   * URL에서 access token 추출 (로그인 성공 시)
   */
  static getAccessTokenFromUrl(): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('accessToken');
  }

  /**
   * 에러 정보 추출
   */
  static getErrorFromUrl(): { error: string; error_description?: string } | null {
    const urlParams = new URLSearchParams(window.location.search);
    const error = urlParams.get('error');

    if (error) {
      return {
        error,
        error_description: urlParams.get('error_description') || undefined,
      };
    }

    return null;
  }
}
