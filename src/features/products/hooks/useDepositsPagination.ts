// src/features/products/hooks/useDepositsPagination.ts
import { useCallback, useEffect, useMemo, useState } from 'react';
import depositsMock from '../services/product-deposits.json';

export type Deposit = { id: string; nickname: string; amount: number; processed: boolean; createdAt: string };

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
        const res = await fetch(`/api/products/item/${productId}/deposits${qs}`);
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
    const totalPages = Math.max(1, loadedUiPages + (hasMoreServer ? 1 : 0));

    const pageItems = useMemo(() => {
        if (!allLoaded.length) return [];
        const start = (uiPage - 1) * UI_PAGE_SIZE;
        return allLoaded.slice(start, start + UI_PAGE_SIZE);
    }, [allLoaded, uiPage]);

    const hasPrev = uiPage > 1;
    const hasNext = uiPage < loadedUiPages || hasMoreServer;

    const loadNextPage = useCallback(async () => {
        if (!productId || !nextCursor || loading) return;
        setLoading(true);
        try {
            const { items, nextCursor: nc } = await fetchDepositsPage(productId, nextCursor);
            if (!items.length) {
                setNextCursor(undefined);
                return;
            }
            setPages((prev) => [...prev, items]);
            setNextCursor(nc);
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
            await loadNextPage();
            setUiPage((p) => p + 1);
        }
    }, [uiPage, loadedUiPages, hasMoreServer, loadNextPage]);

    const goTo = useCallback(
        async (pageIndex1Based: number) => {
            if (pageIndex1Based <= loadedUiPages) {
                setUiPage(pageIndex1Based);
                return;
            }
            if (pageIndex1Based === loadedUiPages + 1 && hasMoreServer) {
                await loadNextPage();
                setUiPage(pageIndex1Based);
            }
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
