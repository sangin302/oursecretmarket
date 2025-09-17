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
}

export interface ProductsListParams {
  cursor?: string;
  limit?: number;
  category?: ProductCategory | string;
  boolSold?: boolean;
  sortBy?: ProductSortBy;
  order?: ProductOrder;
}

export interface RawProduct {
  id: number;
  name: string;
  text: string;
  imageUrl: string[] | null;
  type?: 'ITEM' | 'MANITO';
  category: ProductCategory | 'STATIONERY' | 'CLOTHING' | 'HOBBIES' | 'BEAUTY' | 'BOOKS' | 'OTHERS';
  price: number;
  boolSold: boolean;
  createdAt: string;
  updatedAt: string;
  deletedAt: string | null;
  userId: number;
  boolActive: boolean;
}

export interface ProductsCursor {
  current: string;
  next: string | null;
  hasNext: boolean;
}

export interface ProductsListResponse {
  code: string;
  message: string;
  status: number;
  data: {
    products: RawProduct[];
    cursor: ProductsCursor;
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
