// src/features/products/components/item-detail/ItemDetail.tsx
import { useMemo, useState, useCallback, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import type { ProductDetailResponse, DepositItem } from '../../types/products.model';
import type { Deposit } from '../../types/products.model';
import {
  getProductDetail,
  normalizeProductDetail,
  deleteProduct,
  getProductDeposits,
  createDeposit,
  getSimilarProducts,
  sellToDeposit,
  cancelDeposit,
} from '../../services/products.service';
import { handleApiError } from '../../utils/errorHandler';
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

// DepositItem을 Deposit 타입으로 변환 (userId 추가)
function convertDepositItemToDeposit(item: DepositItem): Deposit & { userId?: number } {
  return {
    id: String(item.depositId),
    nickname: item.nickname,
    amount: item.price,
    processed: false,
    createdAt: item.createdAt,
    userId: item.userId,
  };
}

export default function ItemDetail() {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const { userInfo, hasChecked, checkLogin, refreshUserInfo } = useLoginInfoStore();

  // 상품 상태
  const [product, setProduct] = useState<ProductDetailResponse['data'] | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // 탭/채팅
  const [tab, setTab] = useState<'product' | 'qna'>('product');
  const [messages, setMessages] = useState<string[]>([]); // ✅ string[]
  const [draft, setDraft] = useState('');

  // 예치금
  const [deposits, setDeposits] = useState<(Deposit & { userId?: number })[] | null>(null);
  const [, setTotalAmount] = useState(0);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [depositsLoading, setDepositsLoading] = useState(false);
  const [hasUserDeposit, setHasUserDeposit] = useState(false);

  // 삭제 확인 모달
  const [showDeleteModal, setShowDeleteModal] = useState(false);

  // Toast
  const [toast, setToast] = useState<ToastState | null>(null);
  const showToast = (payload: Omit<ToastState, 'open'> & { open?: boolean }) =>
    setToast({ open: true, autoCloseMs: 3000, ...payload });
  const closeToast = () => setToast((t) => (t ? { ...t, open: false } : t));

  // 유사 상품(상태를 먼저 선언) ✅
  const [similarProducts, setSimilarProducts] = useState<ProductDetailResponse['data'][]>([]);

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

  // 예치금 데이터 가져오기
  const fetchDeposits = useCallback(
    async (page: number = 1) => {
      if (!productId) return;

      try {
        setDepositsLoading(true);
        const response = await getProductDeposits(productId, { page, size: 20 });
        const userHasDeposit = response.data.deposits.some(
          (d) => d.userId === Number(userInfo?.userId),
        );
        setHasUserDeposit(userHasDeposit);
        const convertedDeposits = response.data.deposits.map(convertDepositItemToDeposit);
        setDeposits(convertedDeposits);
        setTotalAmount(response.data.totalAmount);
        setCurrentPage(response.data.pagination.currentPage);
        setTotalPages(response.data.pagination.totalPages);
      } catch (err: any) {
        console.error('예치금 목록 조회 실패:', err);
        showToast({
          variant: 'error',
          title: '불러오기 실패',
          message: '예치금 목록을 가져오지 못했습니다.',
        });
      } finally {
        setDepositsLoading(false);
      }
    },
    [productId, userInfo?.userId], // 🔧 의존성 보강(경고 방지)
  );

  // 유사 상품 데이터 가져오기
  const fetchSimilarProducts = useCallback(async () => {
    if (!productId) return;

    try {
      const response = await getSimilarProducts(productId);
      const similarItems = response?.data?.similarProducts || [];

      const products = similarItems.map((item: any) => {
        const productData: ProductDetailResponse['data'] = {
          productId: item.id,
          name: item.name,
          text: '',
          price: item.price,
          images: item.imageUrl ? [item.imageUrl] : [],
          category: item.category,
          type: item.type,
          createdAt: item.createdAt,
          updatedAt: item.createdAt,
          boolSold: false,
          seller: {
            userId: item.seller.id,
            nickname: item.seller.nickname,
            grade: item.seller.grade,
            className: item.seller.className,
            profileImage: '',
          },
        };
        return productData;
      });

      setSimilarProducts(products);
    } catch (err: any) {
      console.error('유사 상품 조회 실패:', err);
      setSimilarProducts([]);
    }
  }, [productId]);

  // 상품 로드 후 예치금 데이터와 유사 상품 데이터 가져오기
  useEffect(() => {
    if (product && tab === 'product') {
      fetchDeposits(1);
      fetchSimilarProducts();
    }
  }, [product, tab, fetchDeposits, fetchSimilarProducts]);

  // 채팅 전송(데모용) ✅ string[]
  const sendMessage = useCallback(() => {
    if (!draft.trim()) return;
    setMessages((prev) => [...prev, draft.trim()]);
    setDraft('');
  }, [draft]);

  // 페이지네이션
  const hasPrev = currentPage > 1;
  const hasNext = currentPage < totalPages;
  const goPrev = useCallback(() => {
    if (hasPrev) {
      const newPage = currentPage - 1;
      setCurrentPage(newPage);
      fetchDeposits(newPage);
    }
  }, [hasPrev, currentPage, fetchDeposits]);

  const goNext = useCallback(() => {
    if (hasNext) {
      const newPage = currentPage + 1;
      setCurrentPage(newPage);
      fetchDeposits(newPage);
    }
  }, [hasNext, currentPage, fetchDeposits]);

  const goTo = useCallback(
    (page: number) => {
      if (page >= 1 && page <= totalPages && page !== currentPage) {
        setCurrentPage(page);
        fetchDeposits(page);
      }
    },
    [totalPages, currentPage, fetchDeposits],
  );

  const images = useMemo(() => (product?.images ?? []).slice(0, 3), [product]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = images[activeIdx];

  const depositStats = useMemo(
    () => statDeposits(deposits?.map((d) => ({ amount: d.amount })) ?? []),
    [deposits],
  );

  const handleSellTo = useCallback(
    async (depositId: string) => {
      if (!product?.productId) return;

      if (product.boolSold) {
        showToast({
          variant: 'warning',
          title: '판매 완료',
          message: '판매가 완료 되었습니다.',
        });
        return;
      }

      try {
        if (!depositId) {
          showToast({
            variant: 'error',
            title: '판매 실패',
            message: '유효한 입금 정보를 찾을 수 없어 판매를 진행할 수 없습니다.',
          });
          return;
        }

        await sellToDeposit({ depositId });

        showToast({
          variant: 'success',
          title: '판매 완료',
          message: '성공적으로 판매되었습니다.',
        });

        // 사용자 정보 갱신
        await refreshUserInfo();

        const response = await getProductDetail(String(product.productId));
        const normalizedProduct = normalizeProductDetail(response.data);
        setProduct(normalizedProduct);
        fetchDeposits(currentPage);
      } catch (err: any) {
        console.error('판매하기 실패:', err);

        const { title, message } = handleApiError(
          err,
          '판매 실패',
          '판매 처리에 실패했습니다. 다시 시도해주세요.',
        );

        showToast({
          variant: 'error',
          title,
          message,
        });
      }
    },
    [product, fetchDeposits, currentPage],
  );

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
    if (product.boolSold) {
      showToast({
        variant: 'warning',
        title: '수정 불가',
        message: '판매가 완료된 상품은 수정할 수 없습니다.',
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
    if (product.boolSold) {
      showToast({
        variant: 'warning',
        title: '삭제 불가',
        message: '판매가 완료된 상품은 삭제할 수 없습니다.',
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

  // 예치금 제출
  const handleSubmitDeposit = useCallback(
    async (price: string) => {
      if (!product?.productId) return;

      if (product.boolSold) {
        showToast({
          variant: 'warning',
          title: '제출 불가',
          message: '판매가 완료된 상품입니다. 희망가를 제시할 수 없습니다.',
        });
        return;
      }

      if (isOwner) {
        showToast({
          variant: 'warning',
          title: '제출 불가',
          message: '본인이 등록한 상품에는 희망가를 제시할 수 없습니다.',
        });
        return;
      }

      if (hasUserDeposit) {
        showToast({
          variant: 'warning',
          title: '제출 불가',
          message: '이미 희망가를 제시하셨습니다.',
        });
        return;
      }

      const amount = Number(price); // ✅ 숫자 변환
      if (!Number.isFinite(amount) || amount <= 0) {
        showToast({
          variant: 'warning',
          title: '입력 오류',
          message: '유효한 금액을 입력하세요.',
        });
        return;
      }

      try {
        await createDeposit({
          productId: String(product.productId),
          price: String(amount),
        });

        showToast({
          variant: 'success',
          title: '희망가 제시 완료',
          message: '구매 희망가가 성공적으로 제출되었습니다.',
        });

        // 사용자 정보 갱신
        await refreshUserInfo();
        fetchDeposits(currentPage);
      } catch (err: any) {
        console.error('예치금 제출 실패:', err);

        const { title, message } = handleApiError(
          err,
          '제출 실패',
          '희망가 제시에 실패했습니다. 다시 시도해주세요.',
        );

        showToast({
          variant: 'error',
          title,
          message,
        });
      }
    },
    [product, currentPage, fetchDeposits, isOwner, hasUserDeposit],
  );

  // 예치금 취소
  const handleCancelDeposit = useCallback(
    async (depositId: string) => {
      if (!product?.productId) return;

      // 취소할 예치금의 금액을 찾기
      const depositToCancel = deposits?.find((d) => d.id === depositId);
      const depositAmount = depositToCancel?.amount || 0;

      try {
        await cancelDeposit({ depositId });

        showToast({
          variant: 'success',
          title: '희망가 취소 완료',
          message: '제시한 희망가가 성공적으로 취소되었습니다.',
        });

        // 사용자 정보 갱신
        await refreshUserInfo();
        fetchDeposits(currentPage);
      } catch (err: any) {
        console.error('예치금 취소 실패:', err);

        const { title, message } = handleApiError(
          err,
          '취소 실패',
          '희망가 취소에 실패했습니다. 다시 시도해주세요.',
        );

        showToast({
          variant: 'error',
          title,
          message,
        });
      }
    },
    [product, currentPage, fetchDeposits, deposits, refreshUserInfo],
  );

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
            onSubmitDeposit={handleSubmitDeposit}
            onCancelDeposit={handleCancelDeposit}
            currentUserId={userInfo ? String(userInfo.userId) : undefined}
            onShowToast={showToast}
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
