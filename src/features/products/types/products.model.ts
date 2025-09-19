// src/features/products/types/products.model.ts

import type { ProductCategory } from './enum/product.category.enum';
import type { ProductType } from './enum/product.type.enum';

export type ProductSortBy = 'CREATED_AT' | 'PRICE' | 'UPDATED';
export type ProductOrder = 'ASC' | 'DESC';

export interface Product {
  id: string;
  name: string;
  text: string;
  price: number;
  imageUrl?: string[];
  category: ProductCategory;
  type: ProductType;
  createdAt: string;
  updatedAt: string;
  userId: string;
  boolSold?: boolean;
}

export interface ProductsListParams {
  page?: number;
  size?: number;
  category?: ProductCategory | string;
  type?: ProductType | string;
  boolSold?: boolean;
  sortBy?: ProductSortBy;
  order?: ProductOrder;
}

export interface RawProduct {
  productId: number;
  name: string;
  thumbnailImage: string;
  type: 'ITEM' | 'MANITO';
  category: ProductCategory | 'STATIONERY' | 'CLOTHING' | 'HOBBIES' | 'BEAUTY' | 'BOOKS' | 'OTHERS';
  price: number;
  boolSold: boolean;
  adTierId: number | null;
  createdAt: string;
}

export interface ProductsPagination {
  currentPage: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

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

// 생성/수정은 기존 그대로 둬도 됩니다.
export interface CreateProductRequest {
  name: string;
  text: string;
  price: number;
  category: ProductCategory;
  type: ProductType;
  images?: string[] | File[];
}
export interface CreateProductResponse {
  productId: number;
  name: string;
  text: string;
  images?: string[];
  type: ProductType;
  category: ProductCategory;
  price: number;
  adTierId: number;
  createdAt: string;
}
export interface UpdateProductRequest extends Partial<CreateProductRequest> {
  id: string;
}

// 상품 상세 조회 응답 타입
export interface ProductDetailResponse {
  code: string;
  message: string;
  status: number;
  data: {
    id: number;
    name: string;
    text: string;
    imageUrl: string[];
    type: ProductType;
    category: ProductCategory;
    price: number;
    boolSold: boolean;
    adTierId: number | null;
    createdAt: string;
    updatedAt: string;
    deletedAt: string | null;
    userId: number;
    boolActive: boolean;
  };
  timestamp: string;
}
