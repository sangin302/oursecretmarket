import React, { useState } from 'react';
import type { FormEvent } from 'react';
import type { SignupRequest } from '../../../features/auth/types/SignupRequest';
import { checkNicknameDuplicate } from '../../auth/services/authService';
// import { signupApi, checkNicknameDuplicate } from '../../auth/services/authService';
import axios from 'axios';

const BACK_URL = import.meta.env.VITE_BACK_URL;

const SignUpForm: React.FC = () => {
  const [gender, setGender] = useState<'male' | 'female' | ''>('');
  const [formData, setFormData] = useState<SignupRequest>({
    name: '',
    email: '',
    nickname: '',
    password: '',
    passwordConfirm: '',
    schoolName: '',
    grade: 1,
    className: '',
    agreePrivacy: false,
    agreeTerms: false,
    imageUrl:
      'https://img.freepik.com/free-vector/graident-ai-robot-vectorart_78370-4114.jpg?semt=ais_incoming&w=740&q=80',
  });

  const handleChange = (field: keyof SignupRequest, value: string | number | boolean) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
  };

  // 닉네임 중복 검사 함수
  const handleNicknameCheck = async () => {
    if (!formData.nickname) {
      alert('닉네임을 입력해주세요.');
      return;
    }
    try {
      const result = await checkNicknameDuplicate({ nickname: formData.nickname });
      if (result.isDuplicate) {
        alert('이미 사용 중인 닉네임입니다.');
      } else {
        alert('사용 가능한 닉네임입니다.');
      }
    } catch (error) {
      console.error(error);
      alert('닉네임 중복 검사 중 오류가 발생했습니다. 다시 시도해주세요.');
    }
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    console.log('제출 데이터:', formData);
    if (!formData.email.includes('@')) {
      alert('이메일 형식을 확인하세요.');
      return;
    }
    if (formData.password !== formData.passwordConfirm) {
      alert('비밀번호가 일치하지 않습니다.');
      return;
    }
    if (!gender) {
      alert('성별을 선택해주세요.');
      return;
    }
    if (!formData.agreePrivacy || !formData.agreeTerms) {
      alert('약관에 동의해주세요.');
      return;
    }
    console.log('try 이전입니다.');
    try {
      //   const response = await signupApi(formData);
      console.log(`BACK_URL : ${BACK_URL}`);
      const response = await axios.post(`${BACK_URL}/api/users`, formData);
      console.log(`response : ${JSON.stringify(response)}`);
      //   if (response.success) {
      //     alert('회원가입이 성공적으로 완료되었습니다!');
      //     // 예: 페이지 이동 등 추가 처리
      //   } else {
      //     alert(`회원가입 실패: ${response.message ?? '알 수 없는 오류'}`);
      //   }
    } catch (error) {
      console.error(error);
      alert('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
    }
  };

  return (
    <>
      <form
        onSubmit={handleSubmit}
        className="mx-auto flex w-full max-w-xl flex-col gap-6 rounded-xl bg-white bg-opacity-80 p-10 shadow-lg"
        noValidate
      >
        {/* 타이틀 및 안내문구 */}
        <div>
          <h2 className="mb-1 text-3xl font-extrabold tracking-tight text-gray-900">회원가입</h2>
          <div className="mb-3 font-medium text-gray-600">
            우비장에 오신걸 환영합니다! <br />
            이메일과 비밀번호를 입력하여 로그인하세요!
          </div>
        </div>

        {/* 소셜 로그인 */}
        <button
          type="button"
          className="flex w-full items-center justify-center gap-2 rounded-md border border-gray-300 bg-gray-100 py-3 font-semibold text-gray-900 shadow-sm hover:bg-gray-200"
        >
          <img src="/images/google-icon.svg" alt="Google" className="h-5 w-5" />
          카카오로 회원가입
        </button>

        {/* 구분선 */}
        <div className="flex items-center">
          <div className="flex-grow border-t border-gray-200" />
          <span className="mx-2 text-sm text-gray-400">또는</span>
          <div className="flex-grow border-t border-gray-200" />
        </div>

        {/* 성별 버튼 */}
        <div className="flex items-center gap-4">
          <span className="mr-2 font-semibold text-gray-600">
            성별<sup className="text-red-500">*</sup>
          </span>
          <button
            type="button"
            onClick={() => setGender('male')}
            className={`flex-1 rounded-md border py-3 font-bold transition ${
              gender === 'male'
                ? 'border-green-200 bg-green-200 text-green-900'
                : 'border-gray-300 bg-white text-gray-700'
            }`}
          >
            남자
          </button>
          <button
            type="button"
            onClick={() => setGender('female')}
            className={`flex-1 rounded-md border py-3 font-bold transition ${
              gender === 'female'
                ? 'border-green-200 bg-green-200 text-green-900'
                : 'border-gray-300 bg-white text-gray-700'
            }`}
          >
            여자
          </button>
        </div>

        {/* 이메일 입력 */}
        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            이메일<sup className="text-red-500">*</sup>
          </label>
          <input
            type="email"
            value={formData.email}
            onChange={(e) => handleChange('email', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
            placeholder="이메일을 입력하세요."
            required
          />
        </div>

        {/* 닉네임 입력과 중복 확인 버튼 */}
        <div className="flex items-center gap-2">
          <div className="flex-grow">
            <label className="mb-1 block font-semibold text-gray-700">
              닉네임<sup className="text-red-500">*</sup>
            </label>
            <input
              type="text"
              value={formData.nickname}
              onChange={(e) => handleChange('nickname', e.target.value)}
              className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
              placeholder="닉네임을 입력하세요"
              required
            />
          </div>
          <button
            type="button"
            onClick={handleNicknameCheck}
            className="rounded-md bg-green-400 px-4 py-3 text-white hover:bg-green-500"
          >
            중복 확인
          </button>
        </div>

        {/* 나머지 입력 필드 */}
        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            이름<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.name}
            onChange={(e) => handleChange('name', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
            placeholder="이름을 입력하세요."
            required
          />
        </div>

        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            비밀번호<sup className="text-red-500">*</sup>
          </label>
          <input
            type="password"
            value={formData.password}
            onChange={(e) => handleChange('password', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg text-black outline-none focus:ring-2 focus:ring-green-300"
            required
          />
        </div>

        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            비밀번호 확인<sup className="text-red-500">*</sup>
          </label>
          <input
            type="password"
            value={formData.passwordConfirm}
            onChange={(e) => handleChange('passwordConfirm', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg text-black outline-none focus:ring-2 focus:ring-green-300"
            required
          />
        </div>

        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            학교 이름<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.schoolName}
            onChange={(e) => handleChange('schoolName', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
            placeholder="학교 이름을 검색해주세요."
            required
          />
        </div>

        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            학년<sup className="text-red-500">*</sup>
          </label>
          <input
            type="number"
            min={1}
            max={3}
            value={formData.grade}
            onChange={(e) => handleChange('grade', Number(e.target.value))}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
            required
          />
        </div>

        <div>
          <label className="mb-1 block font-semibold text-gray-700">
            반<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.className}
            onChange={(e) => handleChange('className', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-4 py-3 text-lg outline-none focus:ring-2 focus:ring-green-300"
            placeholder="10"
            required
          />
        </div>

        <div className="mt-2 flex items-center gap-3">
          <input
            type="checkbox"
            checked={formData.agreePrivacy}
            onChange={(e) => handleChange('agreePrivacy', e.target.checked)}
            id="agreePrivacy"
            required
          />
          <label htmlFor="agreePrivacy" className="text-gray-700">
            개인정보 보호 정책에 동의합니다.<sup className="text-red-500">*</sup>
          </label>
        </div>

        <div className="flex items-center gap-3">
          <input
            type="checkbox"
            checked={formData.agreeTerms}
            onChange={(e) => handleChange('agreeTerms', e.target.checked)}
            id="agreeTerms"
            required
          />
          <label htmlFor="agreeTerms" className="text-gray-700">
            이용 약관에 동의합니다.<sup className="text-red-500">*</sup>
          </label>
        </div>

        <button
          type="submit"
          className="mt-4 w-full rounded-md bg-green-400 py-3 text-lg font-extrabold text-white transition hover:bg-green-500"
        >
          회원가입
        </button>
      </form>

      <style>
        {`
          input[type="password"] {
            color: black;
            -webkit-text-security: disc;
          }
        `}
      </style>
    </>
  );
};

export default SignUpForm;
