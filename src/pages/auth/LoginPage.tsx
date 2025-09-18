// src/pages/auth/LoginPage.tsx
import SigninForm from '../../features/auth/components/SigninForm';

const LoginPage = () => {
  return (
  <div className="flex items-center justify-center bg-gradient-to-r from-white to-green-200 pt-[var(--navbar-h,64px)] min-h-screen">
    <div
      style={{
        maxWidth: 600,
        margin: 'auto',
        padding: 20,
        paddingTop: 'calc(var(--navbar-h, 64px) + 20px)',
        width: '100%'
      }}
    >
      <SigninForm />
    </div>
  </div>

  );
};

export default LoginPage;
