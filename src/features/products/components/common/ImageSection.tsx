// src/features/products/components/item-detail/ImageSection.tsx
import clsx from 'clsx';
import type { ProductDetailResponse } from '../../types/products.model';

interface ImageSectionProps {
  product: ProductDetailResponse['data'];
  images: string[];
  activeImg?: string;
  activeIdx: number;
  onImageSelect: (index: number) => void;
}

export default function ImageSection({
  product,
  images,
  activeImg,
  activeIdx,
  onImageSelect,
}: ImageSectionProps) {
  return (
    <section className="h-full">
      <div className="flex h-full flex-col overflow-hidden rounded-2xl border bg-white p-3 shadow">
        <div className="aspect-square w-full overflow-hidden rounded-xl bg-bg-elev">
          {activeImg ? (
            <img src={activeImg} alt={product.name} className="h-full w-full object-contain" />
          ) : (
            <div className="grid h-full w-full place-items-center text-6xl text-neutral-500">
              🖼️
            </div>
          )}
        </div>

        {images.length > 0 && (
          <div className="mt-3 grid grid-cols-3 gap-2">
            {images.map((src, i) => (
              <button
                key={src + i}
                onClick={() => onImageSelect(i)}
                className={clsx(
                  'aspect-square overflow-hidden rounded-xl border bg-white',
                  i === activeIdx
                    ? 'ring-2 ring-brand-main-500'
                    : 'hover:ring-2 hover:ring-brand-point-500',
                )}
              >
                <img
                  src={src}
                  alt={`${product.name} ${i + 1}`}
                  className="h-full w-full object-cover"
                />
              </button>
            ))}
          </div>
        )}

        <div className="mt-4 grid grid-cols-1 gap-2 sm:grid-cols-2">
          <div className="rounded-full bg-brand-main-500/30 px-4 py-2 text-center text-brand-main-700">
            {product.seller?.nickname} 님
          </div>
          <div className="rounded-full bg-brand-main-500/30 px-4 py-2 text-center text-brand-main-700">
            {product.seller?.grade} 학년 {product.seller?.className} 반
          </div>
        </div>
      </div>
    </section>
  );
}
