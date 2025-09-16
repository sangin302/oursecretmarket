// src/shared/stores/useAuthStore.ts
import { create } from 'zustand';
import { get, logoutRequest } from '../api/api';

/** 백엔드의 /api/user/me 응답을 담아둘 프로필 타입(스크린샷 기준) */
export interface UserProfile {
  id: number;
  nickname: string;
  grade: number;
  class: string;
  schoolId: number;
  ssal: number;
  accumulatedSsal: number;
  quizStreak: number;
  boolActive: boolean;
  boolBlocked: boolean;
  createdAt?: string | null;
  updatedAt?: string | null;
  deletedAt?: string | null;
  blockExpiredAt?: string | null;
  blockStartedAt?: string | null;
}

interface AuthState {
  isLoggedIn: boolean;
  hasChecked: boolean;
  userInfo: UserProfile | null;

  setIsLoggedIn: (value: boolean) => void;
  setUserInfo: (u: UserProfile | null) => void;

  /** 토큰이 있으면 /api/user/me 호출해서 로그인 상태/프로필 확인 */
  checkLogin: (opts?: { useMock?: boolean }) => Promise<void>;
  logout: () => void;
}

/** 스크린샷 값 기반 하드코드(필요 시 수정) */
export const HARDCODED_USER: UserProfile = {
  accumulatedSsal: 0,
  boolActive: true,
  boolBlocked: false,
  grade: 3,
  quizStreak: 0,
  schoolId: 1,
  ssal: 0,
  createdAt: '2025-09-15 12:34:50.468470',
  deletedAt: null,
  id: 1,
  updatedAt: '2025-09-15 12:34:50.468470',
  class: '10',
  nickname: '우갸갹',
  blockExpiredAt: null,
  blockStartedAt: null,
};

const toBool = (v: any) => {
  if (typeof v === 'boolean') return v;
  if (typeof v === 'number') return v === 1;
  if (typeof v === 'string') return v === '1' || v.toLowerCase() === 'true';
  return !!v;
};

/** snake_case 응답을 UserProfile로 정규화 */
function normalizeUserMe(raw: any): UserProfile {
  const r = raw?.data ?? raw?.content ?? raw ?? {};
  return {
    id: Number(r.id ?? 0),
    nickname: String(r.nickname ?? ''),
    grade: Number(r.grade ?? 0),
    class: String(r.className ?? r.class ?? ''), // class → className
    schoolId: Number(r.school_id ?? r.schoolId ?? 0),
    ssal: Number(r.ssal ?? 0),
    accumulatedSsal: Number(r.accumulated_ssal ?? r.accumulatedSsal ?? 0),
    quizStreak: Number(r.quiz_streak ?? r.quizStreak ?? 0),
    boolActive: toBool(r.bool_active ?? r.boolActive ?? false),
    boolBlocked: toBool(r.bool_blocked ?? r.boolBlocked ?? false),
    createdAt: r.created_at ?? r.createdAt ?? null,
    updatedAt: r.updated_at ?? r.updatedAt ?? null,
    deletedAt: r.deleted_at ?? r.deletedAt ?? null,
    blockExpiredAt: r.block_expired_at ?? r.blockExpiredAt ?? null,
    blockStartedAt: r.block_started_at ?? r.blockStartedAt ?? null,
  };
}

export const useAuthStore = create<AuthState>((set) => ({
  isLoggedIn: false,
  hasChecked: false,
  userInfo: null,

  setIsLoggedIn: (value) => set({ isLoggedIn: value }),
  setUserInfo: (u) => set({ userInfo: u }),

  checkLogin: async (opts) => {
    try {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        set({ isLoggedIn: false, userInfo: null, hasChecked: true });
        return;
      }

      // 옵션으로 하드코드 강제 적용 (또는 VITE_USE_MOCK_USER === 'true' 같은 플래그로도 가능)
      if (opts?.useMock /* || import.meta.env.VITE_USE_MOCK_USER === 'true' */) {
        set({ isLoggedIn: true, userInfo: HARDCODED_USER, hasChecked: true });
        return;
      }

      const res = await get('/api/user/me');
      if (!res.ok) {
        set({ isLoggedIn: false, userInfo: null, hasChecked: true });
        return;
      }

      const json = await res.json();
      const user = normalizeUserMe(json);

      set({ isLoggedIn: true, userInfo: user, hasChecked: true });
    } catch (err) {
      console.error('checkLogin 실패:', err);
      set({ isLoggedIn: false, userInfo: null, hasChecked: true });
    }
  },

  logout: () => {
    logoutRequest();
    localStorage.removeItem('accessToken');
    set({ isLoggedIn: false, userInfo: null, hasChecked: true });
  },
}));
