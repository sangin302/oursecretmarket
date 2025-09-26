// src\features\my\types\Trade.ts

export interface TradeItem {
  tradeId: number;
  userId: number;
  title: string;
  ssal: number;
  totalSsal: number;
  tradeType: string;
  createdAt: string;
}

export interface TradeListData {
  trades: TradeItem[];
  pagination: Pagination;
}

export interface TradeListResponse {
  code: string;
  message: string;
  status: number;
  data: TradeListData;
  timestamp: string;
}

export interface TradeListRequestParams {
  page: number;
  type?: string;
  pageSize: number;
  fromDate?: string;
  toDate?: string;
}

export interface PostListRequestParams {
  fromDate?: string;
  toDate?: string;
  type?: string;
  page?: number;
  size?: number;
}

export interface Product {
  productId: number;
  userId: number;
  name: string;
  thumbnailImage: string | null;
  type: string;
  category: string;
  price: number;
  boolSold: boolean;
  adTierId: number | null;
  fromDate: string | null;
  toDate: string | null;
  createdAt: string;
}

export interface Pagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface ProductListResponse {
  products: Product[];
  pagination: Pagination;
}

export interface ApiResponse<T> {
  code: string;
  message: string;
  status: number;
  data: T;
  timestamp: string;
}

export interface Tax {
  amount: number;
  bracket: string;
  createdAt: string;
}

export interface TaxHistoryData {
  taxes: Tax[];
  pagination: Pagination;
}

export interface TaxHistoryResponse {
  code: string; // "TAX_HISTORY_SUCCESS"
  message: string; // "세금 내역 조회를 성공했습니다."
  status: number; // 200
  data: TaxHistoryData;
  timestamp: string; // ISO 날짜 문자열
}
