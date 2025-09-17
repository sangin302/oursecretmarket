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
  scrollPrev: () => void;
  scrollNext: () => void;
};

const CarouselContext = React.createContext<CarouselCtx | null>(null);

export type CarouselApi = EmblaCarouselType;

export interface CarouselProps extends React.HTMLAttributes<HTMLDivElement> {
  opts?: EmblaOptionsType;
  setApi?: (api: CarouselApi) => void;
}

/**
 * Root
 */
export function Carousel({ className, opts, setApi, children, ...rest }: CarouselProps) {
  const [viewportRef, api] = useEmblaCarousel(opts);
  const [canScrollPrev, setCanScrollPrev] = React.useState(false);
  const [canScrollNext, setCanScrollNext] = React.useState(false);

  const onSelect = React.useCallback(() => {
    if (!api) return;
    setCanScrollPrev(api.canScrollPrev());
    setCanScrollNext(api.canScrollNext());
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

/**
 * Viewport + Container
 * 사용 예) <CarouselContent className="-ml-6"> ... <CarouselItem className="pl-6 basis-1/3" />
 */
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

/**
 * Slide
 * 기본적으로 한 화면 꽉 채우기(basis-full). 필요 시 외부에서 basis-1/3 처럼 덮어쓰기.
 */
export type CarouselItemProps = React.HTMLAttributes<HTMLDivElement>;
export function CarouselItem({ className, children, ...rest }: CarouselItemProps) {
  return (
    <div
      className={cn(
        // embla slide 권장 스타일
        'min-w-0 shrink-0 grow-0 basis-full',
        // 간격(gap) 제어는 부모에서 -ml / pl로 처리
        className,
      )}
      {...rest}
    >
      {children}
    </div>
  );
}

/**
 * Prev / Next Buttons
 * (아이콘 외부 패키지 없이 간단한 SVG 사용)
 */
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
        'inline-flex items-center justify-center rounded-full',
        'disabled:cursor-not-allowed disabled:opacity-50',
        className,
      )}
      {...rest}
    >
      {/* Left Chevron */}
      <svg
        viewBox="0 0 24 24"
        width="20"
        height="20"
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
        'inline-flex items-center justify-center rounded-full',
        'disabled:cursor-not-allowed disabled:opacity-50',
        className,
      )}
      {...rest}
    >
      {/* Right Chevron */}
      <svg
        viewBox="0 0 24 24"
        width="20"
        height="20"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
      >
        <path d="M9 6l6 6-6 6" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </button>
  );
}
