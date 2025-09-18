import React, { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { signinApi } from '../../auth/services/authService';
import InputText from '../../../components/atoms/InputText';
import { Button } from '../../../components/atoms/Button';
import { useLoginInfoStore } from '../stores/useLoginInfoStore';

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
    <form
      onSubmit={handleSubmit}
      className="mx-auto flex w-full max-w-md flex-col gap-6 rounded-xl bg-white bg-opacity-80 p-10 shadow-lg"
    >
      <div className="mb-2">
        <div className="mt-4 text-3xl font-extrabold text-gray-900">로그인</div>
        <div className="mt-1 font-medium text-gray-700">
          우비장에 오신걸 환영합니다!
          <br />
          이메일과 비밀번호를 입력하여 로그인하세요!
        </div>
      </div>

      <button
        type="button"
        className="mt-2 flex w-full items-center justify-center gap-2 rounded-md border border-gray-300 bg-white py-3 font-semibold text-gray-800 shadow-sm hover:bg-gray-50"
      >
        <img
          src="https://cdn.jsdelivr.net/gh/woorim960/woowahan-icon@main/icon/kakao.svg"
          alt="카카오"
          className="h-6 w-6"
        />
        카카오로 로그인
      </button>

      <div className="my-2 flex items-center">
        <div className="flex-grow border-t border-gray-200" />
        <span className="mx-3 text-sm text-gray-400">또는</span>
        <div className="flex-grow border-t border-gray-200" />
      </div>

      <div>
        <label htmlFor="email" className="mb-1 block font-bold text-gray-800">
          이메일*
        </label>
        <InputText
          id="email"
          size="lg"
          placeholder="Enter your email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
      </div>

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

      <div className="-mb-3 mt-1 flex items-center justify-end">
        <Link to="/reset-password" className="text-sm font-semibold text-red-400 hover:underline">
          Forgot password?
        </Link>
      </div>

      <Button size="lg" type="submit">
        로그인
      </Button>

      <div className="mt-3 text-center text-sm text-gray-700">
        이미 계정이 없으신가요?{' '}
        <Link to="/signup" className="font-bold text-blue-600 hover:underline">
          회원가입
        </Link>
      </div>
    </form>
  );
};

export default SigninForm;
