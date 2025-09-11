// src/features/products/utils/formatters.ts
export const formatPrice = (n: number) => n.toLocaleString('ko-KR');
export const formatDate = (dateString: string) => new Date(dateString).toLocaleDateString();
