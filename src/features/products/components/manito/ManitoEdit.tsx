import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import type { Product } from '../../types/products.model';
import { getProductDetail } from '../../services/products.service';
import { useLoginInfoStore } from '../../../auth/stores/useLoginInfoStore';
import ProductEditForm from '../common/ProductEditForm';
import { Button } from '../../../../components/atoms/Button';

export default function ManitoEdit() {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const { userInfo, hasChecked } = useLoginInfoStore();

  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!productId) {
      setError('마니또 ID가 없습니다.');
      setLoading(false);
      return;
    }

    if (!hasChecked) {
      setLoading(true);
      return;
    }

    const fetchProduct = async () => {
      try {
        setLoading(true);
        setError(null);
        const response = await getProductDetail(productId);
        const rawProduct = response.data;

        // Permission check: ensure this is the owner's product
        if (!userInfo || String(userInfo.userId) !== String(rawProduct.seller?.userId)) {
          setError('본인이 등록한 마니또만 수정할 수 있습니다.');
          setLoading(false);
          return;
        }

        // Sale status check
        if (rawProduct.boolSold) {
          setError('판매가 완료된 마니또는 수정할 수 없습니다.');
          setLoading(false);
          return;
        }

        // Type check: ensure this is a MANITO product
        if (rawProduct.type !== 'MANITO') {
          setError('마니또 상품만 수정할 수 있습니다.');
          setLoading(false);
          return;
        }

        // Normalize into Product shape (마니또는 카테고리가 없음)
        const productForEdit: Product = {
          productId: String(rawProduct.productId),
          name: rawProduct.name,
          text: rawProduct.text,
          price: rawProduct.price,
          images: rawProduct.images,
          category: '', // 마니또는 카테고리가 없음
          type: rawProduct.type,
          createdAt: rawProduct.createdAt || '',
          updatedAt: rawProduct.updatedAt,
          boolSold: rawProduct.boolSold,
          seller: rawProduct.seller
            ? {
                userId: String(rawProduct.seller.userId),
                nickname: rawProduct.seller.nickname,
                grade: rawProduct.seller.grade,
                className: rawProduct.seller.className,
                profileImage: rawProduct.seller.profileImage,
              }
            : undefined,
          // 마니또 전용 날짜 필드 추가
          fromDate: (rawProduct as any).fromDate,
          toDate: (rawProduct as any).toDate,
        };

        setProduct(productForEdit);
      } catch (err: any) {
        console.error('마니또 상세 조회 실패:', err);
        setError(err?.message ?? '마니또를 불러오지 못했어요.');
      } finally {
        setLoading(false);
      }
    };

    fetchProduct();
  }, [productId, userInfo, hasChecked]);

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 pt-[var(--navbar-h,64px)] text-center">
        <div className="mb-2 text-lg font-semibold">마니또 정보를 불러오는 중...</div>
        <div className="inline-block h-8 w-8 animate-spin rounded-full border-4 border-gray-300 border-t-emerald-500"></div>
      </div>
    );
  }

  if (error || !product) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 pt-[var(--navbar-h,64px)] text-center">
        <div className="mb-4 text-lg font-semibold">{error || '마니또를 찾을 수 없습니다.'}</div>
        <div className="flex justify-center space-x-4">
          <Button variant="ghost" onClick={() => navigate(-1)}>
            돌아가기
          </Button>
          <Button variant="primary" onClick={() => navigate('/products/manito')}>
            마니또 목록
          </Button>
        </div>
      </div>
    );
  }

  return <ProductEditForm product={product} />;
}
