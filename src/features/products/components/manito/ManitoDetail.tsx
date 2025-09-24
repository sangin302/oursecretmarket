// src/features/products/components/manito/ManitoDetail.tsx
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
import ContentSection from '../item/ContentSection';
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

export default function ManitoDetail() {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const { userInfo, hasChecked, checkLogin } = useLoginInfoStore();

  // 상태 관리
  const [product, setProduct] = useState<ProductDetailResponse | null>(null);
  const [deposits, setDeposits] = useState<DepositItem[]>([]);
  const [similarProducts, setSimilarProducts] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isDepositModalOpen, setIsDepositModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isProcessing, setIsProcessing] = useState(false);
  const [toasts, setToasts] = useState<ToastState[]>([]);
  const [activeIdx, setActiveIdx] = useState(0);

  // 권한 확인 (Optional Chaining 강화)
  const isOwner = useMemo(() => {
    if (!userInfo?.userId || !product?.data?.seller?.userId) return false;
    return String(userInfo.userId) === String(product.data.seller.userId);
  }, [userInfo, product]);

  const normalizedProduct = useMemo(() => {
    return product ? normalizeProductDetail(product.data) : null;
  }, [product]);

  const depositStats = useMemo(() => {
    const convertedDeposits = deposits.map(convertDepositItemToDeposit);
    return statDeposits(convertedDeposits);
  }, [deposits]);

  const images = normalizedProduct?.images || [];
  const activeImg = images[activeIdx] || images[0];

  // 토스트 추가 함수
  const addToast = useCallback((message: string, type: 'success' | 'error' | 'info' = 'info') => {
    const id = Math.random().toString(36).substr(2, 9);
    setToasts((prev) => [...prev, { id, message, type }]);
  }, []);

  // 토스트 제거 함수
  const removeToast = useCallback((id: string) => {
    setToasts((prev) => prev.filter((toast) => toast.id !== id));
  }, []);

  // 데이터 로드
  const loadData = useCallback(async () => {
    if (!productId) {
      console.warn('⚠️ ManitoDetail: productId가 없습니다');
      return;
    }

    console.log('🚀 ManitoDetail 데이터 로드 시작:', { productId });

    try {
      setIsLoading(true);
      setError(null);

      console.log('📡 API 호출 시작 - 상품 상세 및 예치금 조회');
      const [productData, depositsData] = await Promise.all([
        getProductDetail(productId),
        getProductDeposits(productId).catch(() => ({ data: { deposits: [] } })),
      ]);

      console.log('📦 API 응답 데이터:', {
        productData: {
          hasData: !!productData,
          dataKeys: productData ? Object.keys(productData) : [],
          productName: productData?.data?.name,
        },
        depositsCount: depositsData?.data?.deposits?.length || 0,
      });

      setProduct(productData);
      setDeposits(depositsData.data?.deposits || []);

      // 유사 상품 로드 (마니또는 카테고리가 없으므로 전체에서 검색)
      try {
        // 수정: getSimilarProducts 함수는 productId 파라미터 1개만 받음 (기존: productId, '', 4)
        const similarData = await getSimilarProducts(productId);
        setSimilarProducts(similarData || []);
      } catch (err) {
        console.warn('유사 상품 로드 실패:', err);
        setSimilarProducts([]);
      }
    } catch (err) {
      console.error('❌ 마니또 상세 정보 로드 실패:', {
        productId,
        error: err instanceof Error ? err.message : err,
        stack: err instanceof Error ? err.stack : undefined,
        fullError: err,
      });
      const errorMessage = handleApiError(err);
      setError(errorMessage);
      addToast(errorMessage, 'error');
    } finally {
      console.log('🏁 ManitoDetail 데이터 로드 완료:', { productId });
      setIsLoading(false);
    }
  }, [productId, addToast]);

  // 초기 로드
  useEffect(() => {
    loadData();
  }, [loadData]);

  // 로그인 상태 확인 (ItemDetail 방식으로 변경)
  useEffect(() => {
    if (!hasChecked) {
      void checkLogin();
    }
  }, [hasChecked, checkLogin]);

  // 예치금 생성
  const handleCreateDeposit = useCallback(
    async (amount: number) => {
      if (!productId || !userInfo) return;

      try {
        setIsProcessing(true);
        await createDeposit(productId, amount);
        addToast('예치금이 성공적으로 등록되었습니다.', 'success');
        setIsDepositModalOpen(false);

        // 예치금 목록 새로고침
        const updatedDeposits = await getProductDeposits(productId);
        setDeposits(updatedDeposits.data?.deposits || []);
      } catch (err) {
        console.error('예치금 생성 실패:', err);
        const errorMessage = handleApiError(err);
        addToast(errorMessage, 'error');
      } finally {
        setIsProcessing(false);
      }
    },
    [productId, userInfo, addToast],
  );

  // 상품 삭제
  const handleDeleteProduct = useCallback(async () => {
    if (!productId || !isOwner) return;

    try {
      setIsProcessing(true);
      await deleteProduct(productId);
      addToast('마니또가 성공적으로 삭제되었습니다.', 'success');
      navigate('/products/manito');
    } catch (err) {
      console.error('마니또 삭제 실패:', err);
      const errorMessage = handleApiError(err);
      addToast(errorMessage, 'error');
    } finally {
      setIsProcessing(false);
      setIsDeleteModalOpen(false);
    }
  }, [productId, isOwner, addToast, navigate]);

  // 예치금 판매
  const handleSellToDeposit = useCallback(
    async (depositId: string) => {
      if (!productId) return;

      try {
        setIsProcessing(true);
        await sellToDeposit(productId, depositId);
        addToast('예치금 판매가 완료되었습니다.', 'success');

        // 데이터 새로고침
        await loadData();
      } catch (err) {
        console.error('예치금 판매 실패:', err);
        const errorMessage = handleApiError(err);
        addToast(errorMessage, 'error');
      } finally {
        setIsProcessing(false);
      }
    },
    [productId, loadData, addToast],
  );

  // 예치금 취소
  const handleCancelDeposit = useCallback(
    async (depositId: string) => {
      if (!productId) return;

      try {
        setIsProcessing(true);
        await cancelDeposit(productId, depositId);
        addToast('예치금이 취소되었습니다.', 'success');

        // 예치금 목록 새로고침
        const updatedDeposits = await getProductDeposits(productId);
        setDeposits(updatedDeposits.data?.deposits || []);
      } catch (err) {
        console.error('예치금 취소 실패:', err);
        const errorMessage = handleApiError(err);
        addToast(errorMessage, 'error');
      } finally {
        setIsProcessing(false);
      }
    },
    [productId, addToast],
  );

  if (isLoading) {
    return (
      <div className="flex h-96 items-center justify-center">
        <div className="text-lg">로딩 중...</div>
      </div>
    );
  }

  if (error || !normalizedProduct) {
    return (
      <div className="flex h-96 flex-col items-center justify-center">
        <div className="mb-4 text-lg text-red-600">{error || '마니또를 찾을 수 없습니다.'}</div>
        <button
          onClick={() => navigate('/products/manito')}
          className="rounded bg-blue-500 px-4 py-2 text-white hover:bg-blue-600"
        >
          목록으로 돌아가기
        </button>
      </div>
    );
  }

  return (
    <div className="container mx-auto max-w-6xl px-4 py-8">
      {/* 메인 컨텐츠 */}
      <div className="grid grid-cols-1 gap-8 lg:grid-cols-2">
        {/* 이미지 섹션 */}
        <ImageSection
          product={normalizedProduct}
          images={images}
          activeImg={activeImg}
          activeIdx={activeIdx}
          onImageSelect={setActiveIdx}
        />

        {/* 컨텐츠 섹션 */}
        <ContentSection
          product={normalizedProduct}
          deposits={deposits.map(convertDepositItemToDeposit)}
          depositStats={depositStats}
          isOwner={isOwner}
          isProcessing={isProcessing}
          onCreateDeposit={() => setIsDepositModalOpen(true)}
          onEdit={() => navigate(`/products/manito/${productId}/edit`)}
          onDelete={() => setIsDeleteModalOpen(true)}
          onSellToDeposit={handleSellToDeposit}
          onCancelDeposit={handleCancelDeposit}
          similarProducts={similarProducts}
          productType="MANITO" // 마니또 타입 지정
        />
      </div>

      {/* 예치금 모달 */}
      {isDepositModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
          <div className="w-full max-w-md rounded-lg bg-white p-6">
            <h3 className="mb-4 text-lg font-semibold">예치금 등록</h3>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const formData = new FormData(e.target as HTMLFormElement);
                const amount = parseInt(formData.get('amount') as string);
                if (amount > 0) {
                  handleCreateDeposit(amount);
                }
              }}
            >
              <div className="mb-4">
                <label className="mb-2 block text-sm font-medium">예치금 금액</label>
                <input
                  type="number"
                  name="amount"
                  min="1000"
                  step="1000"
                  required
                  className="w-full rounded border border-gray-300 px-3 py-2 focus:border-blue-500 focus:outline-none"
                  placeholder="최소 1,000원"
                />
              </div>
              <div className="flex justify-end space-x-2">
                <button
                  type="button"
                  onClick={() => setIsDepositModalOpen(false)}
                  className="rounded border border-gray-300 px-4 py-2 hover:bg-gray-50"
                >
                  취소
                </button>
                <button
                  type="submit"
                  disabled={isProcessing}
                  className="rounded bg-blue-500 px-4 py-2 text-white hover:bg-blue-600 disabled:opacity-50"
                >
                  {isProcessing ? '등록 중...' : '등록'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 삭제 확인 모달 */}
      <ConfirmModal
        isOpen={isDeleteModalOpen}
        title="마니또 삭제"
        message="정말로 이 마니또를 삭제하시겠습니까? 이 작업은 되돌릴 수 없습니다."
        confirmText="삭제"
        cancelText="취소"
        onConfirm={handleDeleteProduct}
        onCancel={() => setIsDeleteModalOpen(false)}
        isProcessing={isProcessing}
      />

      {/* 토스트 메시지 */}
      <ToastDock toasts={toasts} onRemove={removeToast} />
    </div>
  );
}
