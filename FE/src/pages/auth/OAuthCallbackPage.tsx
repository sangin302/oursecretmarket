// src/pages/auth/OAuthCallbackPage.tsx
import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { KakaoOAuthService } from '../../features/auth/services/kakaoOAuth';
import { useLoginInfoStore } from '../../features/auth/stores/useLoginInfoStore';
import { isJWTExpired } from '../../shared/utils/jwt';

export function OAuthCallbackPage() {
  const navigate = useNavigate();
  const login = useLoginInfoStore((s) => s.login);

  useEffect(() => {
    const handleOAuthCallback = async () => {
      try {
        const error = KakaoOAuthService.getErrorFromUrl();
        if (error) {
          console.error('OAuth 에러:', error);
          navigate('/login?error=oauth_failed', { replace: true });
          return;
        }

        const urlParams = new URLSearchParams(window.location.search);
        const signupToken = urlParams.get('token');
        if (signupToken) {
          if (isJWTExpired(signupToken)) {
            console.error('JWT 토큰이 만료되었습니다.');
            navigate('/login?error=token_expired', { replace: true });
            return;
          }
          navigate(`/signup?token=${encodeURIComponent(signupToken)}`, { replace: true });
          return;
        }

        const accessToken =
          KakaoOAuthService.getAccessTokenFromUrl?.() ||
          new URLSearchParams(window.location.hash.replace(/^#/, '')).get('access_token');

        if (accessToken) {
          await login(accessToken);
          navigate('/', { replace: true });
          return;
        }

        navigate('/login?error=no_token', { replace: true });
      } catch (err) {
        console.error('OAuth 콜백 처리 중 오류:', err);
        navigate('/login?error=oauth_callback_error', { replace: true });
      }
    };

    handleOAuthCallback();
  }, [navigate, login]);

  return (
    <div className="flex min-h-screen items-center justify-center">
      <div className="text-center">
        <div className="mb-4 text-lg">OAuth 로그인 처리 중...</div>
        <div className="mx-auto h-8 w-8 animate-spin rounded-full border-b-2 border-blue-600"></div>
      </div>
    </div>
  );
}
