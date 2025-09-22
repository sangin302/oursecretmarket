// src/features/auth/stores/useLoginInfoStore.ts
import { create } from 'zustand';
import { GET } from '../../../shared/api/api';

type ApiResponse<T> = {
  code: string;
  message: string;
  status: number;
  data: T;
  timestamp: string;
};

// ── 백엔드 응답 원본 타입(필드명 그대로: accumulated_ssal)
type UserSummaryApi = {
  nickname: string;
  accumulated_ssal: number;
};

// ── 앱 내부에서 사용할 정규화 타입
export interface UserSummary {
  nickname: string;
  accumulatedSsal: number;
}

interface AuthState {
  isLoggedIn: boolean;
  hasChecked: boolean;
  userInfo: UserSummary | null;

  setIsLoggedIn: (value: boolean) => void;
  setUserInfo: (u: UserSummary | null) => void;
  login: (token: string) => Promise<void>;
  logout: () => void;

  checkLogin: () => Promise<void>;
}

/** API 응답을 UserSummary로 정규화 */
function normalizeUserMe(apiData: UserSummaryApi): UserSummary {
  return {
    nickname: String(apiData.nickname ?? ''),
    accumulatedSsal: Number(apiData.accumulated_ssal ?? 0),
  };
}

export const useLoginInfoStore = create<AuthState>((set) => ({
  isLoggedIn: false,
  hasChecked: false,
  userInfo: null,

  setIsLoggedIn: (value) => set({ isLoggedIn: value }),
  setUserInfo: (u) => set({ userInfo: u }),

  checkLogin: async () => {
    try {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        set({ isLoggedIn: false, userInfo: null, hasChecked: true });
        return;
      }

      const resp = await GET<ApiResponse<UserSummaryApi>>('/api/users/me/summary');
      const user = normalizeUserMe(resp.data);

      set({ isLoggedIn: true, userInfo: user, hasChecked: true });
    } catch (err) {
      console.error('checkLogin 실패:', err);
      set({ isLoggedIn: false, userInfo: null, hasChecked: true });
    }
  },

  login: async (token) => {
    try {
      localStorage.setItem('accessToken', token);
      // 토큰 저장 후 약간의 지연을 두어 localStorage 동기화 보장
      await new Promise((resolve) => setTimeout(resolve, 100));

      const resp = await GET<ApiResponse<UserSummaryApi>>('/api/users/me/summary');
      const user = normalizeUserMe(resp.data);

      set({ isLoggedIn: true, userInfo: user, hasChecked: true });
    } catch (err: any) {
      console.error('login 실패:', err);
      localStorage.removeItem('accessToken');
      set({ isLoggedIn: false, userInfo: null, hasChecked: true });
      throw err;
    }
  },

  logout: () => {
    localStorage.removeItem('accessToken');
    set({ isLoggedIn: false, userInfo: null, hasChecked: true });
  },
}));
