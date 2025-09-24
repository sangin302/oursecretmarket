// src/components/blocks/Carousel.tsx
import * as React from 'react';
import useEmblaCarousel, { type UseEmblaCarouselType } from 'embla-carousel-react';
import type { EmblaCarouselType, EmblaOptionsType } from 'embla-carousel';

function cn(...parts: Array<string | false | null | undefined>) {
  return parts.filter(Boolean).join(' ');
}

type CarouselCtx = {
  api: EmblaCarouselType | null;
  viewportRef: UseEmblaCarouselType[0];
  canScrollPrev: boolean;
  canScrollNext: boolean;
  selectedIndex: number;
  scrollPrev: () => void;
  scrollNext: () => void;
};

const CarouselContext = React.createContext<CarouselCtx | null>(null);

export type CarouselApi = EmblaCarouselType;

export interface CarouselProps extends React.HTMLAttributes<HTMLDivElement> {
  opts?: EmblaOptionsType;
  setApi?: (api: CarouselApi) => void;
}

/** Root */
export function Carousel({ className, opts, setApi, children, ...rest }: CarouselProps) {
  const [viewportRef, api] = useEmblaCarousel(opts);
  const [canScrollPrev, setCanScrollPrev] = React.useState(false);
  const [canScrollNext, setCanScrollNext] = React.useState(false);
  const [selectedIndex, setSelectedIndex] = React.useState(0);

  const onSelect = React.useCallback(() => {
    if (!api) return;
    setCanScrollPrev(api.canScrollPrev());
    setCanScrollNext(api.canScrollNext());
    setSelectedIndex(api.selectedScrollSnap());
  }, [api]);

  React.useEffect(() => {
    if (!api) return;
    setApi?.(api);
    onSelect();
    api.on('reInit', onSelect);
    api.on('select', onSelect);
    return () => {
      api.off('reInit', onSelect);
      api.off('select', onSelect);
    };
  }, [api, setApi, onSelect]);

  const scrollPrev = React.useCallback(() => api && api.scrollPrev(), [api]);
  const scrollNext = React.useCallback(() => api && api.scrollNext(), [api]);

  const ctx: CarouselCtx = {
    api: api ?? null,
    viewportRef,
    canScrollPrev,
    canScrollNext,
    selectedIndex,
    scrollPrev,
    scrollNext,
  };

  return (
    <CarouselContext.Provider value={ctx}>
      <div className={cn('relative', className)} {...rest}>
        {children}
      </div>
    </CarouselContext.Provider>
  );
}

/** Viewport + Container */
export type CarouselContentProps = React.HTMLAttributes<HTMLDivElement>;
export function CarouselContent({ className, children, ...rest }: CarouselContentProps) {
  const ctx = React.useContext(CarouselContext);
  if (!ctx) throw new Error('CarouselContent must be used within <Carousel>');

  return (
    <div ref={ctx.viewportRef} className="overflow-hidden">
      <div className={cn('flex', className)} {...rest}>
        {children}
      </div>
    </div>
  );
}

/** Slide */
export type CarouselItemProps = React.HTMLAttributes<HTMLDivElement> & { index?: number };
export function CarouselItem({ className, children, index, ...rest }: CarouselItemProps) {
  const ctx = React.useContext(CarouselContext);
  const isSelected = typeof index === 'number' && ctx ? ctx.selectedIndex === index : false;

  return (
    <div
      data-selected={isSelected ? 'true' : 'false'}
      className={cn(
        'min-w-0 shrink-0 grow-0 basis-full',
        'transition-all duration-300',
        // 가운데 카드 강조
        isSelected
          ? 'scale-100 opacity-100 ring-1 ring-emerald-100 drop-shadow-xl'
          : 'scale-[0.96] opacity-70',
        className,
      )}
      {...rest}
    >
      {children}
    </div>
  );
}

/** Prev / Next Buttons */
export type ControlBtnProps = React.ButtonHTMLAttributes<HTMLButtonElement> & { asChild?: boolean };

export function CarouselPrevious({ className, disabled, ...rest }: ControlBtnProps) {
  const ctx = React.useContext(CarouselContext);
  if (!ctx) throw new Error('CarouselPrevious must be used within <Carousel>');
  const isDisabled = disabled ?? !ctx.canScrollPrev;

  return (
    <button
      type="button"
      aria-label="Previous slide"
      onClick={ctx.scrollPrev}
      disabled={isDisabled}
      className={cn(
        'absolute left-0 top-1/2 z-10 -translate-y-1/2',
        'grid h-9 w-9 place-items-center rounded-full bg-white shadow-lg ring-1 ring-black/5',
        'disabled:cursor-not-allowed disabled:opacity-40',
        'hover:brightness-95',
        className,
      )}
      {...rest}
    >
      <svg
        viewBox="0 0 24 24"
        width="18"
        height="18"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
      >
        <path d="M15 18l-6-6 6-6" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </button>
  );
}

export function CarouselNext({ className, disabled, ...rest }: ControlBtnProps) {
  const ctx = React.useContext(CarouselContext);
  if (!ctx) throw new Error('CarouselNext must be used within <Carousel>');
  const isDisabled = disabled ?? !ctx.canScrollNext;

  return (
    <button
      type="button"
      aria-label="Next slide"
      onClick={ctx.scrollNext}
      disabled={isDisabled}
      className={cn(
        'absolute right-0 top-1/2 z-10 -translate-y-1/2',
        'grid h-9 w-9 place-items-center rounded-full bg-white shadow-lg ring-1 ring-black/5',
        'disabled:cursor-not-allowed disabled:opacity-40',
        'hover:brightness-95',
        className,
      )}
      {...rest}
    >
      <svg
        viewBox="0 0 24 24"
        width="18"
        height="18"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
      >
        <path d="M9 6l6 6-6 6" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </button>
  );
}
