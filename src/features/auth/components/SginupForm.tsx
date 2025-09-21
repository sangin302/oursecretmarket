import React, { useState, useEffect } from 'react';
import type { FormEvent } from 'react';
import type {
  SignupRequest,
  School,
  SchoolSearchResponse,
} from '../../../features/auth/types/SignupRequest';
import { checkNicknameDuplicate, searchSchools } from '../../auth/services/authService';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import kakaoLogo from '../../../assets/images/auth/kakao-logo.png';
import InputText from '../../../components/atoms/InputText';
import { Button } from '../../../components/atoms/Button';
import { KakaoOAuthService } from '../services/kakaoOAuth';
import { ToastDock } from '../../../components/blocks/ToastDock';

const BACK_URL = import.meta.env.VITE_BACK_URL;

const SignUpForm: React.FC = () => {
  const [gender, setGender] = useState<'male' | 'female' | ''>('');
  const [, setIsActive] = useState(false);
  const [errors, setErrors] = useState({
    email: '',
    nickname: '',
    name: '',
    password: '',
    passwordConfirm: '',
    schoolName: '',
    grade: '',
    className: '',
    general: '',
  });

  const [successMessages, setSuccessMessages] = useState({
    nickname: '',
  });

  const [showKakaoSuccessToast, setShowKakaoSuccessToast] = useState(false);
  const [showSignupSuccessToast, setShowSignupSuccessToast] = useState(false);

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

  // 카카오 OAuth 콜백 처리
  useEffect(() => {
    const handleKakaoCallback = async () => {
      // URL 쿼리 파라미터에서 카카오 정보 확인
      const urlParams = new URLSearchParams(window.location.search);
      const kakaoInfoParam = urlParams.get('kakaoInfo');
      const fromParam = urlParams.get('from');

      // 카카오 콜백에서 온 경우
      if (kakaoInfoParam && fromParam === 'kakao') {
        try {
          const kakaoInfo = JSON.parse(decodeURIComponent(kakaoInfoParam));

          // 폼 데이터에 카카오 정보 자동 입력
          setFormData((prev) => ({
            ...prev,
            name: kakaoInfo.name || kakaoInfo.nickname || '',
            email: kakaoInfo.email || '',
            nickname: kakaoInfo.nickname || kakaoInfo.name || '',
            imageUrl: kakaoInfo.profileImage || kakaoInfo.profile_image_url || prev.imageUrl,
          }));

          setShowKakaoSuccessToast(true);
          setTimeout(() => setShowKakaoSuccessToast(false), 3000);

          // URL에서 쿼리 파라미터 제거
          window.history.replaceState({}, document.title, window.location.pathname);
          return;
        } catch (error) {
          console.error('카카오 정보 파싱 오류:', error);
          setErrors((prev) => ({
            ...prev,
            general: '카카오 정보 처리 중 오류가 발생했습니다.',
          }));
        }
      }

      const authCode = KakaoOAuthService.getAuthCodeFromUrl();
      const userInfo = KakaoOAuthService.getUserInfoFromUrl();
      const state = KakaoOAuthService.getStateFromUrl();
      const error = KakaoOAuthService.getErrorFromUrl();

      if (error) {
        console.error('카카오 OAuth 오류:', error);
        setErrors((prev) => ({
          ...prev,
          general: `카카오 로그인 오류: ${error.error_description || error.error}`,
        }));
        return;
      }

      // URL에서 직접 사용자 정보를 받은 경우 (백엔드에서 리다이렉트)
      if (userInfo && state === 'signup') {
        try {
          // 폼 데이터에 카카오 정보 자동 입력
          setFormData((prev) => ({
            ...prev,
            name: userInfo.name || userInfo.nickname || '',
            email: userInfo.email || '',
            nickname: userInfo.nickname || userInfo.name || '',
            imageUrl: userInfo.profileImage || userInfo.profile_image_url || prev.imageUrl,
          }));

          setShowKakaoSuccessToast(true);
          setTimeout(() => setShowKakaoSuccessToast(false), 3000);

          // URL에서 쿼리 파라미터 제거
          window.history.replaceState({}, document.title, window.location.pathname);
        } catch (error) {
          console.error('카카오 사용자 정보 처리 오류:', error);
          setErrors((prev) => ({
            ...prev,
            general: '카카오 사용자 정보 처리 중 오류가 발생했습니다.',
          }));
        }
        return;
      }

      // 인가 코드를 받은 경우 서버로 전송
      if (authCode) {
        try {
          // 서버를 통해 카카오 회원가입 정보 조회
          const kakaoData = await KakaoOAuthService.processKakaoSignup(authCode);

          if (kakaoData && kakaoData.data) {
            const userData = kakaoData.data;

            // 폼 데이터에 카카오 정보 자동 입력
            setFormData((prev) => ({
              ...prev,
              name: userData.name || userData.nickname || '',
              email: userData.email || '',
              nickname: userData.nickname || userData.name || '',
              imageUrl: userData.profileImage || prev.imageUrl,
            }));

            setShowKakaoSuccessToast(true);
            setTimeout(() => setShowKakaoSuccessToast(false), 3000);
          }
        } catch (error) {
          console.error('카카오 OAuth 처리 오류:', error);
          setErrors((prev) => ({ ...prev, general: '카카오 로그인 처리 중 오류가 발생했습니다.' }));
        } finally {
          // URL에서 쿼리 파라미터 제거
          window.history.replaceState({}, document.title, window.location.pathname);
        }
      }
    };

    handleKakaoCallback();
  }, []);

  const handleChange = (field: keyof SignupRequest, value: string | boolean | number) => {
    const newFormData = { ...formData, [field]: value };
    setFormData(newFormData);

    // 입력 시 해당 필드의 에러 메시지 제거 (특정 필드만)
    const errorFields = [
      'email',
      'nickname',
      'name',
      'password',
      'passwordConfirm',
      'schoolName',
      'className',
    ] as const;
    if (errorFields.includes(field as any)) {
      setErrors((prev) => ({ ...prev, [field as keyof typeof errors]: '' }));
    }
    // 닉네임 필드 입력 시 성공 메시지도 제거
    if (field === 'nickname') {
      setSuccessMessages((prev) => ({ ...prev, nickname: '' }));
    }

    // 비밀번호 확인 실시간 검증
    if (field === 'passwordConfirm' || field === 'password') {
      const password = field === 'password' ? (value as string) : formData.password;
      const passwordConfirm =
        field === 'passwordConfirm' ? (value as string) : formData.passwordConfirm;

      if (passwordConfirm && password !== passwordConfirm) {
        setErrors((prev) => ({ ...prev, passwordConfirm: '비밀번호가 일치하지 않습니다.' }));
      } else if (passwordConfirm && password === passwordConfirm) {
        setErrors((prev) => ({ ...prev, passwordConfirm: '' }));
      }
    }
  };

  const handleNicknameCheck = async () => {
    if (!formData.nickname) {
      setErrors((prev) => ({ ...prev, nickname: '닉네임을 입력해주세요.' }));
      return;
    }
    try {
      const result = await checkNicknameDuplicate({ nickname: formData.nickname });
      if (result.isDuplicate) {
        setErrors((prev) => ({ ...prev, nickname: '이미 사용 중인 닉네임입니다.' }));
        setSuccessMessages((prev) => ({ ...prev, nickname: '' }));
        setIsActive(false);
      } else {
        setErrors((prev) => ({ ...prev, nickname: '' }));
        setSuccessMessages((prev) => ({ ...prev, nickname: '사용 가능한 닉네임입니다.' }));
        setIsActive(true);
        setTimeout(() => {
          setSuccessMessages((prev) => ({ ...prev, nickname: '' }));
        }, 3000);
      }
    } catch (error) {
      console.error(error);
      setErrors((prev) => ({
        ...prev,
        nickname: '닉네임 중복 검사 중 오류가 발생했습니다. 다시 시도해주세요.',
      }));
      setSuccessMessages((prev) => ({ ...prev, nickname: '' }));
      setIsActive(false);
    }
  };

  const handleSchoolSearch = async () => {
    if (!formData.schoolName) {
      setErrors((prev) => ({ ...prev, schoolName: '학교 이름을 입력해주세요.' }));
      return;
    }
    try {
      const response: SchoolSearchResponse = await searchSchools(formData.schoolName);
      const schools = Array.isArray(response.data.items) ? response.data.items : [];

      if (schools.length > 0) {
        setSchoolResults(schools);
        setSelectedSchoolId(null); // 선택 초기화
        setErrors((prev) => ({ ...prev, schoolName: '' }));
      } else {
        setSchoolResults([]);
        setSelectedSchoolId(null);
        setErrors((prev) => ({ ...prev, schoolName: '검색 결과가 없습니다.' }));
      }
    } catch (error) {
      console.error(error);
      setErrors((prev) => ({ ...prev, schoolName: '학교 검색 중 오류가 발생했습니다.' }));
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

    // 모든 에러 초기화
    const newErrors = {
      email: '',
      nickname: '',
      name: '',
      password: '',
      passwordConfirm: '',
      schoolName: '',
      grade: '',
      className: '',
      general: '',
    };

    // 유효성 검사
    if (!formData.email) {
      newErrors.email = '이메일을 입력해주세요.';
    } else if (!formData.email.includes('@')) {
      newErrors.email = '올바른 이메일 형식을 입력해주세요.';
    }

    if (!formData.nickname) {
      newErrors.nickname = '닉네임을 입력해주세요.';
    }

    if (!formData.name) {
      newErrors.name = '이름을 입력해주세요.';
    }

    if (!formData.password) {
      newErrors.password = '비밀번호를 입력해주세요.';
    } else if (formData.password.length < 8) {
      newErrors.password = '비밀번호는 최소 8자 이상이어야 합니다.';
    }

    if (!formData.passwordConfirm) {
      newErrors.passwordConfirm = '비밀번호 확인을 입력해주세요.';
    } else if (formData.password !== formData.passwordConfirm) {
      newErrors.passwordConfirm = '비밀번호가 일치하지 않습니다.';
    }

    if (!formData.schoolName) {
      newErrors.schoolName = '학교를 선택해주세요.';
    }

    if (!formData.className) {
      newErrors.className = '반을 입력해주세요.';
    }

    if (!gender) {
      newErrors.general = '성별을 선택해주세요.';
    }

    if (!formData.agreePrivacy || !formData.agreeTerms) {
      newErrors.general = '약관에 동의해주세요.';
    }

    // 에러가 있으면 표시하고 중단
    if (Object.values(newErrors).some((error) => error)) {
      setErrors(newErrors);
      return;
    }

    try {
      await axios.post(`${BACK_URL}/api/users`, formData);
      // 회원가입 성공 토스트 메시지 띄우기
      setShowSignupSuccessToast(true);

      // 2초 후 로그인 페이지로 이동
      setTimeout(() => {
        navigate('/login');
      }, 2000);
    } catch (error) {
      console.error(error);
      setErrors((prev) => ({
        ...prev,
        general: '서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.',
      }));
    }
  };

  const handleKakaoSignup = () => {
    KakaoOAuthService.signup();
  };

  return (
    <>
      <ToastDock
        open={showKakaoSuccessToast}
        variant="success"
        message="카카오 정보를 가져왔습니다. 추가 정보를 입력해주세요."
        onClose={() => setShowKakaoSuccessToast(false)}
      />

      <ToastDock
        open={showSignupSuccessToast}
        variant="success"
        message="회원가입이 완료되었습니다."
        onClose={() => setShowSignupSuccessToast(false)}
      />

      <form
        onSubmit={handleSubmit}
        className="screen-h mx-auto flex w-full max-w-xl flex-col gap-6 p-10"
        noValidate
      >
        {/* 타이틀 및 안내문구 */}
        <h2 className="text-3xl font-bold tracking-tight text-gray-900">회원가입</h2>

        {/* 성별 버튼 */}
        <div className="flex items-center gap-4">
          <span className="mr-2 font-semibold text-gray-700">
            성별<sup className="text-red-500">*</sup>
          </span>
          <Button
            type="button"
            onClick={() => setGender('male')}
            variant={gender === 'male' ? 'primary' : 'ghost'}
            rounded="full"
            size="lg"
            className="h-[52px] flex-1 font-bold"
          >
            남자
          </Button>
          <Button
            type="button"
            onClick={() => setGender('female')}
            variant={gender === 'female' ? 'primary' : 'ghost'}
            rounded="full"
            size="lg"
            className="h-[52px] flex-1 font-bold"
          >
            여자
          </Button>
        </div>

        {/* 이메일 입력 */}
        <div>
          <InputText
            id="email"
            type="email"
            label="이메일"
            size="lg"
            value={formData.email}
            onChange={(e) => handleChange('email', e.target.value)}
            placeholder="이메일을 입력하세요"
            required
            errorMessage={errors.email}
          />
        </div>

        {/* 닉네임 입력과 중복 확인 버튼 */}
        <div className="flex items-start gap-2">
          <div className="flex-1">
            <InputText
              id="nickname"
              type="text"
              label="닉네임"
              size="lg"
              value={formData.nickname}
              onChange={(e) => handleChange('nickname', e.target.value)}
              placeholder="한글/영문/숫자 1~30자로 입력하세요"
              required
              errorMessage={errors.nickname}
              successMessage={successMessages.nickname}
            />
          </div>
          <Button
            type="button"
            variant="primary"
            rounded="full"
            size="lg"
            onClick={handleNicknameCheck}
            className="mt-7 h-[52px] whitespace-nowrap font-bold"
          >
            중복 확인
          </Button>
        </div>

        {/* 이름 입력 */}
        <div>
          <InputText
            id="name"
            type="text"
            label="이름"
            size="lg"
            value={formData.name}
            onChange={(e) => handleChange('name', e.target.value)}
            placeholder="한글 2~30자로 입력하세요"
            required
            errorMessage={errors.name}
          />
        </div>

        {/* 비밀번호 입력 */}
        <div>
          <InputText
            id="password"
            type="password"
            label="비밀번호"
            size="lg"
            value={formData.password}
            onChange={(e) => handleChange('password', e.target.value)}
            placeholder="최소 8자 이상 입력해주세요"
            required
            errorMessage={errors.password}
          />
        </div>

        {/* 비밀번호 확인 입력 */}
        <div>
          <InputText
            id="passwordConfirm"
            type="password"
            label="비밀번호 확인"
            size="lg"
            value={formData.passwordConfirm}
            onChange={(e) => handleChange('passwordConfirm', e.target.value)}
            placeholder="비밀번호를 다시 입력해주세요"
            required
            errorMessage={errors.passwordConfirm}
          />
        </div>

        {/* 학교 이름 입력과 검색 버튼 */}
        <div className="flex items-start gap-2">
          <div className="flex-1">
            <InputText
              id="schoolName"
              type="text"
              label="학교 이름"
              size="lg"
              value={formData.schoolName}
              onChange={(e) => handleChange('schoolName', e.target.value)}
              placeholder="학교 이름을 검색해주세요"
              required
              errorMessage={errors.schoolName}
            />
          </div>
          <Button
            type="button"
            variant="primary"
            rounded="full"
            size="lg"
            onClick={handleSchoolSearch}
            className="mt-7 h-[52px] whitespace-nowrap font-bold"
          >
            검색
          </Button>
        </div>

        {/* 학교 검색 결과 */}
        {schoolResults.length > 0 && (
          <div className="max-h-40 overflow-y-auto rounded-lg border border-gray-200 bg-white">
            {schoolResults.map((school) => (
              <div
                key={school.schoolId}
                onClick={() => onSelectSchool(school)}
                className={`cursor-pointer border-b border-gray-100 p-3 text-sm transition last:border-b-0 hover:bg-gray-50 ${
                  selectedSchoolId === school.schoolId
                    ? 'bg-green-50 text-green-800'
                    : 'text-gray-700'
                }`}
              >
                <div className="font-medium">{school.name}</div>
                {school.city && <div className="text-xs text-gray-500">({school.city})</div>}
              </div>
            ))}
          </div>
        )}

        {/* 학년과 반 입력 같은 줄 배치 */}
        <div className="flex gap-4">
          <div className="flex-1">
            <InputText
              id="grade"
              type="number"
              label="학년"
              size="lg"
              value={formData.grade.toString()}
              onChange={(e) => handleChange('grade', Number(e.target.value))}
              placeholder="학년을 입력하세요"
              required
            />
          </div>
          <div className="flex-1">
            <InputText
              id="className"
              type="text"
              label="반"
              size="lg"
              value={formData.className}
              onChange={(e) => handleChange('className', e.target.value)}
              placeholder="반을 입력하세요"
              required
              errorMessage={errors.className}
            />
          </div>
        </div>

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

        {/* 일반적인 에러 메시지 (성별, 약관, 서버 에러 등) */}
        {errors.general && <div className="mt-1 text-sm text-red-500">{errors.general}</div>}

        {/* 회원가입 버튼 */}
        <Button
          type="submit"
          variant="primary"
          rounded="full"
          size="lg"
          className="mt-4 h-[52px] w-full py-3 font-bold"
        >
          회원가입
        </Button>

        {/* 구분선 */}
        <div className="flex items-center">
          <div className="flex-grow border-t border-gray-200" />
          <span className="mx-2 text-sm text-gray-400">또는</span>
          <div className="flex-grow border-t border-gray-200" />
        </div>

        {/* 소셜 로그인 (카카오) */}
        <button
          type="button"
          className="mt-2 flex h-[52px] w-full items-center justify-center gap-2 rounded-full border border-gray-300 bg-yellow-300 py-3 text-lg font-bold text-gray-800 shadow-sm transition hover:bg-yellow-400"
          onClick={handleKakaoSignup}
        >
          <img src={kakaoLogo} alt="카카오" className="h-6 w-6" />
          카카오로 회원가입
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
