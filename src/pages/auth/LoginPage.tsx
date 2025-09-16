// src/pages/auth/LoginPage.tsx
import SigninForm from '../../features/auth/components/SigninForm';

const LoginPage = () => {
  return (
    <div style={{ maxWidth: 400, margin: '0 auto', padding: 20, paddingTop: 'calc(var(--navbar-h, 64px) + 20px)' }}>
      <h1>로그인</h1>
      <SigninForm />
    </div>
  );
};

export default LoginPage;
