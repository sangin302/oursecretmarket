// src/features/products/types/products.model.ts

import type { ProductCategory } from './enum/product.category.enum';
import type { ProductType } from './enum/product.type.enum';

export type ProductSortBy = 'CREATED_AT' | 'PRICE' | 'UPDATED';
export type ProductOrder = 'ASC' | 'DESC';

// 상품 요청 타입
export interface Product {
  productId: string;
  name: string;
  text?: string;
  price: number;
  images?: string[];
  thumbnailImage?: string | null;
  category: ProductCategory | string;
  type: ProductType | string;
  createdAt: string;
  updatedAt?: string;
  boolSold?: boolean;
  // 마니또 전용 필드
  fromDate?: string | null;
  toDate?: string | null;
  seller?: {
    userId: string;
    nickname: string;
    grade: number;
    className: string;
    profileImage: string;
  };
}

// 상품 조회 응답 타입
export interface RawProduct {
  productId: number;
  userId: number;
  name: string;
  thumbnailImage: string | null;
  type: ProductType | string;
  category: ProductCategory | string;
  price: number;
  boolSold: boolean;
  adTierId: number | null;
  // 마니또 전용 필드
  fromDate?: string | null;
  toDate?: string | null;
  createdAt: string;
}

// 상품 목록 조회 요청 파라미터
export interface ProductsListParams {
  page?: number;
  size?: number;
  category?: ProductCategory | string;
  type?: ProductType | string;
  boolSold?: boolean;
  sortBy?: ProductSortBy;
  order?: ProductOrder;
}
// 상품 목록 조회 응답 타입
export interface ProductsPagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}
// 상품 목록 조회 응답 타입
export interface ProductsListResponse {
  code: string;
  message: string;
  status: number;
  data: {
    products: RawProduct[];
    pagination: ProductsPagination;
  };
  timestamp: string;
}

// 생성
export interface CreateProductRequest {
  name: string;
  text?: string;
  price: number;
  category: ProductCategory | string;
  type: ProductType | string;
  images?: string[] | File[];
  adTierId?: number;
}
export interface CreateProductResponse {
  productId: number;
  name: string;
  text?: string;
  images?: string[];
  type: ProductType | string;
  category: ProductCategory | string;
  price: number;
  adTierId: number;
  createdAt: string;
}

// 수정
export interface UpdateProductRequest {
  name?: string;
  text?: string;
  price?: number;
  category?: ProductCategory | string;
  type?: ProductType | string;
  images?: string[];
  adTierId?: number;
  // 마니또 전용 필드
  fromDate?: string; // yyyy-MM-dd
  toDate?: string; // yyyy-MM-dd
}

export interface UpdateProductResponse {
  code: string;
  message: string;
  status: number;
  data: {
    id: number;
    name: string;
    text?: string;
    imageUrl?: string[];
    type: ProductType | string;
    category: ProductCategory | string;
    price: number;
    boolSold: boolean;
    adTierId?: number;
    createdAt: string;
    updatedAt: string;
    deletedAt: string | null;
    userId: number;
    boolActive: boolean;
  };
  timestamp: string;
}

// 상품 상세 조회 응답 타입
export interface ProductDetailResponse {
  code: string;
  message: string;
  status: number;
  data: {
    productId: number;
    name: string;
    text?: string;
    images?: string[];
    type: ProductType | string;
    category: ProductCategory | string;
    price: number;
    boolSold: boolean;
    adTierId?: number;
    seller: {
      userId: number;
      nickname: string;
      grade: number;
      className: string;
      profileImage: string;
    };
    createdAt?: string;
    updatedAt?: string;
    deletedAt?: string | null;
    // 마니또 전용 필드
    fromDate?: string; // yyyy-MM-dd
    toDate?: string; // yyyy-MM-dd
  };
  timestamp: string;
}

// 예치금 타입
export interface DepositItem {
  depositId: number;
  userId?: number;
  nickname: string;
  imageUrl?: string;
  price: number;
  createdAt: string;
}

// UI에서 사용하는 정규화된 예치금 타입
export interface Deposit {
  id: string;
  nickname: string;
  amount: number;
  processed: boolean;
  createdAt: string;
}

// 예치금 목록 조회 응답 타입
export interface DepositsResponse {
  code: string;
  message: string;
  status: number;
  data: {
    deposits: DepositItem[];
    totalAmount: number;
    pagination: ProductsPagination;
  };
  timestamp: string;
}

// 예치금 제출 요청 타입
export interface CreateDepositRequest {
  productId: string;
  price: string;
}

// 예치금 제출 응답 타입
export interface CreateDepositResponse {
  code: string;
  message: string;
  status: number;
  data: {
    depositId: number;
    userId: number;
    productId: number;
    price: number;
    createdAt: string;
  };
  timestamp: string;
}

// 판매하기 요청 타입
export interface SellToDepositRequest {
  depositId: string;
}

// 판매하기 응답 타입
export interface SellToDepositResponse {
  code: string;
  message: string;
  status: number;
  data: {
    transactionId: number;
    productId: number;
    depositId: number;
    sellerId: number;
    buyerId: number;
    finalPrice: number;
    completedAt: string;
  };
  timestamp: string;
}

// 예치금 취소 요청 타입
export interface CancelDepositRequest {
  depositId: string;
}

// 예치금 취소 응답 타입
export interface CancelDepositResponse {
  code: string;
  message: string;
  status: number;
  data: {
    depositId: number;
    userId: number;
    productId: number;
    price: number;
    canceledAt: string;
  };
  timestamp: string;
}

// 유사 상품 조회 응답 타입
export interface SimilarProductsResponse {
  code: string;
  message: string;
  status: number;
  data: {
    baseProduct: {
      id: number;
      name: string;
      category: string;
      type: string;
    };
    similarProducts: Array<{
      id: number;
      name: string;
      price: number;
      category: string;
      type: string;
      imageUrl: string;
      seller: {
        id: number;
        nickname: string;
        grade: number;
        className: string;
      };
      similarityScore: number;
      createdAt: string;
    }>;
    totalCount: number;
    searchCriteria: {
      categoryMatch: boolean;
      typeMatch: boolean;
      nameKeywords: string[];
    };
  };
  timestamp: string;
}

// 광고 상품 조회 응답 타입
export interface AdvertisementProduct {
  productId: number;
  name: string;
  thumbnailImage: string | null;
  type: ProductType | string;
  category: ProductCategory | string;
  price: number;
  adTierId: number;
  createdAt: string;
}

export interface AdvertisementProductsResponse {
  code: string;
  message: string;
  status: number;
  data: {
    advertisements: AdvertisementProduct[];
  };
  timestamp: string;
}

// 댓글 작성 요청 타입
export interface CreateCommentRequest {
  content: string;
  parentId?: number | null;
}

// 댓글 작성 응답 타입
export interface CreateCommentResponse {
  code: string;
  message: string;
  status: number;
  data: {
    id: number;
    content: string;
    parentId: number | null;
    depth: number;
    groupOrder: number;
    author: {
      id: number;
      nickname: string;
      grade?: number;
      className?: string;
    };
    createdAt: string;
    updatedAt: string;
  };
  timestamp: string;
}

// 댓글 목록 조회 요청 파라미터
export interface CommentsListParams {
  page?: number;
  size?: number;
}

// 댓글 목록 조회 응답 타입
export interface CommentsListResponse {
  code: string;
  message: string;
  status: number;
  data: {
    comments: {
      commentId: number;
      content: string;
      nickname: string;
      depth: number;
      groupOrder: number;
      author: {
        userId: number;
        nickname: string;
        profileImage?: string;
      };
      createdAt: string;
      updatedAt: string;
      canEdit: boolean;
      canDelete: boolean;
      parentId?: number | null;
    }[];
    pagination: {
      currentPage: number;
      pageSize: number;
      totalElements: number;
      hasNext: boolean;
    };
  };
  timestamp: string;
}

// useDepositsPagination 로직을 위한 함수들
export type DepositsPaginationState = {
  pages: Deposit[][];
  uiPage: number;
  nextCursor?: string;
  loading: boolean;
};

export type DepositsPaginationResponse = {
  pageItems: Deposit[];
  allLoaded: Deposit[];
  currentPage: number;
  totalPages: number;
  hasPrev: boolean;
  hasNext: boolean;
  loading: boolean;
};

export type RawDepositItem = {
  id: number;
  imageUrl?: string;
  nickName: string;
  depositAmount: number;
  boolProcessed: boolean;
  createdAt: string;
};

export type DepositsApiResponse = {
  code: string;
  message: string;
  status: number;
  timestamp: string;
  data: {
    productId: number;
    boolSold: boolean;
    items: RawDepositItem[];
    pageInfo: { limit: number; nextCursor?: string; order: 'asc' | 'desc' };
  };
};

// useItemList 로직을 위한 타입
export type ItemListState = {
  items: Product[];
  adCards: AdvertisementProduct[];
  count: number;
  currentPage: number;
  totalPages: number;
  query: string;
  category: string;
};

export type ItemListParams = {
  q?: string;
  category?: string;
  page?: number;
};

// useManitoList 로직을 위한 타입
export type ManitoListState = {
  items: Product[];
  adCards: AdvertisementProduct[];
  count: number;
  currentPage: number;
  totalPages: number;
  query: string;
};

export type ManitoListParams = {
  q?: string;
  page?: number;
};

// useItemDetail 로직을 위한 타입
export type ItemDetailState = {
  product?: Product;
  images: string[];
  activeIdx: number;
  tab: 'product' | 'qna';
  messages: any[];
  draft: string;
};
