// src/features/auth/components/SigninForm.tsx
import React, { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { signinApi } from '../../auth/services/authService';
import InputText from '../../../components/atoms/InputText';
import { Button } from '../../../components/atoms/Button';
import { useLoginInfoStore } from '../stores/useLoginInfoStore';

// 카카오 아이콘을 정적 import (vite/webpack 모두 안전)
import kakaoLogo from '../../../assets/images/auth/카카오이미지-removebg-preview.png';

const SigninForm: React.FC = () => {
  const [email, setEmail] = useState<string>('');
  const [password, setPassword] = useState<string>('');
  const navigate = useNavigate();
  const { login } = useLoginInfoStore();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      const response = await signinApi({ email, password });

      if (response.code === 'SIGN_IN_SUCCESS') {
        const token = response.data?.accessToken;
        if (token) {
          await login(token);
          alert('로그인 성공! 메인 페이지로 이동합니다.');
          navigate('/');
        } else {
          alert('로그인 응답에 토큰이 없습니다. 관리자에게 문의하세요.');
        }
      } else {
        alert(`로그인 실패: ${response.message ?? '알 수 없는 오류'}`);
      }
    } catch (error: any) {
      console.error('서버 호출 중 에러 발생:', error);
      if (error.response?.status === 401) {
        alert('이메일 또는 비밀번호가 잘못되었습니다.');
      } else if (error.response?.status >= 500) {
        alert('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
      } else if (error.code === 'NETWORK_ERROR' || !error.response) {
        alert('네트워크 연결을 확인해주세요.');
      } else {
        alert(`로그인 실패: ${error.response?.data?.message || '알 수 없는 오류가 발생했습니다.'}`);
      }
    }
  };

  return (
    <>
      <form
        onSubmit={handleSubmit}
        method="POST"
        action="/api/auth/sign-in"
        className="screen-h flex w-full max-w-xl flex-col gap-6"
      >
        <div className="mb-5">
          <div className="text-3xl font-bold tracking-tight text-gray-900">로그인</div>
        </div>

        {/* 이메일 */}
        <div>
          <label htmlFor="email" className="mb-1 block font-bold text-gray-800">
            이메일*
          </label>
          <InputText
            id="email"
            size="lg"
            type="email"
            placeholder="이메일을 입력해주세요"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        {/* 비밀번호 */}
        <div>
          <label htmlFor="pw" className="mb-1 block font-bold text-gray-800">
            비밀번호*
          </label>
          <InputText
            id="pw"
            size="lg"
            type="password"
            placeholder="●●●●●●●●"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        {/* 보조 액션 */}
        <div className="-mb-3 mt-1 flex items-center justify-end">
          <Link to="/reset-password" className="text-sm font-semibold text-red-400 hover:underline">
            Forgot password?
          </Link>
        </div>

        {/* 구분선 */}
        <div className="my-2 flex items-center">
          <div className="flex-grow border-t border-gray-200" />
          <span className="mx-3 text-sm text-gray-400">또는</span>
          <div className="flex-grow border-t border-gray-200" />
        </div>

        {/* 소셜 로그인 (카카오) */}
        <button
          type="button"
          className="mt-2 flex w-full items-center justify-center gap-2 rounded-md border border-gray-300 bg-white py-3 font-semibold text-gray-800 shadow-sm transition hover:bg-gray-50"
          // onClick={handleKakaoLogin} // 실제 연동 시 연결
        >
          <img src={kakaoLogo} alt="카카오" className="h-6 w-6" />
          카카오로 로그인
        </button>

        {/* 제출 버튼 */}
        <Button size="lg" type="submit" className="mt-3">
          로그인
        </Button>

        {/* 회원가입 링크 */}
        <div className="mt-3 text-center text-sm text-gray-700">
          아직 계정이 없으신가요?{' '}
          <Link to="/signup" className="font-bold text-blue-600 hover:underline">
            회원가입
          </Link>
        </div>
      </form>

      <style>
        {`
          input[type="password"] {
            font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI",
              Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
            color: black;
            -webkit-text-security: disc;
          }
          /* 이메일 placeholder만 얇게 */
          input#email::placeholder { font-weight: 100; }
        `}
      </style>
    </>
  );
};

export default SigninForm;
