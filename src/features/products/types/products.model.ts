// src/features/products/types/products.model.ts
// export type ProductType = 'ITEM' | 'MANITO';

export enum ProductCategory {
  '전체' = '',
  '학용품' = '학용품',
  '의류' = '의류',
  '취미' = '취미',
  '미용' = '미용',
  '도서' = '도서',
  '기타' = '기타',
}
export type ProductSort = 'created' | 'price' | 'updated';

export interface Product {
  id: string;
  name: string;
  text: string;
  price: number;
  imageUrl?: string[];
  category: ProductCategory;
  type: string;
  createdAt: string;
  updatedAt: string;
  userId: string;
}

export interface ProductListResponse {
  products: Product[];
  cursor: { next?: string; hasNext: boolean };
}

export interface ProductSearchParams {
  search?: string;
  category?: ProductCategory;
  cursor?: string;
  limit?: number;
  sort?: ProductSort;
}

export interface CreateProductRequest {
  name: string;
  text: string;
  price: number;
  category: ProductCategory;
  type: string;
  imageUrl?: string[];
}

export interface UpdateProductRequest extends Partial<CreateProductRequest> {
  id: string;
}
