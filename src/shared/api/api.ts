import { useAuthStore } from '../stores/useAuthStore';

// src/shared/api/api.ts
export const BACK_URL = import.meta.env.VITE_BACK_URL;

// accessToken 포함 요청

export const requestWithAuth = async (
  method: string,
  url: string,
  body?: any,
): Promise<Response> => {
  let token = localStorage.getItem('accessToken');

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
  };
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`${BACK_URL}${url}`, {
    method,
    headers,
    credentials: 'include', // refresh용 쿠키 필요시 포함
    body: body ? JSON.stringify(body) : undefined,
  });

  // accessToken 만료 시 → refresh 시도 후 재요청
  if (res.status === 401) {
    const refreshed = await refreshToken();
    if (refreshed) {
      token = localStorage.getItem('accessToken');
      headers.Authorization = `Bearer ${token}`;
      return fetch(`${BACK_URL}${url}`, {
        method,
        headers,
        credentials: 'include',
        body: body ? JSON.stringify(body) : undefined,
      });
    }
    useAuthStore.getState().setIsLoggedIn(false);
  }

  return res;
};

// accessToken 재발급
const refreshToken = async (): Promise<boolean> => {
  try {
    const res = await fetch(`${BACK_URL}/auth/refresh`, {
      method: 'POST',
      credentials: 'include', // 쿠키 포함 (refreshToken)
    });

    if (res.ok) {
      const data = await res.json();
      localStorage.setItem('accessToken', data.accessToken);
      useAuthStore.getState().setIsLoggedIn(true);
      return true;
    } else {
      localStorage.removeItem('accessToken');
      useAuthStore.getState().setIsLoggedIn(false);
      return false;
    }
  } catch (err) {
    console.error('refreshToken 실패:', err);
    useAuthStore.getState().setIsLoggedIn(false);
    return false;
  }
};
export const logoutRequest = async () => {
  const token = localStorage.getItem('accessToken');
  try {
    await fetch(`${BACK_URL}/auth/logout`, {
      method: 'POST',
      credentials: 'include', // 쿠키 전송 필수
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
    });
  } catch (err) {
    console.error('로그아웃 요청 실패:', err);
  } finally {
    localStorage.removeItem('accessToken');
    useAuthStore.getState().setIsLoggedIn(false);
  }
};

// 실제 사용하는 메서드 함수들
export const get = (url: string) => requestWithAuth('GET', url);
export const post = (url: string, body?: any) => requestWithAuth('POST', url, body);
export const put = (url: string, body?: any) => requestWithAuth('PUT', url, body);
export const del = (url: string) => requestWithAuth('DELETE', url);
export const patch = (url: string, body?: any) => requestWithAuth('PATCH', url, body);
