// src/features/products/types/products.model.ts

import type { ProductCategory } from './enum/product.category.enum';
import type { ProductType } from './enum/product.type.enum';

export type ProductSort = 'created' | 'price' | 'updated';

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
