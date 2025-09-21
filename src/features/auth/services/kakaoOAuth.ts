// Kakao OAuth 서비스
export class KakaoOAuthService {
  private static readonly CLIENT_ID = import.meta.env.VITE_KAKAO_CLIENT_ID;
  private static readonly REDIRECT_URI = import.meta.env.VITE_KAKAO_REDIRECT_URI;
  private static readonly AUTHORIZATION_URI = import.meta.env.VITE_KAKAO_AUTHORIZATION_URI;

  /**
   * Kakao 로그인 페이지로 리다이렉트 (로그인용)
   */
  static login(): void {
    if (!this.CLIENT_ID || !this.REDIRECT_URI) {
      console.error('Kakao OAuth 환경변수가 설정되지 않았습니다.');
      alert('카카오 로그인 설정이 올바르지 않습니다.');
      return;
    }

    const state = `login_${Date.now()}_${Math.random().toString(36).substring(2)}`;
    const params = new URLSearchParams({
      client_id: this.CLIENT_ID,
      redirect_uri: this.REDIRECT_URI,
      response_type: 'code',
      scope: 'profile_image,account_email,name',
      state: state, // 고유한 state 값
    });

    const authUrl = `${this.AUTHORIZATION_URI}?${params.toString()}`;
    window.location.href = authUrl;
  }

  /**
   * Kakao 회원가입 페이지로 리다이렉트 (회원가입용)
   */
  static signup(): void {
    if (!this.CLIENT_ID) {
      console.error('Kakao OAuth 환경변수가 설정되지 않았습니다.');
      alert('카카오 로그인 설정이 올바르지 않습니다.');
      return;
    }

    // 회원가입용 별도 리다이렉트 URI
    // const signupRedirectUri = `${window.location.origin}/signup`;

    const state = `signup_${Date.now()}_${Math.random().toString(36).substring(2)}`;
    const params = new URLSearchParams({
      client_id: this.CLIENT_ID,
      redirect_uri: this.REDIRECT_URI,
      response_type: 'code',
      scope: 'profile_image,account_email,name',
      state: state, // 고유한 state 값
    });

    const authUrl = `${this.AUTHORIZATION_URI}?${params.toString()}`;
    window.location.href = authUrl;
  }

  /**
   * 카카오 회원가입용 사용자 정보 조회
   */
  static async processKakaoSignup(code: string): Promise<any> {
    try {
      const BACK_URL = import.meta.env.VITE_BACK_URL;
      // const signupRedirectUri = `${window.location.origin}/signup`;

      const response = await fetch(`${BACK_URL}/api/auth/sign-up`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          code: code,
          redirect_uri: this.REDIRECT_URI,
        }),
      });

      if (!response.ok) {
        const errorData = await response.text();
        throw new Error(`카카오 회원가입 정보 조회 실패: ${response.status} - ${errorData}`);
      }

      return await response.json();
    } catch (error) {
      console.error('카카오 회원가입 정보 조회 오류:', error);
      throw error;
    }
  }

  /**
   * 서버를 통해 카카오 로그인 처리
   */
  static async processKakaoAuth(code: string): Promise<any> {
    try {
      const BACK_URL = import.meta.env.VITE_BACK_URL || 'https://api.fintech-osm.store';

      const response = await fetch(`${BACK_URL}/api/auth/kakao/callback`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          code: code,
          redirect_uri: this.REDIRECT_URI,
        }),
      });

      if (!response.ok) {
        const errorData = await response.text();
        throw new Error(`카카오 인증 처리 실패: ${response.status} - ${errorData}`);
      }

      return await response.json();
    } catch (error) {
      console.error('카카오 인증 처리 오류:', error);
      throw error;
    }
  }

  /**
   * 인가 코드에서 토큰 정보 추출
   */
  static getAuthCodeFromUrl(): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('code');
  }

  /**
   * URL에서 사용자 정보 추출 및 디코딩
   */
  static getUserInfoFromUrl(): any | null {
    try {
      const urlParams = new URLSearchParams(window.location.search);
      const userInfoParam = urlParams.get('userInfo');

      if (!userInfoParam) {
        return null;
      }

      // URL 디코딩 후 JSON 파싱
      const decodedUserInfo = decodeURIComponent(userInfoParam);

      return JSON.parse(decodedUserInfo);
    } catch (error) {
      console.error('사용자 정보 디코딩 오류:', error);
      return null;
    }
  }

  /**
   * URL에서 state 정보 추출
   */
  static getStateFromUrl(): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('state');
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
