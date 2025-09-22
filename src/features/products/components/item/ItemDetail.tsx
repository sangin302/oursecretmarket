// src/features/products/components/item-detail/ItemDetail.tsx
import { useMemo, useState, useCallback, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import type { ProductDetailResponse } from '../../types/products.model';
import {
  getProductDetail,
  normalizeProductDetail,
  deleteProduct,
} from '../../services/products.service';
import { useLoginInfoStore } from '../../../auth/stores/useLoginInfoStore';
import ContentSection from './ContentSection';
import { ConfirmModal } from '../../../../components/blocks/ConfirmModal';
import ImageSection from '../common/ImageSection';
import type { ToastState } from '../../../../components/blocks/ToastMessage';
import { ToastDock } from '../../../../components/blocks/ToastDock';

// ---- 유틸리티 함수 ----
function statDeposits(items: { amount: number }[]) {
  if (!items.length) return { min: 0, max: 0, avg: 0, count: 0 };
  const amounts = items.map((d) => d.amount);
  const min = Math.min(...amounts);
  const max = Math.max(...amounts);
  const avg = Math.round(amounts.reduce((a, b) => a + b, 0) / amounts.length);
  return { min, max, avg, count: items.length };
}

export default function ItemDetail() {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const { userInfo, hasChecked, checkLogin } = useLoginInfoStore();

  // 상품 상태
  const [product, setProduct] = useState<ProductDetailResponse['data'] | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // 탭/채팅
  const [tab, setTab] = useState<'product' | 'qna'>('product');
  const [messages, setMessages] = useState<any[]>([]);
  const [draft, setDraft] = useState('');

  // 예치금(더미)
  const [deposits] = useState<any[]>([]);
  const [allLoaded] = useState<any[]>([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages] = useState(1);
  const [depositsLoading] = useState(false);

  // 삭제 확인 모달
  const [showDeleteModal, setShowDeleteModal] = useState(false);

  // Toast
  const [toast, setToast] = useState<ToastState | null>(null);
  const showToast = (payload: Omit<ToastState, 'open'> & { open?: boolean }) =>
    setToast({ open: true, autoCloseMs: 3000, ...payload });
  const closeToast = () => setToast((t) => (t ? { ...t, open: false } : t));

  useEffect(() => {
    if (!hasChecked) {
      void checkLogin();
    }
  }, [hasChecked, checkLogin]);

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
        showToast({
          variant: 'error',
          title: '불러오기 실패',
          message: '상품 정보를 가져오지 못했습니다.',
        });
      } finally {
        setLoading(false);
      }
    };

    fetchProduct();
  }, [productId]);

  // 채팅 전송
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

  // 페이지네이션
  const hasPrev = currentPage > 1;
  const hasNext = currentPage < totalPages;
  const goPrev = useCallback(() => hasPrev && setCurrentPage((p) => p - 1), [hasPrev]);
  const goNext = useCallback(() => hasNext && setCurrentPage((p) => p + 1), [hasNext]);
  const goTo = useCallback(
    (page: number) => {
      if (page >= 1 && page <= totalPages) setCurrentPage(page);
    },
    [totalPages],
  );

  const images = useMemo(() => (product?.images ?? []).slice(0, 3), [product]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = images[activeIdx];

  const depositStats = useMemo(() => statDeposits(allLoaded), [allLoaded]);
  const similarProducts = useMemo<ProductDetailResponse['data'][]>(() => [], []);

  const handleSellTo = useCallback((depositId: string) => {
    console.log('sell to deposit id:', depositId);
    showToast({
      variant: 'hint',
      title: '요청 전송',
      message: '판매하기 요청이 전달되었습니다.',
    });
  }, []);

  // 권한
  const isOwner = useMemo(() => {
    if (!userInfo || !product?.seller?.userId) return false;
    return String(userInfo.userId) === String(product.seller.userId);
  }, [userInfo, product]);

  // 수정
  const handleEdit = useCallback(() => {
    if (!product) return;
    if (!hasChecked) {
      showToast({
        variant: 'hint',
        title: '로그인 확인 중',
        message: '로그인 상태를 확인하는 중입니다. 잠시 후 다시 시도해주세요.',
      });
      return;
    }
    if (!isOwner) {
      showToast({
        variant: 'warning',
        title: '수정 권한 없음',
        message: '판매자만 상품을 수정할 수 있어요.',
      });
      return;
    }
    navigate(`/products/item/edit/${product.productId}`);
  }, [navigate, product, isOwner, hasChecked]);

  // 삭제
  const handleDelete = useCallback(() => {
    if (!product) return;
    if (!hasChecked) {
      showToast({
        variant: 'hint',
        title: '로그인 확인 중',
        message: '로그인 상태를 확인하는 중입니다. 잠시 후 다시 시도해주세요.',
      });
      return;
    }
    if (!isOwner) {
      showToast({
        variant: 'warning',
        title: '삭제 권한 없음',
        message: '판매자만 상품을 삭제할 수 있어요.',
      });
      return;
    }
    setShowDeleteModal(true);
  }, [product, isOwner, hasChecked]);

  const confirmDelete = useCallback(async () => {
    if (!product) return;
    try {
      await deleteProduct(String(product.productId));
      setShowDeleteModal(false);
      showToast({
        variant: 'success',
        title: '상품 삭제',
        message: '상품이 삭제되었습니다.',
        autoCloseMs: 2000,
      });
      // 성공 메시지와 함께 ItemList로 이동
      setTimeout(
        () =>
          navigate(
            '/products/item?success=deleted&message=' +
              encodeURIComponent('상품이 삭제되었습니다.'),
          ),
        400,
      );
    } catch (error) {
      console.error('상품 삭제 실패:', error);
      showToast({
        variant: 'error',
        title: '상품 삭제',
        message: '상품 삭제에 실패했습니다.',
      });
      setShowDeleteModal(false);
    }
  }, [product, navigate]);

  const cancelDelete = useCallback(() => setShowDeleteModal(false), []);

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
    <>
      {toast && (
        <ToastDock
          open={toast.open}
          variant={toast.variant}
          title={toast.title}
          message={toast.message}
          autoCloseMs={toast.autoCloseMs}
          onClose={closeToast}
        />
      )}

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

        <ConfirmModal
          open={showDeleteModal}
          title="상품 삭제"
          heading="정말로 이 상품을 삭제하시겠습니까?"
          description="삭제된 상품은 복구할 수 없습니다. 신중히 결정해 주세요."
          confirmText="삭제"
          cancelText="취소"
          variant="danger"
          onConfirm={confirmDelete}
          onCancel={cancelDelete}
        />
      </div>
    </>
  );
}
