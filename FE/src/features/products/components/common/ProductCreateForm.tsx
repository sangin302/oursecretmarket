// src/features/products/components/common/ProductCreateForm.tsx
import { useMemo, useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { ProductType } from '../../types/enum/product.type.enum';
import { ProductCategory } from '../../types/enum/product.category.enum';
import type { CreateProductRequest, CreateProductResponse } from '../../types/products.model';
import { createProduct } from '../../services/products.service';
import ImageUploadSection from './ImageUploadSecion';
import InputText from '../../../../components/atoms/InputText';
import { DropdownSelect } from '../../../../components/blocks/DropdownSelect';
import { ConfirmModal } from '../../../../components/blocks/ConfirmModal';
import { AD_TIER_PRESETS, formatMoney } from '../../types/adtier.model';
import { useLoginInfoStore } from '../../../auth/stores/useLoginInfoStore';
import { createManito } from '../../services/manito.service';
import ManitoDatePicker from './ManitoDatePicker';

type BaseFormState = {
  name: string;
  text: string;
  price: string;
  adEnabled: boolean;
  adTierId?: number;
  fromDate?: string; // yyyy-MM-dd
  toDate?: string; // yyyy-MM-dd
};

type Props = {
  /** ITEM이면 상품 UI(카테고리 포함), MANITO면 마니또 UI(카테고리 제거) */
  fixedType: ProductType;
  initial?: Partial<BaseFormState & { category?: ProductCategory }>;
  maxFiles?: number; // 기본 3
};

export default function ProductCreateForm({ fixedType, initial, maxFiles = 3 }: Props) {
  const navigate = useNavigate();
  const { refreshUserInfo } = useLoginInfoStore();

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

  // 마니또 전용 날짜 상태
  const today = new Date().toISOString().split('T')[0]; // yyyy-MM-dd
  const [fromDate, setFromDate] = useState(initial?.fromDate ?? today);
  const [toDate, setToDate] = useState(initial?.toDate ?? today);

  // ── 이미지
  const [files, setFiles] = useState<File[]>([]);
  const [previewUrls, setPreviewUrls] = useState<string[]>([]);
  const [activeIdx, setActiveIdx] = useState(0);
  const activeImg = previewUrls[activeIdx];

  // ── UI 상태 (모달)
  const [submitting, setSubmitting] = useState(false);
  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [errorHeading, setErrorHeading] = useState('입력 오류');
  const [errorConfirmText, setErrorConfirmText] = useState('확인');
  const [errorOnConfirm, setErrorOnConfirm] = useState<(() => void) | null>(null);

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
        setErrorHeading('입력 오류');
        setErrorMessage(`최대 ${maxFiles}개의 파일만 선택할 수 있습니다.`);
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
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
    if (!Number.isFinite(priceNum)) {
      setErrorHeading('입력 오류');
      setErrorMessage('가격을 입력해주세요.');
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }
    // 서버 정책 미리 검증: 100원 이상 & 10원 단위
    if (priceNum < 100 || priceNum % 10 !== 0) {
      setErrorHeading('입력 오류');
      setErrorMessage('가격은 100원 이상이며 10원 단위여야 합니다.');
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    if (adEnabled && files.length === 0) {
      setErrorHeading('입력 오류');
      setErrorMessage('광고 활성화 시 최소 1개의 이미지가 필요합니다.');
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
      setShowErrorModal(true);
      return;
    }

    // 마니또의 경우 날짜 검증
    if (fixedType === ProductType.MANITO) {
      if (!fromDate || !toDate) {
        setErrorHeading('입력 오류');
        setErrorMessage('마니또 기간을 선택해주세요.');
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      const startDate = new Date(fromDate + 'T00:00:00');
      const endDate = new Date(toDate + 'T00:00:00');
      const todayDate = new Date();
      todayDate.setHours(0, 0, 0, 0);

      if (startDate < todayDate) {
        setErrorHeading('입력 오류');
        setErrorMessage('시작일은 오늘 또는 미래여야 합니다.');
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      if (endDate < startDate) {
        setErrorHeading('입력 오류');
        setErrorMessage('종료일은 시작일보다 빠를 수 없습니다.');
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      const diffDays = Math.ceil((endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24));
      if (diffDays > 7) {
        setErrorHeading('입력 오류');
        setErrorMessage('마니또 기간은 최대 7일입니다.');
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }
    }

    try {
      setSubmitting(true);

      if (fixedType === ProductType.MANITO) {
        // 마니또 전용 API 호출
        const manitoPayload = {
          name: name.trim(),
          text: text.trim(),
          images: files,
          price: priceNum,
          adTierId: adEnabled ? adTierId : undefined,
          fromDate,
          toDate,
        };
        const result = await createManito(manitoPayload);

        // 광고 등록 성공 시 사용자 정보 갱신
        if (adEnabled && adTierId) {
          await refreshUserInfo();
        }

        const id = String(result?.manitoId ?? '');
        navigate(id ? `/products/manito/${id}` : `/products/manito`, { replace: true });
      } else {
        // 기존 상품 등록 로직
        const payload: CreateProductRequest = {
          name: name.trim(),
          text: text.trim(),
          images: files,
          type: fixedType,
          category: showCategory ? category : ProductCategory.OTHERS,
          price: priceNum,
          adTierId: adEnabled ? adTierId : undefined,
        };

        const result = await createProduct(payload);
        const res = result as CreateProductResponse;

        // 광고 등록 성공 시 사용자 정보 갱신
        if (adEnabled && adTierId) {
          await refreshUserInfo();
        }

        // CreateProductResponse 구조에 따라 productId 추출
        const id = String(res?.productId ?? '');
        const t = String(res?.type ?? fixedType).toLowerCase();

        navigate(
          id
            ? `/products/${t === ProductType.MANITO ? 'manito' : 'item'}/${id}`
            : `/products/${t === ProductType.MANITO ? 'manito' : 'item'}`,
          { replace: true },
        );
      }
    } catch (e: any) {
      // ---- 예외 처리 시작 ----
      const err = e?.response?.data ?? e ?? {};
      const code = err?.code;
      const status = err?.status;

      // 1) 인증 실패
      if (status === 401 || code === 'UNAUTHORIZED') {
        setErrorHeading('로그인이 필요합니다');
        setErrorMessage('인증이 필요합니다. 로그인 페이지로 이동할게요.');
        setErrorConfirmText('로그인하기');
        setErrorOnConfirm(() => () => navigate('/login'));
        setShowErrorModal(true);
        return;
      }

      // 2) 쌀 부족으로 광고 등록 실패
      if (code === 'PRODUCT_INSUFFICIENT_SSAL') {
        setErrorHeading('광고 설정 실패');
        setErrorMessage(
          err?.message ??
            '쌀이 부족하여 광고 티어를 설정할 수 없습니다. 광고를 비활성화하거나 낮은 티어를 선택해 주세요.',
        );
        setErrorConfirmText('광고 비활성화');
        setErrorOnConfirm(() => () => {
          setAdEnabled(false);
          setAdTierId(undefined);
        });
        setShowErrorModal(true);
        return;
      }

      // 3) 입력값 오류(400) - 세부 필드 메시지 정리
      if (code === 'VALIDATION_FAILED' || (status === 400 && err?.data?.errors)) {
        const errors: Array<{
          field?: string;
          code?: string;
          reason?: string;
          rejectedValue?: unknown;
        }> = err?.data?.errors ?? [];

        const fieldName: Record<string, string> = {
          price: '가격',
          images: '이미지',
          image: '이미지',
          name: '이름',
          text: '설명',
          category: '카테고리',
        };

        const detail = errors
          .map((x) => {
            const f = x.field ? (fieldName[x.field] ?? x.field) : '';
            const reason = x.reason ?? x.code ?? '유효하지 않습니다';
            return f ? `• ${f}: ${reason}` : `• ${reason}`;
          })
          .join('\n');

        setErrorHeading('입력값 오류');
        setErrorMessage(detail || (err?.message ?? '입력값이 유효하지 않습니다.'));
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      // 4) 서버 오류(500)
      if (status >= 500 || code === 'INTERNAL_SERVER_ERROR') {
        setErrorHeading('서버 오류');
        setErrorMessage('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
        setErrorConfirmText('확인');
        setErrorOnConfirm(() => null);
        setShowErrorModal(true);
        return;
      }

      // 5) 그 외 기본 처리
      setErrorHeading('등록 실패');
      setErrorMessage(err?.message ?? '요청 처리 중 오류가 발생했습니다.');
      setErrorConfirmText('확인');
      setErrorOnConfirm(() => null);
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
    fromDate,
    toDate,
    refreshUserInfo,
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
                  placeholder={`예) ${fixedType === ProductType.MANITO ? '금융 용어 좀 알려주세요~~!!!' : '갤럭시 S23'}`}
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

              <div className={showCategory ? 'grid grid-cols-2 gap-4' : 'grid grid-cols-1 gap-4'}>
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

                {/* 아이템일 때는 여기에 가격 필드 추가 */}
                {fixedType === ProductType.ITEM && (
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
                )}
              </div>

              {/* 마니또일 때는 광고 설정과 가격을 한 행에, 아이템일 때는 광고 설정만 별도 블록 */}
              {fixedType === ProductType.MANITO ? (
                <div className="grid grid-cols-2 gap-4">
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
              ) : (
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
              )}

              {adEnabled && (
                <div>
                  <label className="mb-1 block text-sm font-medium">광고 티어 선택</label>
                  <DropdownSelect
                    options={AD_TIER_PRESETS.map((t) => ({
                      // 드롭다운에서 한 눈에 보이도록 가격/가중치 포함
                      label: `${t.name} · ${formatMoney(t.price)} ssal · 가중치 ${t.weight}`,
                      value: String(t.id), // ← 서버에 보낼 adTierId
                    }))}
                    value={String(adTierId || 1)}
                    onChange={(v) => setAdTierId(Number(v))}
                  />

                  {/* 선택된 티어 상세 안내 */}
                  <AdTierHint adTierId={adTierId} />
                </div>
              )}

              <div>
                <label className="mb-1 flex items-center justify-between text-sm font-medium">
                  <span>설명</span>
                  <span
                    className={`text-xs ${text.length > 255 ? 'text-red-500' : 'text-gray-500'}`}
                  >
                    {text.length}/255
                  </span>
                </label>
                <textarea
                  className={`min-h-[120px] w-full rounded-lg border px-3 py-2 ${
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
                  <div className="mt-1 text-xs text-red-600">설명은 255자 이하로 입력해주세요.</div>
                )}
              </div>

              {/* 마니또 전용: 날짜 선택 */}
              {fixedType === ProductType.MANITO && (
                <div>
                  <ManitoDatePicker
                    startDate={fromDate}
                    endDate={toDate}
                    onRangeChange={(start, end) => {
                      setFromDate(start);
                      setToDate(end);
                    }}
                  />
                </div>
              )}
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
// ── 선택된 티어 상세 안내(가격·가중치)
export function AdTierHint({ adTierId }: { adTierId?: number }) {
  const tier = AD_TIER_PRESETS.find((t) => t.id === (adTierId ?? 1));
  if (!tier) return null;
  return (
    <div className="mt-2 rounded-lg border bg-amber-50 px-3 py-2 text-[13px] text-amber-800">
      <div className="font-semibold">
        {tier.name} : {formatMoney(tier.price)} ssal
      </div>
      <div className="mt-0.5">
        노출 가중치: <span className="font-semibold">{tier.weight}</span>
      </div>
      <div className="mt-1 text-[12px] text-amber-700/80">
        티어가 높을수록 상단 노출 가능성이 커집니다.
      </div>
    </div>
  );
}
