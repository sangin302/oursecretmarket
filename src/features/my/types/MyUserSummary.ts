// my/types/MyUserSummary.ts

export interface UserSummaryResponse {
  code: string;
  message: string;
  status: number;
  data: UserSummaryData;
  timestamp: string;
}
 
export interface UserSummaryData {
  name: string;
  email: string;
  nickname: string;
  grade: number;
  ssal: number;
  className: string;
  imageUrl: string;
  accumulatedSsal: number;
  accumulatedTax: number;
  quizStreak: number;
  schoolName: string;
  schoolCity: string;
  schoolStudentsNum: number;
  schoolTotalTax: number;
}
