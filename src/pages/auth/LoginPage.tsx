// src/pages/auth/LoginPage.tsx
import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../shared/stores/useAuthStore';
import axios from 'axios';
import { BACK_URL } from '../../shared/api/api';

const HARD_CRED = {
  email: 'osm@example.com',
  password: 'Abcdefg1!',
};

export default function LoginPage() {
  const [status, setStatus] = useState('자동 로그인 준비 중…');
  const ran = useRef(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (ran.current) return;
    ran.current = true;

    (async () => {
      try {
        setStatus('로그인 요청 중…');
        const res = await axios.post(`${BACK_URL}/api/auth/sign-in`, HARD_CRED);
        localStorage.setItem('accessToken', res.data.data.accessToken);
        console.log(`res : ${JSON.stringify(res.data)}`);
        if (res.status !== 200) {
          throw new Error(`login failed: ${res.status}`);
        }

        useAuthStore.getState().setIsLoggedIn(true);
        setStatus('로그인 완료! 홈으로 이동합니다…');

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
