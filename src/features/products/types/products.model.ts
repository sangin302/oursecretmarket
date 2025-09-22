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
  category: ProductCategory | string;
  type: ProductType | string;
  createdAt: string;
  updatedAt?: string;
  boolSold?: boolean;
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
  name: string;
  thumbnailImage: string | null;
  type: ProductType | string;
  category: ProductCategory | string;
  price: number;
  boolSold: boolean;
  adTierId: number | null;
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
  };
  timestamp: string;
}
