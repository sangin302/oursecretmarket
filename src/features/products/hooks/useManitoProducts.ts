// src/features/products/hooks/useManitoProducts.ts
import { useState, useEffect, useMemo } from 'react';
import manitoList from '../services/manito.json';
import type { Product } from '../types/products.model';

const ITEMS_PER_PAGE = 6;

export function useManitoProducts(searchQuery: string = '') {
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(false);

  // 검색 필터링
  const filteredProducts = useMemo(() => {
    const allProducts = manitoList.data.products;
    if (!searchQuery.trim()) return allProducts;

    return allProducts.filter(
      (product: Product) =>
        product.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
        product.text.toLowerCase().includes(searchQuery.toLowerCase()),
    );
  }, [searchQuery]);

  // 페이지네이션 계산
  const totalPages = Math.ceil(filteredProducts.length / ITEMS_PER_PAGE);
  const startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
  const endIndex = startIndex + ITEMS_PER_PAGE;
  const currentItems = filteredProducts.slice(startIndex, endIndex);

  // 검색어 변경시 첫 페이지로 리셋
  useEffect(() => {
    setCurrentPage(1);
  }, [searchQuery]);

  // 페이지 변경시 로딩 시뮬레이션
  useEffect(() => {
    setLoading(true);
    const timer = setTimeout(() => setLoading(false), 300);
    return () => clearTimeout(timer);
  }, [currentPage, searchQuery]);

  return {
    items: currentItems,
    loading,
    currentPage,
    totalPages,
    totalCount: filteredProducts.length,
    hasNext: currentPage < totalPages,
    hasPrev: currentPage > 1,
    goToPage: setCurrentPage,
    goToNext: () => setCurrentPage((prev) => Math.min(prev + 1, totalPages)),
    goToPrev: () => setCurrentPage((prev) => Math.max(prev - 1, 1)),
  };
}
