export interface SchoolRankingItem {
  schoolId: number;
  name: string;
  city: string;
  totalTax: number;
}

export interface SchoolRankingData {
  items: SchoolRankingItem[];
}

export interface SchoolRankingResponse {
  code: string;
  message: string;
  status: number;
  timestamp: string;
  data: SchoolRankingData;
}
