export const ProductCategory = {
  전체: '',
  학용품: '학용품',
  의류: '의류',
  취미: '취미',
  미용: '미용',
  도서: '도서',
  기타: '기타',
} as const;

export type ProductCategory = (typeof ProductCategory)[keyof typeof ProductCategory];
