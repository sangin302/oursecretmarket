// src/features/auth/types/user.model.ts
export type UserSummaryApi = {
  id?: number;
  name?: string;
  email?: string;
  nickname: string;
  grade?: number;
  ssal: number;
  className?: string;
  imageUrl?: string;
  accumulatedSsal?: number;
  quizStreak?: number;
  schoolName?: string;
  schoolCity?: string;
  schoolStudentsNum?: number;
  schoolTotalTax?: number;
};

export interface UserSummary {
  id: number;
  nickname: string;
  imageUrl?: string;
  ssal: number;
}
