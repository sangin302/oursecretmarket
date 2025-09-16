// src/features/products/components/item-detail/ItemDetail.tsx
import { useMemo, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import type { Product } from '../../types/products.model';
import { useItemDetail } from '../../hooks/useItemDetail';
import itemDetail from '../../services/item-detail.json';
import productsMock from '../../services/item.json';

import ContentSection from './ContentSection';

// ---- 상세/리스트 정규화 (간단히 내부에 유지) ----
type RawDetail = {
  id: number;
  name: string;
  text: string | null;
  imageUrl?: string[];
  type: 'ITEM' | 'MANITO' | string;
  category: string;
  price: number;
  boolSold: boolean;
  adTierId?: number | null;
  createdAt: string;
  updatedAt: string;
  deletedAt: string | null;
  userId: number;
  boolActive: boolean;
};
type DetailResponse = {
  code: string;
  message: string;
  status: number;
  data: RawDetail;
  timestamp: string;
};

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
type ListResponse = {
  code: string;
  message: string;
  status: number;
  data: { products: RawProduct[] };
};

function normalizeDetail(d: RawDetail): Product {
  return {
    id: String(d.id),
    name: d.name,
    text: d.text ?? '',
    price: d.price,
    imageUrl: Array.isArray(d.imageUrl) ? d.imageUrl : undefined,
    category: d.category as Product['category'],
    type: (d.type === 'MANITO' ? 'MANITO' : 'ITEM') as Product['type'],
    createdAt: d.createdAt,
    updatedAt: d.updatedAt,
    userId: String(d.userId),
  };
}
function normalizeListProduct(r: RawProduct): Product {
  return {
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
  };
}
function statDeposits(items: { amount: number }[]) {
  if (!items.length) return { min: 0, max: 0, avg: 0, count: 0 };
  const amounts = items.map((d) => d.amount);
  const min = Math.min(...amounts);
  const max = Math.max(...amounts);
  const avg = Math.round(amounts.reduce((a, b) => a + b, 0) / amounts.length);
  return { min, max, avg, count: items.length };
}

import { useDepositsPagination } from '../../hooks/useDepositsPagination';
import ImageSection from '../common/ImageSection';

export default function ItemDetail() {
  const navigate = useNavigate();
  const { tab, messages, draft, setTab, setDraft, sendMessage } = useItemDetail();

  const product = useMemo<Product | null>(() => {
    const resp = itemDetail as unknown as DetailResponse;
    return resp?.data ? normalizeDetail(resp.data) : null;
  }, []);

  const images = useMemo(() => (product?.imageUrl ?? []).slice(0, 3), [product]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = images[activeIdx];

  const {
    pageItems: deposits,
    allLoaded,
    currentPage,
    totalPages,
    hasPrev,
    hasNext,
    loading,
    goPrev,
    goNext,
    goTo,
  } = useDepositsPagination(product?.id);

  const depositStats = useMemo(() => statDeposits(allLoaded), [allLoaded]);

  const similarProducts = useMemo<Product[]>(() => {
    if (!product) return [];
    const src = productsMock as unknown as ListResponse;
    return (src?.data?.products ?? [])
      .filter((p) => p.type === 'ITEM' && p.category === product.category)
      .slice(0, 4)
      .map(normalizeListProduct);
  }, [product]);

  const handleSellTo = useCallback((depositId: string) => {
    console.log('sell to deposit id:', depositId);
    alert('판매하기 요청이 전달되었습니다.');
  }, []);

  if (!product) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 pt-[var(--navbar-h,64px)] text-center">
        <div className="mb-2 text-lg font-semibold">상품을 찾을 수 없습니다.</div>
        <button
          onClick={() => navigate(-1)}
          className="rounded-full bg-brand-main-500 px-5 py-2 text-white shadow hover:brightness-95"
        >
          돌아가기
        </button>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-6xl px-3 pt-[var(--navbar-h,64px)] md:px-4">
      <div className="grid grid-cols-1 items-stretch gap-8 py-6 lg:grid-cols-2">
        <ImageSection
          product={product}
          images={images}
          activeImg={activeImg}
          activeIdx={activeIdx}
          onImageSelect={setActiveIdx}
        />

        <ContentSection
          product={product}
          tab={tab}
          onTabChange={setTab}
          messages={messages}
          draft={draft}
          onDraftChange={setDraft}
          onSendMessage={sendMessage}
          deposits={deposits}
          depositStats={depositStats}
          similarProducts={similarProducts}
          onSellTo={handleSellTo}
          currentPage={currentPage}
          totalPages={totalPages}
          hasPrev={hasPrev}
          hasNext={hasNext}
          loading={loading}
          goPrev={goPrev}
          goNext={goNext}
          goTo={goTo}
        />
      </div>
    </div>
  );
}
