// src/features/products/components/item-create/ImageUploadSection.tsx
import clsx from 'clsx';
import { ProductType } from '../../types/enum/product.type.enum';
import { X } from 'lucide-react';
interface ImageUploadSectionProps {
  images: string[];
  activeImg?: string;
  activeIdx: number;
  onImageSelect: (index: number) => void;
  files: File[];
  onFileChange: (files: FileList | null) => void;
  maxFiles: number;
  productName: string;
  // 광고 관련 props 추가
  productType: ProductType;
  adEnabled?: boolean;
  showAdWarning?: boolean;
  // 수정 모드용 props
  existingImages?: string[];
  onRemoveExisting?: (index: number) => void;
}

export default function ImageUploadSection({
  images,
  activeImg,
  activeIdx,
  onImageSelect,
  files,
  onFileChange,
  maxFiles,
  productName,
  productType,
  showAdWarning = false,
  existingImages = [],
  onRemoveExisting,
}: ImageUploadSectionProps) {
  return (
    <section className="h-full">
      <div className="flex h-full flex-col overflow-hidden rounded-2xl border bg-white p-3 shadow">
        {/* 메인 이미지 영역 */}
        <div className="aspect-square w-full overflow-hidden rounded-xl bg-bg-elev">
          {activeImg ? (
            <img
              src={activeImg}
              alt={productName || 'preview'}
              className="h-full w-full object-contain"
            />
          ) : (
            <div className="grid h-full w-full place-items-center text-6xl text-neutral-500">
              🖼️
            </div>
          )}
        </div>

        {/* 썸네일 이미지들 */}
        {images.length > 0 && (
          <div className="mt-3 grid grid-cols-3 gap-2">
            {images.map((src, i) => {
              const isExistingImage = i < existingImages.length;
              return (
                <div key={src + i} className="relative">
                  <button
                    type="button"
                    onClick={() => onImageSelect(i)}
                    className={clsx(
                      'aspect-square w-full overflow-hidden rounded-lg border',
                      i === activeIdx
                        ? 'ring-2 ring-brand-main-500'
                        : 'hover:ring-2 hover:ring-brand-point-500',
                    )}
                  >
                    <img src={src} alt={`preview-${i}`} className="h-full w-full object-cover" />
                  </button>

                  {/* 기존 이미지 삭제 버튼 */}
                  {isExistingImage && onRemoveExisting && (
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onRemoveExisting(i);
                      }}
                      className="absolute -right-1 -top-1 flex h-6 w-6 items-center justify-center rounded-full bg-red-500 text-xs font-bold text-white hover:bg-red-600"
                      title="이미지 삭제"
                    >
                      <X />
                    </button>
                  )}
                </div>
              );
            })}
          </div>
        )}

        {/* 광고 활성화 시 썸네일 안내 */}
        {showAdWarning && (
          <div className="mt-3 rounded-lg border border-red-200 bg-red-50 p-3">
            <p className="text-sm font-medium text-red-600">
              ⚠️ 광고의 썸네일은 첫 번째 사진으로 설정됩니다.
            </p>
            <p className="mt-1 text-xs text-red-500">
              광고에 노출될 이미지이므로 신중하게 선택해주세요.
            </p>
          </div>
        )}

        {/* 업로드 컨트롤 */}
        <div className="mt-4">
          <label className="block text-sm font-medium text-neutral-700">
            {productType === ProductType.MANITO ? '마니또' : '상품'} 이미지 업로드 ({files.length}/
            {maxFiles})
          </label>
          <input
            type="file"
            accept="image/*"
            multiple
            className="mt-2 block w-full cursor-pointer rounded-lg border bg-white px-3 py-2 text-sm"
            onChange={(e) => onFileChange(e.currentTarget.files)}
          />
          <p className="mt-2 text-xs text-neutral-500">
            최대 {maxFiles}장. 미리보기는 로컬에서만 보입니다.
          </p>
        </div>
      </div>
    </section>
  );
}
