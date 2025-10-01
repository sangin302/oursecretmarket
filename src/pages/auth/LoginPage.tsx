// src/pages/auth/LoginPage.tsx
import { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import SigninForm from '../../features/auth/components/SigninForm';
import { ToastDock } from '../../components/blocks/ToastDock';
import { useLoginInfoStore } from '../../features/auth/stores/useLoginInfoStore';

const LoginPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const state = (location.state as { from?: string } | null) || null;
  const [showToast, setShowToast] = useState(false);
  const { isLoggedIn } = useLoginInfoStore();

  useEffect(() => {
    // 이미 로그인되어 있으면 마이페이지로 이동
    if (isLoggedIn) {
      navigate('/mypage', { replace: true });
      return;
    }

    // 다른 페이지에서 리다이렉트되어 온 경우 토스트 메시지 표시
    if (state?.from) {
      setShowToast(true);
    }
  }, [state, isLoggedIn, navigate]);

  return (
    <>
      <ToastDock
        open={showToast}
        variant="warning"
        message="로그인 후 이용해 주세요"
        onClose={() => setShowToast(false)}
      />

      <div className="min-h-screen bg-gradient-to-r from-white to-green-200 pt-[var(--navbar-h,64px)]">
        <div
          style={{
            maxWidth: 600,
            margin: '0 auto',
            padding: 20,
            width: '100%',
          }}
          className="flex items-center justify-center"
        >
          <div className="w-full">
            {/* 필요 시 제목 노출 */}
            {/* <h1 className="mb-4 text-center text-2xl font-bold">로그인</h1> */}
            <SigninForm />
          </div>
        </div>
      </div>
    </>
  );
};

export default LoginPage;
