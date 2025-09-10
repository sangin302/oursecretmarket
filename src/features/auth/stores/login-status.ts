// src/features/auth/stores/login-status.ts
import { create } from 'zustand';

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
  user: { name: '싸피얼짱', ssal: 100000, avatarUrl: '' },
  login: (u) => set({ user: u }),
  logout: () => set({ user: undefined }),
}));
