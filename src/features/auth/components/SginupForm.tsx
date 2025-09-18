import React, { useState } from 'react';
import type { FormEvent } from 'react';
import type {
  SignupRequest,
  School,
  SchoolSearchResponse,
} from '../../../features/auth/types/SignupRequest';
import { checkNicknameDuplicate, searchSchools } from '../../auth/services/authService';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

const BACK_URL = import.meta.env.VITE_BACK_URL || 'https://api.fintech-osm.store';

const SignUpForm: React.FC = () => {
  const [gender, setGender] = useState<'male' | 'female' | ''>('');
  const [, setIsActive] = useState(false);
  const [formData, setFormData] = useState<SignupRequest>({
    name: '',
    email: '',
    nickname: '',
    password: '',
    passwordConfirm: '',
    schoolId: null,
    schoolName: '',
    grade: 1,
    className: '',
    agreePrivacy: false,
    agreeTerms: false,
    imageUrl:
      'https://img.freepik.com/free-vector/graident-ai-robot-vectorart_78370-4114.jpg?semt=ais_incoming&w=740&q=80',
  });

  const [schoolResults, setSchoolResults] = useState<School[]>([]);
  const [selectedSchoolId, setSelectedSchoolId] = useState<number | null>(null);

  const handleChange = (field: keyof SignupRequest, value: string | boolean | number) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
  };

  const handleNicknameCheck = async () => {
    if (!formData.nickname) {
      alert('닉네임을 입력해주세요.');
      return;
    }
    try {
      const result = await checkNicknameDuplicate({ nickname: formData.nickname });
      if (result.isDuplicate) {
        alert('이미 사용 중인 닉네임입니다.');
        setIsActive(false);
      } else {
        alert('사용 가능한 닉네임입니다.');
        setIsActive(true);
      }
    } catch (error) {
      console.error(error);
      alert('닉네임 중복 검사 중 오류가 발생했습니다. 다시 시도해주세요.');
      setIsActive(false);
    }
  };

  const handleSchoolSearch = async () => {
    if (!formData.schoolName) {
      alert('학교 이름을 입력해주세요.');
      return;
    }
    try {
      const response: SchoolSearchResponse = await searchSchools(formData.schoolName);
      console.log(`response : ${JSON.stringify(response)}`);

      // response.data.items가 배열인지 우선 확인
      const schools = Array.isArray(response.data.items) ? response.data.items : [];

      if (schools.length > 0) {
        setSchoolResults(schools); // 검색 결과 리스트 업데이트
        setSelectedSchoolId(null); // 선택 초기화
      } else {
        setSchoolResults([]);
        setSelectedSchoolId(null);
        alert('검색 결과가 없습니다.');
      }
    } catch (error) {
      console.error(error);
      alert('학교 검색 중 오류가 발생했습니다.');
    }
  };

  const onSelectSchool = (school: School) => {
    setSelectedSchoolId(school.schoolId);
    setFormData((prev) => ({
      ...prev,
      schoolId: school.schoolId,
      schoolName: school.name,
    }));
  };

  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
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
    try {
      const response = await axios.post(`${BACK_URL}/api/users`, formData);
      console.log(`response : ${JSON.stringify(response)}`);

      // 회원가입 성공 모달 띄우기
      alert('회원가입이 완료되었습니다.');

      // 로그인 페이지로 이동 (예: "/login")
      navigate('/login');
    } catch (error) {
      console.error(error);
      alert('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
    }
  };
  return (
    <>
      <form
        onSubmit={handleSubmit}
        className="screen-h mx-auto flex w-full max-w-xl flex-col gap-6 p-10"
        noValidate
      >
        {/* 타이틀 및 안내문구 */}
        <h2 className="text-3xl font-bold tracking-tight text-gray-900">회원가입</h2>

        {/* 성별 버튼 */}
        <div className="flex items-center gap-4">
          <span className="mr-2 font-semibold text-gray-600">
            성별<sup className="text-red-500">*</sup>
          </span>
          <button
            type="button"
            onClick={() => setGender('male')}
            className={`flex-1 rounded-md border py-1 transition ${
              gender === 'male'
                ? 'border-green-200 bg-green-600 text-white'
                : 'border-gray-300 bg-white text-gray-700'
            }`}
          >
            남자
          </button>
          <button
            type="button"
            onClick={() => setGender('female')}
            className={`flex-1 rounded-md border py-1 transition ${
              gender === 'female'
                ? 'border-green-200 bg-green-600 text-white'
                : 'border-gray-300 bg-white text-gray-700'
            }`}
          >
            여자
          </button>
        </div>

        {/* 이메일 입력 */}
        <div className="flex items-center gap-4">
          <label htmlFor="email" className="whitespace-nowrap font-semibold text-gray-700">
            이메일<sup className="text-red-500">*</sup>
          </label>
          <input
            id="email"
            type="email"
            value={formData.email}
            onChange={(e) => handleChange('email', e.target.value)}
            className="flex-1 rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="이메일을 입력하세요."
            required
          />
        </div>

        {/* 닉네임 입력과 중복 확인 버튼 */}
        <div className="flex items-center gap-2">
          <label className="mb-1 block whitespace-nowrap font-semibold text-gray-700">
            닉네임<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.nickname}
            onChange={(e) => handleChange('nickname', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="닉네임을 입력하세요."
            required
          />
          <button
            type="button"
            className="w-40 rounded-md bg-green-600 py-1 text-white"
            onClick={handleNicknameCheck}
          >
            중복 확인
          </button>
        </div>

        {/* 이름 입력 */}
        <div className="flex items-center gap-4">
          <label className="mb-1 whitespace-nowrap font-semibold text-gray-700">
            이름<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.name}
            onChange={(e) => handleChange('name', e.target.value)}
            className="flex-1 rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="이름을 입력하세요."
            required
          />
        </div>

        {/* 비밀번호 입력 */}
        <div className="flex items-center gap-4">
          <label className="mb-1 whitespace-nowrap font-semibold text-gray-700">
            비밀번호<sup className="text-red-500">*</sup>
          </label>
          <input
            type="password"
            value={formData.password}
            onChange={(e) => handleChange('password', e.target.value)}
            className="flex-1 rounded-md border border-gray-300 px-2 py-2 text-sm text-black outline-none focus:ring-2 focus:ring-green-300"
            required
          />
        </div>

        {/* 비밀번호 확인 입력 */}
        <div className="flex items-center gap-4">
          <label className="mb-1 whitespace-nowrap font-semibold text-gray-700">
            비밀번호 확인<sup className="text-red-500">*</sup>
          </label>
          <input
            type="password"
            value={formData.passwordConfirm}
            onChange={(e) => handleChange('passwordConfirm', e.target.value)}
            className="flex-1 rounded-md border border-gray-300 px-2 py-2 text-sm text-black outline-none focus:ring-2 focus:ring-green-300"
            required
          />
        </div>

        {/* 학교 이름 입력과 검색 버튼 */}
        <div className="flex items-center gap-2">
          <label className="mb-1 block whitespace-nowrap font-semibold text-gray-700">
            학교 이름<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.schoolName}
            onChange={(e) => handleChange('schoolName', e.target.value)}
            className="flex-1 rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="학교 이름을 검색해주세요."
            required
          />
          <button
            type="button"
            className="rounded-md bg-green-600 px-6 py-1 text-white transition hover:bg-green-700"
            onClick={handleSchoolSearch}
          >
            검색
          </button>
        </div>

        <div>
          {schoolResults.map((school) => (
            <div
              key={school.schoolId}
              onClick={() => onSelectSchool(school)}
              style={{
                cursor: 'pointer',
                backgroundColor: selectedSchoolId === school.schoolId ? 'lightgray' : 'white',
                padding: '4px',
                marginTop: '2px',
                borderRadius: '4px',
              }}
            >
              {school.name} {school.city && `(${school.city})`}
            </div>
          ))}
        </div>

        {/* 학년과 반 입력 같은 줄 배치 */}
        <div className="flex items-center gap-4">
          <label className="mb-1 whitespace-nowrap font-semibold text-gray-700">
            학년<sup className="text-red-500">*</sup>
          </label>
          <input
            type="number"
            min={1}
            max={3}
            value={formData.grade}
            onChange={(e) => handleChange('grade', Number(e.target.value))}
            className="w-full rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="ex) 10"
            required
          />

          <label className="mb-1 whitespace-nowrap font-semibold text-gray-700">
            반<sup className="text-red-500">*</sup>
          </label>
          <input
            type="text"
            value={formData.className}
            onChange={(e) => handleChange('className', e.target.value)}
            className="w-full rounded-md border border-gray-300 px-2 py-2 text-sm placeholder-gray-400 outline-none"
            placeholder="ex) 10"
            required
          />
        </div>

        {/* 구분선 */}
        <div className="flex items-center">
          <div className="flex-grow border-t border-gray-200" />
          <span className="mx-2 text-sm text-gray-400">또는</span>
          <div className="flex-grow border-t border-gray-200" />
        </div>

        {/* 소셜 로그인 */}
        <button
          type="button"
          className="flex w-full items-center justify-center gap-2 rounded-md border border-gray-300 bg-white py-2 text-gray-900 shadow-sm hover:bg-gray-200"
        >
          <img
            src="src/assets/images/auth/카카오이미지-removebg-preview.png"
            alt="kakao"
            className="h-5 w-5"
          />
          카카오로 회원가입
        </button>

        {/* 개인정보 동의 */}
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

        {/* 이용 약관 동의 */}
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

        {/* 회원가입 버튼 */}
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
            font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI",
              Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
          }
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
