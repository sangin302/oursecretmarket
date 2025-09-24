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
