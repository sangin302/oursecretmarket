// src/features/products/components/common/ProductEditForm.tsx
import { useMemo, useState, useEffect, useCallback } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ProductType } from '../../types/enum/product.type.enum';
import { ProductCategory } from '../../types/enum/product.category.enum';
import type { UpdateProductRequest } from '../../types/products.model';
import { updateProduct } from '../../services/products.service';
import { updateManito } from '../../services/manito.service';
import { uploadToS3, toPngFile, safeSegment } from '../../../../shared/utils/s3';
import InputText from '../../../../components/atoms/InputText';
import { DropdownSelect } from '../../../../components/blocks/DropdownSelect';
import { ConfirmModal } from '../../../../components/blocks/ConfirmModal';
import { Button } from '../../../../components/atoms/Button';
import { X } from 'lucide-react';
import ManitoDatePicker from './ManitoDatePicker';

type Props = {
  product: UpdateProductRequest; // 페이지 상위에서 주입되는 초기 데이터
  maxFiles?: number;
};

export default function ProductEditForm({ product, maxFiles = 3 }: Props) {
  const navigate = useNavigate();
  const { productId: productIdParam } = useParams<{ productId: string }>();

  const fixedType = product.type as ProductType;
  const noun = fixedType === ProductType.MANITO ? '마니또' : '상품';
  const showCategory = fixedType === ProductType.ITEM;

  // ── 폼 상태 (기존 상품 정보로 초기화)
  const [name, setName] = useState(product.name || '');
  const [text, setText] = useState(product.text || '');
  const [price, setPrice] = useState(String(product.price || ''));
  const [category, setCategory] = useState<ProductCategory>(() => {
    const productCategory = (product.category as string) || '';
    switch (productCategory) {
      case 'STATIONERY':
        return ProductCategory.STATIONERY;
      case 'CLOTHING':
        return ProductCategory.CLOTHING;
      case 'HOBBIES':
        return ProductCategory.HOBBIES;
      case 'BEAUTY':
        return ProductCategory.BEAUTY;
      case 'BOOKS':
        return ProductCategory.BOOKS;
      default:
        return ProductCategory.OTHERS;
    }
  });

  // ── 마니또 전용 날짜 상태
  const today = new Date().toISOString().split('T')[0]; // yyyy-MM-dd
  const [fromDate, setFromDate] = useState((product as any).fromDate ?? today);
  const [toDate, setToDate] = useState((product as any).toDate ?? today);

  // ── 이미지 관리 (imageUrl를 우선, 없으면 구형(images)도 허용)
  const initialImages = (product as any).imageUrl ?? (product as any).images ?? [];
  const [imageUrls, setImageUrls] = useState<string[]>(initialImages);
  const [newImageFiles, setNewImageFiles] = useState<File[]>([]);
  const [previewUrls, setPreviewUrls] = useState<string[]>([]);
  const [activeIdx, setActiveIdx] = useState(0);

  // 모든 이미지 (기존 + 새로운)
  const allImages = useMemo(() => [...imageUrls, ...previewUrls], [imageUrls, previewUrls]);
  const activeImg = allImages[activeIdx];

  // ── UI 상태 (모달)
  const [submitting, setSubmitting] = useState(false);
  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [errorHeading, setErrorHeading] = useState('입력 오류');
  const [errorConfirmText, setErrorConfirmText] = useState('확인');
  const [errorOnConfirm, setErrorOnConfirm] = useState<(() => void) | null>(null);

  // 새 이미지 미리보기 생성/정리
  useEffect(() => {
    const urls = newImageFiles.map((f) => URL.createObjectURL(f));
    setPreviewUrls(urls);
    return () => urls.forEach((u) => URL.revokeObjectURL(u));
  }, [newImageFiles]);

  // 이미지 파일 선택
  const handleImageChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const files = e.target.files;
      if (!files) return;

      const arr = Array.from(files);
      const totalImages = imageUrls.length + arr.length;

      if (totalImages > maxFiles) {
        setErrorHeading('입력 오류');
        setErrorMessage(`최대 ${maxFiles}개의 이미지만 업로드할 수 있습니다.`);
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      setNewImageFiles(arr);
    },
    [imageUrls.length, maxFiles],
  );

  // 기존/새 이미지 제거
  const removeExistingImage = useCallback((index: number) => {
    setImageUrls((prev) => prev.filter((_, i) => i !== index));
  }, []);
  const removeNewImage = useCallback((index: number) => {
    setNewImageFiles((prev) => prev.filter((_, i) => i !== index));
  }, []);

  // 이미지 선택
  const selectImage = useCallback((index: number) => setActiveIdx(index), []);

  // S3 업로드
  const uploadImageToS3 = async (file: File): Promise<string> => {
    const pngFile = await toPngFile(file);
    const typeSeg = String(fixedType || 'item').toLowerCase();
    const nameSeg = safeSegment(String(name || 'product'));
    const key = `product/${typeSeg}/${nameSeg}_${Date.now()}.png`;
    return uploadToS3(pngFile, key);
  };

  // 제출
  const handleSubmit = useCallback(async () => {
    // productId 파라미터 검증
    if (!productIdParam) {
      setErrorHeading('잘못된 접근');
      setErrorMessage('상품 ID가 유효하지 않습니다. 목록으로 이동합니다.');
      setErrorConfirmText('목록으로');
      setErrorOnConfirm(() => () => navigate('/products/item'));
      setShowErrorModal(true);
      return;
    }

    // 유효성 검증
    if (!name.trim()) {
      setErrorHeading('입력 오류');
      setErrorMessage(`${noun}명을 입력해주세요.`);
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    if (name.trim().length > 100) {
      setErrorHeading('입력 오류');
      setErrorMessage(`${noun}명은 100자 이하로 입력해주세요. (현재: ${name.trim().length}자)`);
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    if (text.trim().length > 255) {
      setErrorHeading('입력 오류');
      setErrorMessage(`${noun} 설명은 255자 이하로 입력해주세요. (현재: ${text.trim().length}자)`);
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    const priceNum = parseInt(price.replace(/,/g, ''), 10);
    if (!Number.isFinite(priceNum) || priceNum < 100 || priceNum % 10 !== 0) {
      setErrorHeading('입력 오류');
      setErrorMessage('가격은 100원 이상이며 10원 단위여야 합니다.');
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    try {
      setSubmitting(true);

      // 새 이미지 업로드
      const uploadedImageUrls: string[] = [];
      for (const file of newImageFiles) {
        const uploadedUrl = await uploadImageToS3(file);
        uploadedImageUrls.push(uploadedUrl);
      }

      // 최종 이미지 배열
      const finalImageUrls = [...imageUrls, ...uploadedImageUrls];

      if (fixedType === ProductType.MANITO) {
        // 마니또 전용 API 사용
        const manitoPayload = {
          name: name.trim(),
          text: text.trim(),
          images: finalImageUrls,
          price: priceNum,
          fromDate,
          toDate,
        };

        await updateManito(String(productIdParam), manitoPayload);

        // 성공 시 마니또 상세 페이지로 이동
        navigate(`/products/manito/${productIdParam}`);
      } else {
        // 일반 상품 수정
        const payload: UpdateProductRequest = {
          name: name.trim(),
          text: text.trim(),
          images: finalImageUrls,
          category: category,
          price: priceNum,
          type: product.type,
        };

        await updateProduct(String(productIdParam), payload);

        // 성공 시 이동
        navigate(
          '/products/item?success=updated&message=' + encodeURIComponent('상품이 수정되었습니다.'),
        );
      }
    } catch (e: any) {
      const err = e?.response?.data ?? e ?? {};
      const code = err?.code;
      const status = err?.status;

      if (status === 403 || code === 'ACCESS_DENIED') {
        setErrorHeading('권한 없음');
        setErrorMessage('본인이 등록한 상품만 수정할 수 있습니다.');
      } else if (code === 'PRODUCT_ALREADY_SOLD') {
        setErrorHeading('수정 불가');
        setErrorMessage('판매가 완료된 상품은 수정할 수 없습니다.');
      } else if (status === 401 || code === 'UNAUTHORIZED') {
        setErrorHeading('로그인이 필요합니다');
        setErrorMessage('인증이 필요합니다. 로그인 페이지로 이동할게요.');
        setErrorConfirmText('로그인하기');
        setErrorOnConfirm(() => () => navigate('/login'));
      } else if (status >= 500) {
        setErrorHeading('서버 오류');
        setErrorMessage('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
      } else {
        setErrorHeading('수정 실패');
        setErrorMessage(err?.message ?? '요청 처리 중 오류가 발생했습니다.');
      }

      setErrorConfirmText('확인');
      setShowErrorModal(true);
    } finally {
      setSubmitting(false);
    }
  }, [
    name,
    text,
    price,
    category,
    showCategory,
    imageUrls,
    newImageFiles,
    product.type,
    navigate,
    noun,
    productIdParam,
    fromDate,
    toDate,
  ]);

  return (
    <div className="mx-auto max-w-6xl px-3 pt-[var(--navbar-h,64px)] md:px-4">
      <div className="py-6">
        <div className="grid grid-cols-1 items-stretch gap-8 lg:grid-cols-2">
          {/* 왼쪽: 이미지 섹션 */}
          <section className="h-full">
            <div className="flex h-full flex-col overflow-hidden rounded-2xl border bg-white p-3 shadow">
              {/* 메인 이미지 */}
              <div className="aspect-square w-full overflow-hidden rounded-xl bg-gray-50">
                {activeImg ? (
                  <img
                    src={activeImg}
                    alt={product.name || 'preview'}
                    className="h-full w-full object-contain"
                  />
                ) : (
                  <div className="grid h-full w-full place-items-center text-6xl text-neutral-500">
                    🖼️
                  </div>
                )}
              </div>

              {/* 썸네일 */}
              {allImages.length > 0 && (
                <div className="mt-3 grid grid-cols-3 gap-2">
                  {allImages.map((src, i) => {
                    const isExisting = i < imageUrls.length;
                    return (
                      <div key={src + i} className="relative">
                        <button
                          type="button"
                          onClick={() => selectImage(i)}
                          className={`aspect-square w-full overflow-hidden rounded-lg border ${
                            i === activeIdx
                              ? 'ring-2 ring-brand-main-500'
                              : 'hover:ring-2 hover:ring-brand-point-500'
                          }`}
                        >
                          <img
                            src={src}
                            alt={`preview-${i}`}
                            className="h-full w-full object-cover"
                          />
                        </button>

                        {/* 이미지 삭제 */}
                        <button
                          type="button"
                          onClick={() =>
                            isExisting
                              ? removeExistingImage(i)
                              : removeNewImage(i - imageUrls.length)
                          }
                          className="hover:bg-error-700 absolute -right-1 -top-1 flex h-6 w-6 items-center justify-center rounded-full bg-error-600 text-xs font-bold text-white"
                          title="이미지 삭제"
                        >
                          <X />
                        </button>
                      </div>
                    );
                  })}
                </div>
              )}

              {/* 업로드 컨트롤 */}
              <div className="mt-4">
                <label className="block text-sm font-medium text-neutral-700">
                  {fixedType === ProductType.MANITO ? '마니또' : '상품'} 이미지 업로드 (
                  {allImages.length}/{maxFiles})
                </label>
                <input
                  type="file"
                  accept="image/*"
                  multiple
                  className="mt-2 block w-full cursor-pointer rounded-lg border bg-white px-3 py-2 text-sm"
                  onChange={handleImageChange}
                />
                <p className="mt-2 text-xs text-neutral-500">
                  최대 {maxFiles}장. 미리보기는 로컬에서만 보입니다.
                </p>
              </div>
            </div>
          </section>

          {/* 오른쪽: 폼 */}
          <section className="h-full">
            <div className="flex h-full flex-col rounded-2xl border bg-white p-5 shadow">
              <h2 className="mb-3 text-xl font-semibold">{noun} 수정</h2>

              <div className="grid grid-cols-1 gap-4">
                <div>
                  <label className="mb-1 flex items-center justify-between text-sm font-medium">
                    <span>{noun}명</span>
                    <span
                      className={`text-xs ${name.length > 100 ? 'text-red-500' : 'text-gray-500'}`}
                    >
                      {name.length}/100
                    </span>
                  </label>
                  <InputText
                    id="name"
                    size="lg"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder={`예) ${
                      fixedType === ProductType.MANITO
                        ? '금융 용어 좀 알려주세요~~!!!'
                        : '갤럭시 S23'
                    }`}
                    className={
                      name.length > 100
                        ? 'border-red-300 focus:border-red-500 focus:ring-red-500'
                        : ''
                    }
                  />
                  {name.length > 100 && (
                    <div className="mt-1 text-xs text-red-600">
                      상품명은 100자 이하로 입력해주세요.
                    </div>
                  )}
                </div>

                <div className={`grid ${showCategory ? 'grid-cols-2' : 'grid-cols-1'} gap-4`}>
                  {showCategory && (
                    <div>
                      <label className="mb-1 block text-sm font-medium">카테고리</label>
                      <DropdownSelect
                        options={[
                          { label: '학용품', value: ProductCategory.STATIONERY },
                          { label: '의류', value: ProductCategory.CLOTHING },
                          { label: '취미', value: ProductCategory.HOBBIES },
                          { label: '미용', value: ProductCategory.BEAUTY },
                          { label: '도서', value: ProductCategory.BOOKS },
                          { label: '기타', value: ProductCategory.OTHERS },
                        ]}
                        value={category}
                        onChange={(v) => setCategory(v as ProductCategory)}
                      />
                    </div>
                  )}

                  <div>
                    <label className="mb-1 block text-sm font-medium">가격(쌀)</label>
                    <InputText
                      id="price"
                      type="numeric"
                      size="lg"
                      value={price}
                      onChange={(e) => {
                        const v = e.target.value.replace(/[^\d,]/g, '');
                        setPrice(v);
                      }}
                      placeholder="예) 50,000"
                      inputMode="numeric"
                    />
                  </div>
                </div>
                <div className="flex-1">
                  <label className="mb-1 flex items-center justify-between text-sm font-medium">
                    <span>설명</span>
                    <span
                      className={`text-xs ${text.length > 255 ? 'text-red-500' : 'text-gray-500'}`}
                    >
                      {text.length}/255
                    </span>
                  </label>
                  <textarea
                    className={`h-full min-h-[200px] w-full resize-none rounded-lg border px-3 py-2 ${
                      text.length > 255
                        ? 'border-red-300 focus:border-red-500 focus:ring-red-500'
                        : ''
                    }`}
                    value={text}
                    onChange={(e) => setText(e.target.value)}
                    placeholder={
                      fixedType === ProductType.MANITO
                        ? `예) ${noun}의 설명입니다`
                        : `예) 깨끗한 상태의 ${noun}입니다`
                    }
                  />
                  {text.length > 255 && (
                    <div className="mt-1 text-xs text-red-600">
                      설명은 255자 이하로 입력해주세요.
                    </div>
                  )}
                </div>

                {/* 마니또 전용: 날짜 선택 */}
                {fixedType === ProductType.MANITO && (
                  <div className="mb-6 mt-12">
                    <label className="mb-3 block text-sm font-medium">마니또 기간</label>
                    <div className="relative z-10">
                      <ManitoDatePicker
                        startDate={fromDate}
                        endDate={toDate}
                        onRangeChange={(start, end) => {
                          setFromDate(start);
                          setToDate(end);
                        }}
                      />
                    </div>
                  </div>
                )}
              </div>

              <div className="mt-auto flex justify-end gap-3 pt-8">
                <Button
                  type="button"
                  disabled={submitting}
                  onClick={() => navigate(-1)}
                  variant="ghost"
                  rounded="full"
                  size="md"
                >
                  취소
                </Button>
                <Button
                  type="button"
                  disabled={submitting}
                  onClick={handleSubmit}
                  variant="primary"
                  rounded="full"
                  size="md"
                >
                  {submitting ? '수정 중…' : '수정하기'}
                </Button>
              </div>
            </div>
          </section>
        </div>
      </div>

      {/* 에러 모달 */}
      <ConfirmModal
        open={showErrorModal}
        title={errorHeading}
        heading={errorMessage}
        confirmText={errorConfirmText}
        onConfirm={() => {
          setShowErrorModal(false);
          errorOnConfirm?.();
          setErrorOnConfirm(null);
        }}
        variant="warning"
      />
    </div>
  );
}
