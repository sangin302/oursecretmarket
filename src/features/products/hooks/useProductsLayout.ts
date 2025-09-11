// src/features/products/hooks/useProductsLayout.ts
import { useState, useEffect } from 'react';
import { useSearchParams, useLocation } from 'react-router-dom';
import type { ProductCategory } from '../types/enum/product.category.enum';

export function useProductsLayout() {
  const [params, setParams] = useSearchParams();
  const location = useLocation();
  const q = params.get('q') ?? '';

  // 검색 입력을 위한 로컬 상태
  const [searchValue, setSearchValue] = useState(q);

  // URL의 q 파라미터가 변경되면 로컬 상태 동기화
  useEffect(() => {
    setSearchValue(q);
  }, [q]);

  // 현재 경로에 따라 장터 페이지 판별
  const isItemPage = location.pathname.includes('/item');

  const setWith = (updater: (prev: URLSearchParams) => void) => {
    setParams((prev) => {
      const sp = new URLSearchParams(prev);
      updater(sp);
      return sp;
    });
  };

  // 검색 실행 (Enter 키나 버튼 클릭시만)
  const handleSearch = (value: string) => {
    setWith((sp) => {
      if (value.trim()) {
        sp.set('q', value.trim());
      } else {
        sp.delete('q');
      }
      // 검색 시 페이지를 1로 리셋
      sp.delete('page');
      sp.delete('cursor');
    });
  };

  // 검색 입력 변경 (타이핑 중)
  const handleInputChange = (value: string) => {
    setSearchValue(value); // 로컬 상태만 업데이트
  };

  // 카테고리 변경
  const handleCategoryChange = (c?: ProductCategory) => {
    setWith((sp) => {
      if (c) {
        sp.set('category', c);
      } else {
        sp.delete('category');
      }
      // 카테고리 변경 시 페이지를 1로 리셋
      sp.delete('page');
      sp.delete('cursor');
    });
  };

  return {
    // 상태
    searchValue,
    isItemPage,
    showCategory: isItemPage,
    // 핸들러
    handleSearch,
    handleInputChange,
    handleCategoryChange,
  };
}
