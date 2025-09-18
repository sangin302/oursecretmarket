// src/features/products/components/common/ProductCreateForm.tsx
import { useMemo, useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { ProductType } from '../../types/enum/product.type.enum';
import { ProductCategory } from '../../types/enum/product.category.enum';
import { ProductAdTier } from '../../types/enum/product.adtier.enum';
import type { CreateProductRequest, CreateProductResponse } from '../../types/products.model';
import { createProduct } from '../../services/products.service';
import ImageUploadSection from './ImageUploadSecion';
import InputText from '../../../../components/atoms/InputText';
import { DropdownSelect } from '../../../../components/blocks/DropdownSelect';
import { ConfirmModal } from '../../../../components/blocks/ConfirmModal';

type BaseFormState = {
  name: string;
  text: string;
  price: string;
  adEnabled: boolean;
  adTierId?: number;
};

type Props = {
  /** ITEM이면 상품 UI(카테고리 포함), MANITO면 마니또 UI(카테고리 제거) */
  fixedType: ProductType;
  initial?: Partial<BaseFormState & { category?: ProductCategory }>;
  maxFiles?: number; // 기본 3
};

const AD_TIER_OPTIONS = [
  { label: '프리미엄 광고', value: ProductAdTier.PREMIUM },
  { label: '베이직 광고', value: ProductAdTier.BASIC },
  { label: '라이트 광고', value: ProductAdTier.LITE },
];

export default function ProductCreateForm({ fixedType, initial, maxFiles = 3 }: Props) {
  const navigate = useNavigate();

  const noun = fixedType === ProductType.MANITO ? '마니또' : '상품';
  const showCategory = fixedType === ProductType.ITEM;

  // ── 폼 상태
  const [name, setName] = useState(initial?.name ?? '');
  const [text, setText] = useState(initial?.text ?? '');
  const [price, setPrice] = useState(initial?.price ?? '');
  const [category, setCategory] = useState<ProductCategory>(
    initial?.category ?? ProductCategory.OTHERS,
  );
  const [adEnabled, setAdEnabled] = useState(!!initial?.adEnabled);
  const [adTierId, setAdTierId] = useState<number | undefined>(initial?.adTierId ?? 1);

  // ── 이미지
  const [files, setFiles] = useState<File[]>([]);
  const [previewUrls, setPreviewUrls] = useState<string[]>([]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = previewUrls[activeIdx];

  // ── UI 상태
  const [submitting, setSubmitting] = useState(false);
  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  // 미리보기 생성/정리
  useEffect(() => {
    const urls = files.map((f) => URL.createObjectURL(f));
    setPreviewUrls(urls);
    setActiveIdx(0);
    return () => urls.forEach((u) => URL.revokeObjectURL(u));
  }, [files]);

  const handleFileChange = useCallback(
    (list: FileList | null) => {
      if (!list) return;
      const arr = Array.from(list);
      if (arr.length > maxFiles) {
        setErrorMessage(`최대 ${maxFiles}개의 파일만 선택할 수 있습니다.`);
        setShowErrorModal(true);
        return;
      }
      setFiles(arr);
    },
    [maxFiles],
  );

  const allImageUrls = useMemo(() => [...previewUrls], [previewUrls]);

  // 제출
  const handleSubmit = useCallback(async () => {
    if (!name.trim()) {
      setErrorMessage(`${noun}명을 입력해주세요.`);
      setShowErrorModal(true);
      return;
    }
    if (!price.trim()) {
      setErrorMessage('가격을 입력해주세요.');
      setShowErrorModal(true);
      return;
    }
    if (adEnabled && files.length === 0) {
      setErrorMessage('광고 활성화 시 최소 1개의 이미지가 필요합니다.');
      setShowErrorModal(true);
      return;
    }

    try {
      setSubmitting(true);

      const payload: CreateProductRequest = {
        name: name.trim(),
        text: text.trim(),
        images: files, // File[] 그대로 → service에서 S3 업로드/URL 변환
        type: fixedType,
        category: showCategory ? category : ProductCategory.OTHERS,
        price: parseInt(price) || 0, // 문자열을 숫자로 변환
        adTierId: adEnabled ? adTierId : undefined,
      } as any;

      const result = await createProduct(payload);
      const res = result as CreateProductResponse;

      const id = String((res as any)?.data?.id ?? (res as any)?.productId ?? '');
      const t = String((res as any)?.data?.type ?? fixedType).toLowerCase();
      // 상품 OR 마니또 등록 후, 상세 페이지로 이동
      navigate(
        id
          ? `/products/${t === ProductType.MANITO ? 'manito' : 'item'}/${id}`
          : `/products/${t === ProductType.MANITO ? 'manito' : 'item'}`,
        { replace: true },
      );
    } catch (e: any) {
      console.error('등록 실패:', e);
      setErrorMessage(`등록 실패: ${e?.message ?? '요청 오류'}`);
      setShowErrorModal(true);
    } finally {
      setSubmitting(false);
    }
  }, [
    name,
    text,
    price,
    adEnabled,
    adTierId,
    files,
    fixedType,
    showCategory,
    category,
    navigate,
    noun,
  ]);

  return (
    <div className="mx-auto max-w-6xl px-3 pt-[var(--navbar-h,64px)] md:px-4">
      <div className="grid grid-cols-1 items-stretch gap-8 py-6 lg:grid-cols-2">
        {/* 좌측: 이미지 업로드 */}
        <ImageUploadSection
          images={allImageUrls}
          activeImg={activeImg}
          activeIdx={activeIdx}
          onImageSelect={setActiveIdx}
          files={files}
          onFileChange={handleFileChange}
          maxFiles={maxFiles}
          productName={name}
          productType={fixedType}
          adEnabled={adEnabled}
          showAdWarning={adEnabled && allImageUrls.length > 0}
        />

        {/* 우측: 폼 */}
        <section className="h-full">
          <div className="flex h-full flex-col overflow-hidden rounded-2xl border bg-white p-5 shadow">
            <h2 className="mb-3 text-xl font-semibold">{noun} 등록</h2>

            <div className="grid grid-cols-1 gap-4">
              <div>
                <label className="mb-1 block text-sm font-medium">{noun}명</label>
                <InputText
                  id="name"
                  size="lg"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder={`예) ${fixedType === ProductType.MANITO ? '코딩 공부 좀 알려주세요~~!!!' : '갤럭시 S23'}`}
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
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
                  <label className="mb-1 block text-sm font-medium">가격(원)</label>
                  <InputText
                    id="price"
                    type="number"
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

                {/* 광고 토글 */}
                <div>
                  <label className="mb-1 block text-sm font-medium">광고 설정</label>
                  <div className="flex items-center space-x-3">
                    <button
                      type="button"
                      onClick={() => setAdEnabled((v) => !v)}
                      className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                        adEnabled ? 'bg-brand-main-500' : 'bg-gray-200'
                      }`}
                    >
                      <span
                        className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${
                          adEnabled ? 'translate-x-6' : 'translate-x-1'
                        }`}
                      />
                    </button>
                    <span
                      className={`text-sm ${adEnabled ? 'text-brand-main-600 font-medium' : 'text-gray-500'}`}
                    >
                      {adEnabled ? '광고 활성화' : '광고 비활성화'}
                    </span>
                  </div>
                </div>
              </div>

              {adEnabled && (
                <div>
                  <label className="mb-1 block text-sm font-medium">광고 티어 선택</label>
                  <DropdownSelect
                    options={AD_TIER_OPTIONS.map((o) => ({ ...o, value: o.value.toString() }))}
                    value={(adTierId || 1).toString()}
                    onChange={(v) => setAdTierId(Number(v))}
                  />
                  <p className="mt-1 text-xs text-gray-500">티어가 높을수록 더 많이 노출됩니다.</p>
                </div>
              )}

              <div>
                <label className="mb-1 block text-sm font-medium">설명</label>
                <textarea
                  className="min-h-[120px] w-full rounded-lg border px-3 py-2"
                  value={text}
                  onChange={(e) => setText(e.target.value)}
                  placeholder={
                    fixedType === ProductType.MANITO
                      ? `예) ${noun}의 설명입니다`
                      : `예) 깨끗한 상태의 ${noun}입니다`
                  }
                />
              </div>
            </div>

            <div className="mt-6 flex gap-3">
              <button
                type="button"
                disabled={submitting}
                onClick={handleSubmit}
                className="rounded-full bg-brand-main-500 px-6 py-2 text-white shadow hover:brightness-95 disabled:opacity-60"
              >
                {submitting ? '등록 중…' : '등록하기'}
              </button>
              <button
                type="button"
                disabled={submitting}
                onClick={() => navigate(-1)}
                className="rounded-full border px-6 py-2 hover:bg-neutral-50 disabled:opacity-60"
              >
                취소
              </button>
            </div>
          </div>
        </section>
      </div>

      <ConfirmModal
        open={showErrorModal}
        title="알림"
        heading="입력 오류"
        description={errorMessage}
        confirmText="확인"
        onConfirm={() => setShowErrorModal(false)}
        onCancel={() => setShowErrorModal(false)}
        variant="warning"
      />
    </div>
  );
}
