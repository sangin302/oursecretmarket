// src/features/quiz/types/QuizQuestion.ts
export interface News {
  id: number;
  title: string;
  body: string;
  summary: string;
  newsUrl: string;
  imageURL: string;
  newsDate: string;
}

export type RawQuizType =
  | 'OBJECTIVE'
  | 'SUBJECTIVE'
  | 'MULTIPLE_CHOICE'
  | 'MCQ'
  | 'CHOICE'
  | 'SHORT'
  | string;

export type QuizType = 'OBJECTIVE' | 'SUBJECTIVE'; // 내부 표준

/** API에서 그대로 오는 원본 형태(키/타입이 제각각일 수 있음) */
export interface ApiQuiz {
  id?: number | string;
  quizId?: number | string;
  questionId?: number | string;
  _id?: number | string;

  question: string;
  type: RawQuizType;
  ssal: number;
  answer: string;
  choiceList: string[] | string | null;
  explanation: string;
  news: News;
}

/** 화면/로직에서 쓰기 편하게 표준화한 내부 타입 */
export interface Quiz {
  id: number;
  question: string;
  type: QuizType;
  ssal: number;
  answer: string;
  choices: string[];
  explanation: string;
  news: News;
}

/** 퀴즈 완료 화면 Props (단일 정의로 통일) */
export interface QuizEndProps {
  // QuizEnd는 현재 ApiQuiz 원본 배열을 그대로 받습니다.
  questions: ApiQuiz[];
  // 문제 인덱스별 사용자의 선택(객관식: number 인덱스, 주관식: string)
  selectedAnswers: Record<number, number | string>;
  correctness: boolean[];
  elapsedSeconds: number;
  onRetry?: () => void;
  onBack?: () => void;
}

/** 일일 퀴즈 응답 */
export interface DailyQuizResponse {
  code: string;
  message: string;
  status: number;
  data: {
    quizzes: ApiQuiz[];
  };
}

// 서버 제출에 사용하는 최소 필드
export interface QuizSubmitResultItem {
  quizId: number;
  quizAnswer: string;
  userAnswer: string;
  boolCorrect: boolean;
  earnedSsal: number;
}

export interface QuizSubmitRequestBody {
  results: QuizSubmitResultItem[];
}

export interface QuizSubmitResponseData {
  totalEarnedSsal: number;
  correctCount: number;
  totalCount: number;
}

export interface QuizSubmitResponse {
  code: string;
  message: string;
  status: number;
  data: QuizSubmitResponseData;
  timestamp: string;
}

// 퀴즈 히스토리 관련 타입
export interface DailySummary {
  solvedAt: string;
  totalScore: number;
}

export interface QuizHistoryPagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface QuizHistoryData {
  displayFromDate: string | null;
  displayToDate: string | null;
  dailySummaries: DailySummary[];
  pagination: QuizHistoryPagination;
}

export interface QuizHistoryResponse {
  code: string;
  message: string;
  status: number;
  data: QuizHistoryData;
  timestamp: string;
}
