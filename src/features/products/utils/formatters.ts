// src/features/products/utils/formatters.ts
import { ProductCategory } from '../types/enum/product.category.enum';

export const formatPrice = (n: number | undefined | null) => {
  if (n == null) return '0';
  return n.toLocaleString('ko-KR');
};
export const formatDate = (dateString: string) => new Date(dateString).toLocaleDateString();

/**
 * ProductCategory enum을 한글로 변환
 */
export function formatCategory(category: ProductCategory | string): string {
  const categoryMap: Record<string, string> = {
    [ProductCategory.ALL]: '전체',
    [ProductCategory.STATIONERY]: '학용품',
    [ProductCategory.CLOTHING]: '의류',
    [ProductCategory.HOBBIES]: '취미',
    [ProductCategory.BEAUTY]: '미용',
    [ProductCategory.BOOKS]: '도서',
    [ProductCategory.OTHERS]: '기타',
    '': '전체',
  };

  return categoryMap[category] || category || '기타';
}
