export interface News {
  id: number;
  title: string;
  body: string;
  summary: string;
  newsUrl: string;
  imageURL: string;
  newsDate: string;
}

export interface Quiz {
  id: number;
  question: string;
  type: 'SUBJECTIVCE' | 'OBJECTIVE' | string; // API에 맞게 정확히 수정 필요
  ssal: number;
  answer: string;
  choiceList: string[] | string | null;
  explanation: string;
  news: News;
}

export interface DailyQuizResponse {
  code: string;
  message: string;
  status: number;
  data: {
    quizzes: Quiz[];
  };
}

// types/QuizQuestion.ts 등
export interface QuizEndProps {
  questions: Quiz[];
  selectedAnswers: { [key: number]: number | string };
  elapsedSeconds: number;
  onRetry?: () => void;
  onBack: () => void;
  correctness: boolean[]; // <-- 이 줄이 반드시 포함되어야 함!
}


// 퀴즈제출
export interface QuizSubmitRequest {
  quizId: number;
  quizAnswer: string;
  userAnswer: string;
  boolCorrect: boolean;
  earnedSsal: number;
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
