// src/features/products/components/item-detail/ItemDetail.tsx
import { useMemo, useState, useCallback, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import type { Product } from '../../types/products.model';
// import { useItemDetail } from '../../hooks/useItemDetail'; // hooks 대신 직접 구현
import {
  getProductDetail,
  normalizeProductDetail,
  deleteProduct,
} from '../../services/products.service';
// import productsMock from '../../services/item.json'; // 더미 데이터는 제거
import { useLoginInfoStore } from '../../../auth/stores/useLoginInfoStore';

import ContentSection from './ContentSection';

// ---- 유틸리티 함수 ----
function statDeposits(items: { amount: number }[]) {
  if (!items.length) return { min: 0, max: 0, avg: 0, count: 0 };
  const amounts = items.map((d) => d.amount);
  const min = Math.min(...amounts);
  const max = Math.max(...amounts);
  const avg = Math.round(amounts.reduce((a, b) => a + b, 0) / amounts.length);
  return { min, max, avg, count: items.length };
}

// import { useDepositsPagination } from '../../hooks/useDepositsPagination'; // hooks 대신 직접 구현
import ImageSection from '../common/ImageSection';

export default function ItemDetail() {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const { userInfo } = useLoginInfoStore();

  // 상품 상태
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // 탭 및 메시지 상태 (useItemDetail 대신 직접 구현)
  const [tab, setTab] = useState<'product' | 'qna'>('product');
  const [messages, setMessages] = useState<any[]>([]);
  const [draft, setDraft] = useState('');

  // 예치금 상태 (useDepositsPagination 대신 직접 구현)
  const [deposits] = useState<any[]>([]);
  const [allLoaded] = useState<any[]>([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages] = useState(1);
  const [depositsLoading] = useState(false);

  useEffect(() => {
    if (!productId) {
      setError('상품 ID가 없습니다.');
      setLoading(false);
      return;
    }

    const fetchProduct = async () => {
      try {
        setLoading(true);
        setError(null);
        const response = await getProductDetail(productId);
        const normalizedProduct = normalizeProductDetail(response.data);
        setProduct(normalizedProduct);
      } catch (err: any) {
        console.error('상품 상세 조회 실패:', err);
        setError(err?.message ?? '상품을 불러오지 못했습니다.');
      } finally {
        setLoading(false);
      }
    };

    fetchProduct();
  }, [productId]);

  // 메시지 전송 함수
  const sendMessage = useCallback(() => {
    if (!draft.trim()) return;
    const newMessage = {
      id: Date.now(),
      text: draft,
      timestamp: new Date().toISOString(),
      sender: 'user',
    };
    setMessages((prev) => [...prev, newMessage]);
    setDraft('');
  }, [draft]);

  // 예치금 페이지네이션 함수들
  const hasPrev = currentPage > 1;
  const hasNext = currentPage < totalPages;

  const goPrev = useCallback(() => {
    if (hasPrev) {
      setCurrentPage((prev) => prev - 1);
    }
  }, [hasPrev]);

  const goNext = useCallback(() => {
    if (hasNext) {
      setCurrentPage((prev) => prev + 1);
    }
  }, [hasNext]);

  const goTo = useCallback(
    (page: number) => {
      if (page >= 1 && page <= totalPages) {
        setCurrentPage(page);
      }
    },
    [totalPages],
  );

  const images = useMemo(() => (product?.imageUrl ?? []).slice(0, 3), [product]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = images[activeIdx];

  const depositStats = useMemo(() => statDeposits(allLoaded), [allLoaded]);

  const similarProducts = useMemo<Product[]>(() => {
    // TODO: 실제 유사 상품 API 연동 시 구현
    return [];
  }, []);

  const handleSellTo = useCallback((depositId: string) => {
    console.log('sell to deposit id:', depositId);
    alert('판매하기 요청이 전달되었습니다.');
  }, []);

  // 사용자 권한 확인 (현재 사용자가 상품 소유자인지)
  const isOwner = useMemo(() => {
    if (!userInfo || !product) return false;
    return userInfo.id === product.userId;
  }, [userInfo, product]);

  // 수정 버튼 클릭 핸들러
  const handleEdit = useCallback(() => {
    if (!product) return;
    // TODO: 수정 페이지로 이동 또는 수정 모달 열기
    navigate(`/products/item/edit/${product.id}`);
  }, [navigate, product]);

  // 삭제 버튼 클릭 핸들러
  const handleDelete = useCallback(async () => {
    if (!product) return;

    const confirmed = window.confirm('정말로 이 상품을 삭제하시겠습니까?');
    if (!confirmed) return;

    try {
      await deleteProduct(product.id);
      alert('상품이 삭제되었습니다.');
      navigate('/products/item');
    } catch (error) {
      console.error('상품 삭제 실패:', error);
      alert('상품 삭제에 실패했습니다.');
    }
  }, [product, navigate]);

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 pt-[var(--navbar-h,64px)] text-center">
        <div className="mb-2 text-lg font-semibold">상품 정보를 불러오는 중...</div>
        <div className="inline-block h-8 w-8 animate-spin rounded-full border-4 border-gray-300 border-t-emerald-500"></div>
      </div>
    );
  }

  if (error || !product) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 pt-[var(--navbar-h,64px)] text-center">
        <div className="mb-2 text-lg font-semibold">{error || '상품을 찾을 수 없습니다.'}</div>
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
          loading={depositsLoading}
          goPrev={goPrev}
          goNext={goNext}
          goTo={goTo}
          isOwner={isOwner}
          onEdit={handleEdit}
          onDelete={handleDelete}
        />
      </div>
    </div>
  );
}
