import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { KakaoOAuthService } from '../../features/auth/services/kakaoOAuth';
import { kakaoSigninApi } from '../../features/auth/services/authService';
import { useLoginInfoStore } from '../../features/auth/stores/useLoginInfoStore';

export function KakaoCallbackPage() {
  const navigate = useNavigate();
  const { login } = useLoginInfoStore();

  useEffect(() => {
    const handleKakaoCallback = async () => {
      try {
        // 에러 체크
        const error = KakaoOAuthService.getErrorFromUrl();
        if (error) {
          console.error('Kakao OAuth 에러:', error);
          navigate('/login?error=kakao_auth_failed');
          return;
        }

        // 인가 코드 가져오기
        const authCode = KakaoOAuthService.getAuthCodeFromUrl();
        if (!authCode) {
          navigate('/login?error=no_auth_code');
          return;
        }

        // 백엔드로 인가 코드 전송하여 로그인 처리
        try {
          const response = await kakaoSigninApi(authCode);

          if (response.data?.accessToken) {
            // 로그인 성공 - 토큰 저장 및 사용자 정보 조회
            await login(response.data.accessToken);
            navigate('/');
          } else {
            console.error('Kakao 로그인 실패:', response);
            navigate('/login?error=kakao_login_failed');
          }
        } catch (loginError: any) {
          // 로그인 실패 시 카카오 사용자 정보를 가져와서 회원가입으로 이동
          console.log('로그인 실패, 회원가입 플로우 시작:', loginError);

          try {
            // 카카오 사용자 정보 조회
            const kakaoUserInfo = await KakaoOAuthService.processKakaoSignup(authCode);

            if (kakaoUserInfo) {
              // 회원가입 페이지로 카카오 정보와 함께 이동
              const params = new URLSearchParams({
                kakaoInfo: JSON.stringify(kakaoUserInfo),
                from: 'kakao',
              });
              navigate(`/signup?${params.toString()}`);
            } else {
              console.error('카카오 사용자 정보 조회 실패');
              navigate('/login?error=kakao_userinfo_failed');
            }
          } catch (signupError) {
            console.error('카카오 회원가입 정보 조회 중 오류:', signupError);
            navigate('/login?error=kakao_signup_info_failed');
          }
        }
      } catch (error: any) {
        console.error('Kakao 콜백 처리 중 오류:', error);

        // 상세한 에러 정보 로깅
        const errorMessage = error?.message || 'unknown';
        const errorCode = error?.response?.status || 'no_status';
        console.log('Error details:', { errorMessage, errorCode, fullError: error });

        // authorization_request_not_found 같은 특정 에러 처리
        if (errorMessage.includes('authorization_request_not_found')) {
          navigate('/login?error=auth_expired');
        } else {
          navigate('/login?error=kakao_callback_error');
        }
      }
    };

    handleKakaoCallback();
  }, [navigate, login]);

  return (
    <div className="flex min-h-screen items-center justify-center">
      <div className="text-center">
        <div className="mb-4 text-lg">카카오 로그인 처리 중...</div>
        <div className="mx-auto h-8 w-8 animate-spin rounded-full border-b-2 border-blue-600"></div>
      </div>
    </div>
  );
}
