// src/pages/auth/LoginPage.tsx
import { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import SigninForm from '../../features/auth/components/SigninForm';
import { ToastDock } from '../../components/blocks/ToastDock';

const LoginPage = () => {
  const location = useLocation();
  const [showToast, setShowToast] = useState(false);

  useEffect(() => {
    // 다른 페이지에서 리다이렉트되어 온 경우 토스트 메시지 표시
    if (location.state?.from) {
      setShowToast(true);
    }
  }, [location.state]);

  return (
    <>
      <ToastDock
        open={showToast}
        variant="warning"
        message="로그인 후 이용해 주세요"
        onClose={() => setShowToast(false)}
      />
      <div
        style={{
          maxWidth: 400,
          margin: '0 auto',
          padding: 20,
          paddingTop: 'calc(var(--navbar-h, 64px) + 20px)',
        }}
      >
        <h1>로그인</h1>
        <SigninForm />
      </div>
    </>
  );
};

export default LoginPage;
