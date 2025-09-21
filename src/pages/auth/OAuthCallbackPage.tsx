import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { KakaoOAuthService } from '../../features/auth/services/kakaoOAuth';
import { useLoginInfoStore } from '../../features/auth/stores/useLoginInfoStore';
import { isJWTExpired } from '../../shared/utils/jwt';

export function OAuthCallbackPage() {
  const navigate = useNavigate();
  const { setToken } = useLoginInfoStore();

  useEffect(() => {
    const handleOAuthCallback = async () => {
      try {
        // 에러 체크
        const error = KakaoOAuthService.getErrorFromUrl();
        if (error) {
          console.error('OAuth 에러:', error);
          navigate('/login?error=oauth_failed');
          return;
        }

        // JWT token 확인 (신규 유저용 signupToken)
        const urlParams = new URLSearchParams(window.location.search);
        const token = urlParams.get('token');

        if (token) {
          console.log('JWT token 받음:', token);

          // JWT 토큰 만료 확인
          if (isJWTExpired(token)) {
            console.error('JWT 토큰이 만료되었습니다.');
            navigate('/login?error=token_expired');
            return;
          }

          console.log('신규 유저 - 회원가입 페이지로 이동');
          navigate(`/signup?token=${encodeURIComponent(token)}`);
          return;
        }

        // accessToken 확인 (기존 유저 로그인 성공)
        const accessToken = KakaoOAuthService.getAccessTokenFromUrl();
        if (accessToken) {
          console.log('기존 유저 로그인 성공');
          setToken(accessToken);
          navigate('/');
          return;
        }

        // 토큰이 없으면 에러
        console.error('OAuth 콜백에서 토큰을 찾을 수 없습니다.');
        navigate('/login?error=no_token');
      } catch (error) {
        console.error('OAuth 콜백 처리 중 오류:', error);
        navigate('/login?error=oauth_callback_error');
      }
    };

    handleOAuthCallback();
  }, [navigate, setToken]);

  return (
    <div className="flex min-h-screen items-center justify-center">
      <div className="text-center">
        <div className="mb-4 text-lg">OAuth 로그인 처리 중...</div>
        <div className="mx-auto h-8 w-8 animate-spin rounded-full border-b-2 border-blue-600"></div>
      </div>
    </div>
  );
}
