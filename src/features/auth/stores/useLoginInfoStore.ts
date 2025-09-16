// src/features/auth/stores/login-status.ts
import { create } from 'zustand';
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
export type User = {
  name: string;
  avatarUrl?: string;
  ssal: number;
};

type SessionState = {
  user?: User;
  login: (u: User) => void;
  logout: () => void;
};

export const useLoginStatusStore = create<SessionState>((set) => ({
  user: { name: HARDCODED_USER.nickname, ssal: HARDCODED_USER.ssal, avatarUrl: '' },
  login: (u) => set({ user: u }),
  logout: () => set({ user: undefined }),
}));
