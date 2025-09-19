// Kakao OAuth 서비스
export class KakaoOAuthService {
  private static readonly CLIENT_ID = import.meta.env.VITE_KAKAO_CLIENT_ID;
  private static readonly REDIRECT_URI = import.meta.env.VITE_KAKAO_REDIRECT_URI;
  private static readonly KAKAO_AUTH_URL = 'https://kauth.kakao.com/oauth/authorize';

  /**
   * Kakao 로그인 페이지로 리다이렉트
   */
  static login(): void {
    const params = new URLSearchParams({
      client_id: this.CLIENT_ID,
      redirect_uri: this.REDIRECT_URI,
      response_type: 'code',
      scope: 'profile_nickname,profile_image,account_email',
    });

    const authUrl = `${this.KAKAO_AUTH_URL}?${params.toString()}`;
    window.location.href = authUrl;
  }

  /**
   * 인가 코드에서 토큰 정보 추출
   */
  static getAuthCodeFromUrl(): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('code');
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
