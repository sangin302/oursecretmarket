// src/features/products/services/products.api.ts
import axios from 'axios'; // 프로젝트 공용 인스턴스가 있으면 그걸 쓰세요.
import type { Product } from '../types/products.model';
import { ProductType } from '../types/enum/product.type.enum';

export async function fetchProductsByType(
  type: ProductType,
  params?: { q?: string; sort?: 'created' | 'price' | 'updated'; page?: number },
): Promise<{ products: Product[]; cursor?: { hasNext: boolean } }> {
  const res = await axios.get(`/products/${type}`, { params });
  return res.data;
}
