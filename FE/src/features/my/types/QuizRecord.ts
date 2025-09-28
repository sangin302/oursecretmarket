export interface DailySummary {
  solvedAt: string; // 퀴즈를 푼 날짜, 예: "2025-09-23"
  totalScore: number; // 총 점수, 예: 100
}

export interface Pagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface QuizRecordData {
  displayFromDate: string;
  displayToDate: string;
  dailySummaries: DailySummary[];
  pagination: Pagination;
}

export interface QuizRecordResponse {
  code: string;
  message: string;
  status: number;
  data: QuizRecordData;
  timestamp: string;
}
