// src/features/products/hooks/useItemList.ts
import { useMemo } from 'react';
import { useSearchParams } from 'react-router-dom';
import type { Product } from '../types/products.model';
import productsMock from '../services/item.json';
import itemAdsMock from '../services/item-ads.json';

type RawProduct = {
  id: number;
  name: string;
  text: string;
  imageUrl: string[] | null;
  type: 'ITEM' | 'MANITO';
  category: string;
  price: number;
  isSold: boolean;
  createdAt: string;
  updatedAt: string;
  deletedAt: string | null;
  userId: number;
  boolActive: boolean;
};

type MockResponse = {
  code: string;
  message: string;
  status: number;
  data: {
    products: RawProduct[];
    cursor: { current?: string; next?: string; hasNext: boolean };
  };
  timestamp: string;
};

type AdRaw = {
  id: number;
  name: string;
  price: number;
  imageUrls?: string[];
  type: string;
  category: string;
  seller?: { id: number; nickname?: string; grade?: number; className?: string };
  createdAt: string;
};

type AdResponse = {
  code: string;
  message: string;
  status: number;
  data: { products: AdRaw[] };
  timestamp: string;
};

export type AdCardVM = {
  id: number;
  name: string;
  price: number;
  imageUrl?: string;
};

// 유틸리티 함수들
const toInt = (v: string | null, fallback: number) => {
  const n = Number(v);
  return Number.isFinite(n) && n >= 1 ? n : fallback;
};

const normalize = (r: RawProduct): Product => ({
  id: String(r.id),
  name: r.name,
  text: r.text,
  price: r.price,
  imageUrl: Array.isArray(r.imageUrl) ? r.imageUrl : undefined,
  category: r.category as Product['category'],
  type: r.type as Product['type'],
  createdAt: r.createdAt,
  updatedAt: r.updatedAt,
  userId: String(r.userId),
});

const pickImage = (urls?: string[]) =>
  urls?.find((u) => !u.includes('google.com/url')) ?? urls?.[0];

const normalizeAds = (resp: AdResponse, limit = 4): AdCardVM[] => {
  const list = resp?.data?.products ?? [];
  return [...list]
    .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))
    .slice(0, limit)
    .map((p) => ({
      id: p.id,
      name: p.name,
      price: p.price,
      imageUrl: pickImage(p.imageUrls),
    }));
};

export function useItemList() {
  const [params, setParams] = useSearchParams();
  const q = params.get('q')?.trim() ?? '';
  const category = params.get('category')?.trim() ?? '';
  const currentPage = toInt(params.get('page'), 1);
  const itemsPerPage = 16;

  // 상품 필터/정규화
  const { allItems, count } = useMemo(() => {
    const mock = productsMock as unknown as MockResponse;

    const filtered = (mock.data.products ?? [])
      .filter((p: RawProduct) => p.type === 'ITEM')
      .filter((p: RawProduct) => {
        const byQuery =
          !q || p.name.includes(q) || p.text.includes(q) || (p.category ?? '').includes(q);
        const byCat = !category || p.category === category;
        return byQuery && byCat;
      })
      .map(normalize);

    return { allItems: filtered, count: filtered.length };
  }, [q, category]);

  // 광고 계산
  const adCards = useMemo(() => {
    const resp = itemAdsMock as unknown as AdResponse;
    return normalizeAds(resp);
  }, []);

  // 페이지네이션
  const totalPages = Math.ceil(count / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = startIndex + itemsPerPage;
  const currentItems = allItems.slice(startIndex, endIndex);

  const handlePageChange = (page: number) => {
    setParams((prev) => {
      const sp = new URLSearchParams(prev);
      sp.set('page', String(page));
      if (q) sp.set('q', q);
      else sp.delete('q');
      if (category) sp.set('category', category);
      else sp.delete('category');
      return sp;
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return {
    // 데이터
    items: currentItems,
    adCards,
    count,
    // 페이지네이션
    currentPage,
    totalPages,
    startIndex,
    endIndex,
    // 필터
    query: q,
    category,
    // 핸들러
    handlePageChange,
    handlePrevious: () => currentPage > 1 && handlePageChange(currentPage - 1),
    handleNext: () => currentPage < totalPages && handlePageChange(currentPage + 1),
  };
}
