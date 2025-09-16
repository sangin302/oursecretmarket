// src/pages/auth/SignupPage.tsx
import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { post } from '../../shared/api/api';
import { useAuthStore } from '../../shared/stores/useAuthStore';

const HARD_USER = {
  name: '최상인',
  email: 'osm@example.com',
  nickname: '우갸갹',
  password: 'Abcdefg1!',
  passwordConfirm: 'Abcdefg1!',
  schoolName: '영일고등학교',
  grade: 3,
  className: '10',
  agreePrivacy: true,
  agreeTerms: true,
  imageUrl: 'https://cdn.yourdomain.com/profile.jpg',
};

export default function SignupPage() {
  const [status, setStatus] = useState('회원가입 준비 중…');
  const ran = useRef(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (ran.current) return;
    ran.current = true;

    (async () => {
      try {
        setStatus('회원가입 요청 중…');
        let res = await post('/api/users', HARD_USER);

        if (!res.ok && res.status !== 409) {
          const msg = await res.text().catch(() => '');
          throw new Error(`signup failed: ${res.status} ${msg}`);
        }

        setStatus(
          res.status === 409 ? '이미 존재하는 계정 — 로그인 시도…' : '회원가입 성공 — 로그인 시도…',
        );

        res = await post('/api/auth/sign-in', {
          email: HARD_USER.email,
          password: HARD_USER.password,
        });

        if (!res.ok) {
          const msg = await res.text().catch(() => '');
          throw new Error(`login failed: ${res.status} ${msg}`);
        }

        const data = await res.json().catch(() => ({}));
        if (data?.accessToken) {
          localStorage.setItem('accessToken', data.accessToken);
        }

        useAuthStore.getState().setIsLoggedIn(true);
        setStatus('완료! 홈으로 이동합니다…');

        // 필요시 원하는 경로로 변경
        navigate('/', { replace: true });
      } catch (e: any) {
        console.error(e);
        setStatus(`에러: ${e?.message ?? '요청 실패'}`);
        useAuthStore.getState().setIsLoggedIn(false);
      }
    })();
  }, [navigate]);

  return (
    <div style={{ padding: 16 }}>
      <p>{status}</p>
    </div>
  );
}
