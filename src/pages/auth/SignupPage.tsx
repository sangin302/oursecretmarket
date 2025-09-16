// src/pages/auth/SignupPage.tsx
import React from 'react';
import SignUpForm from '../../features/auth/components/SginupForm';

const SignupPage: React.FC = () => {
  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-r from-white to-green-200 pt-[var(--navbar-h,64px)]">
      <SignUpForm />
    </div>
  );
};

export default SignupPage;
