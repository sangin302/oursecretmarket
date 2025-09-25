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

export interface Pagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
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
  pageSize: number;
  fromDate?: string;
  toDate?: string;
}

export interface PostListRequestParams {
  userId: number;
  page?: number;
  pageSize?: number;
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
