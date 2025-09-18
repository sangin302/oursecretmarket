import React, { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { signinApi } from '../../auth/services/authService';

const SigninForm: React.FC = () => {
  const [email, setEmail] = useState<string>('');
  const [password, setPassword] = useState<string>('');
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    console.log('로그인 요청 시작', { email, password });

    try {
      const response = await signinApi({ email, password });

      console.log('API 응답 받음', response);

      if (response.code === 'SIGN_IN_SUCCESS') {
        console.log('로그인 성공:', response.message);
        alert('로그인 성공! 메인 페이지로 이동합니다.');
        navigate('/'); // 성공 시 메인 페이지 이동
      } else {
        console.log('로그인 실패:', response.message);
        alert(`로그인 실패: ${response.message ?? '알 수 없는 오류'}`);
      }
    } catch (error) {
      console.error('서버 호출 중 에러 발생:', error);
      alert('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
    }
  };

  return (
    <>
      <form
        onSubmit={handleSubmit}
        className="screen-h flex w-full max-w-xl flex-col gap-6"
      >
        <div className="mb-5">
          <div className="text-3xl font-bold tracking-tight text-gray-900">로그인</div>
        </div>

        <div>
          <label htmlFor="email" className="mb-1 block font-bold text-gray-800">
            이메일*
          </label>
          <input
            id="email"
            type="email"
            placeholder="이메일 입력해주세요."
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-md outline-none placeholder-gray-400"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div>
          <label htmlFor="pw" className="mb-1 block font-bold text-gray-800">
            비밀번호*
          </label>
          <input
            id="pw"
            type="password"
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-md outline-none placeholder-gray-400"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        <div className="my-2 flex items-center">
          <div className="flex-grow border-t border-gray-200" />
          <span className="mx-3 text-sm text-gray-400">또는</span>
          <div className="flex-grow border-t border-gray-200" />
        </div>

        <button
          type="button"
          className="mt-2 flex w-full items-center justify-center gap-2 rounded-md border border-gray-300 bg-white py-3 font-semibold text-gray-800 shadow-sm hover:bg-gray-50"
        >
          <img
            src="src/assets/images/auth/카카오이미지-removebg-preview.png"
            alt="카카오"
            className="h-6 w-6"
          />
          카카오로 로그인
        </button>

        <div className="-mb-3 mt-1 flex items-center justify-end">
          <Link to="/reset-password" className="text-sm font-semibold text-red-400 hover:underline">
            Forgot password?
          </Link>
        </div>

        <button
          type="submit"
          className="mt-3 w-full rounded-md bg-green-400 py-3 text-lg font-extrabold text-white transition hover:bg-green-500"
        >
          로그인
        </button>

        <div className="mt-3 text-center text-sm text-gray-700">
          이미 계정이 없으신가요?{' '}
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
          }
          input[type="password"] {
            color: black;
            -webkit-text-security: disc;
          }

          /* 이메일 입력 placeholder만 얇게 */
          input#email::placeholder {
          font-weight: 100;
          }

        `}
      </style>
    </>
  );
};

export default SigninForm;
