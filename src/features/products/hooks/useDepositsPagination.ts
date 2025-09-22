// src/features/products/hooks/useDepositsPagination.ts
import { useCallback, useEffect, useMemo, useState } from 'react';
import depositsMock from '../services/product-deposits.json';

export type Deposit = {
  id: string;
  nickname: string;
  amount: number;
  processed: boolean;
  createdAt: string;
};

type RawDepositItem = {
  id: number;
  nickName: string;
  depositAmount: number;
  boolProcessed: boolean;
  createdAt: string;
};
type DepositsResponse = {
  code: string;
  message: string;
  status: number;
  timestamp: string;
  data: {
    productId: number;
    boolSold: boolean;
    items: RawDepositItem[];
    pageInfo: { limit: number; nextCursor?: string; order: 'asc' | 'desc' };
  };
};

const UI_PAGE_SIZE = 3;

function normalizeDeposits(resp: DepositsResponse): Deposit[] {
  return (resp?.data?.items ?? []).map((it) => ({
    id: String(it.id),
    nickname: it.nickName,
    amount: it.depositAmount,
    processed: it.boolProcessed,
    createdAt: it.createdAt,
  }));
}

async function fetchDepositsPage(productId: string, cursor?: string) {
  try {
    const qs = cursor ? `?cursor=${encodeURIComponent(cursor)}` : '';
    const res = await fetch(
      `${import.meta.env.VITE_BACK_URL}/products/item/${productId}/deposits${qs}`,
    );
    if (!res.ok) throw new Error('fetch fail');
    const json = (await res.json()) as DepositsResponse;
    return { items: normalizeDeposits(json), nextCursor: json?.data?.pageInfo?.nextCursor };
  } catch {
    const json = depositsMock as unknown as DepositsResponse;
    if (cursor) return { items: [], nextCursor: undefined };
    return { items: normalizeDeposits(json), nextCursor: json?.data?.pageInfo?.nextCursor };
  }
}

export function useDepositsPagination(productId?: string) {
  const [pages, setPages] = useState<Deposit[][]>([]);
  const [uiPage, setUiPage] = useState(1);
  const [nextCursor, setNextCursor] = useState<string | undefined>(undefined);
  const [loading, setLoading] = useState(false);

  // 초기 로드
  useEffect(() => {
    if (!productId) return;
    let alive = true;
    (async () => {
      setLoading(true);
      try {
        const { items, nextCursor: nc } = await fetchDepositsPage(productId);
        if (!alive) return;
        setPages(items.length ? [items] : [[]]);
        setNextCursor(nc);
        setUiPage(1);
      } finally {
        if (alive) setLoading(false);
      }
    })();
    return () => {
      alive = false;
    };
  }, [productId]);

  const allLoaded = useMemo(() => pages.flat(), [pages]);
  const loadedUiPages = Math.ceil(allLoaded.length / UI_PAGE_SIZE);
  const hasMoreServer = Boolean(nextCursor);
  const totalPages = Math.max(1, loadedUiPages);

  const pageItems = useMemo(() => {
    if (!allLoaded.length) return [];
    const start = (uiPage - 1) * UI_PAGE_SIZE;
    return allLoaded.slice(start, start + UI_PAGE_SIZE);
  }, [allLoaded, uiPage]);

  const hasPrev = uiPage > 1;
  const hasNext = uiPage < loadedUiPages || hasMoreServer;

  const loadNextPage = useCallback(async (): Promise<boolean> => {
    if (!productId || !nextCursor || loading) return false;
    setLoading(true);
    try {
      const { items, nextCursor: nc } = await fetchDepositsPage(productId, nextCursor);

      if (!items.length) {
        // 더 없음
        setNextCursor(undefined);
        return false;
      }
      setPages((prev) => [...prev, items]);
      setNextCursor(nc);
      return true;
    } finally {
      setLoading(false);
    }
  }, [productId, nextCursor, loading]);

  const goPrev = useCallback(() => {
    if (uiPage > 1) setUiPage((p) => p - 1);
  }, [uiPage]);

  const goNext = useCallback(async () => {
    if (uiPage < loadedUiPages) {
      setUiPage((p) => p + 1);
      return;
    }
    if (hasMoreServer) {
      const added = await loadNextPage();
      if (added) {
        setUiPage((p) => p + 1);
      }
      // added가 false면(더 없음) uiPage 증가하지 않음 → 페이지 일관성 유지
    }
  }, [uiPage, loadedUiPages, hasMoreServer, loadNextPage]);

  const goTo = useCallback(
    async (pageIndex1Based: number) => {
      // 현재 로드된 범위 안이면 바로 이동
      if (pageIndex1Based <= loadedUiPages) {
        setUiPage(pageIndex1Based);
        return;
      }

      // "로드된 마지막 + 1"만 허용하고 서버에서 추가 로드
      if (pageIndex1Based === loadedUiPages + 1 && hasMoreServer) {
        const added = await loadNextPage();
        if (added) setUiPage(pageIndex1Based);
        return;
      }

      // 그 외 범위는 무시(> totalPages 같은 클릭 방지)
    },
    [loadedUiPages, hasMoreServer, loadNextPage],
  );

  return {
    pageItems,
    allLoaded,
    currentPage: uiPage,
    totalPages,
    hasPrev,
    hasNext,
    loading,
    goPrev,
    goNext,
    goTo,
  };
}
