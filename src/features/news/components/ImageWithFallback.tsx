import * as React from 'react';
import clsx from 'clsx';

type BaseImgProps = React.ImgHTMLAttributes<HTMLImageElement>;

export interface ImageWithFallbackProps extends Omit<BaseImgProps, 'src'> {
  /** 주 이미지 소스 */
  src?: string | null;
  /** 실패 시 대체 이미지(여러 개면 순차 시도) */
  fallbackSrc?: string | string[];
  /** 실패 시 커스텀 렌더링(아이콘/문구 등) */
  fallback?: React.ReactNode;
  /** 로딩 스켈레톤 표시 여부 */
  showSkeleton?: boolean;
  /** 래퍼 클래스 (이미지에 주던 className은 그대로 img에 적용됩니다) */
  wrapperClassName?: string;
  /** 로딩/에러시 배경색 */
  placeholderBgClassName?: string;
}

/**
 * 이미지 로드 실패 시 fallbackSrc들을 순차적으로 시도하고,
 * 모두 실패하면 fallback(커스텀 UI) 또는 기본 플레이스홀더를 보여줍니다.
 * 로딩 중에는 스켈레톤을 표시하고, 로드 완료 시 부드럽게 페이드인됩니다.
 */
export const ImageWithFallback = React.forwardRef<HTMLImageElement, ImageWithFallbackProps>(
  (
    {
      src,
      alt = '',
      fallbackSrc,
      fallback,
      showSkeleton = true,
      className,
      wrapperClassName,
      placeholderBgClassName = 'bg-gray-100',
      onLoad,
      onError,
      ...imgProps
    },
    ref,
  ) => {
    const fallbacks = React.useMemo<string[]>(
      () => (Array.isArray(fallbackSrc) ? fallbackSrc : fallbackSrc ? [fallbackSrc] : []),
      [fallbackSrc],
    );

    const [currentSrcIndex, setCurrentSrcIndex] = React.useState(0);
    const [status, setStatus] = React.useState<'idle' | 'loading' | 'loaded' | 'error'>('idle');
    const [retryKey, setRetryKey] = React.useState(0);

    const sources = React.useMemo(
      () => [src ?? '', ...fallbacks].filter(Boolean),
      [src, fallbacks],
    );

    const currentSrc = sources[currentSrcIndex];

    // src 변경 시 상태 초기화 및 즉시 로딩 시작
    React.useEffect(() => {
      if (sources.length === 0) {
        setStatus('error');
        return;
      }

      setCurrentSrcIndex(0);
      setStatus('loading');
      setRetryKey((prev) => prev + 1);

      // 약간의 지연 후 fallback 표시 (UX 개선)
      const timer = setTimeout(() => {
        console.log('이미지 로딩 시작:', sources[0]);
      }, 50);

      return () => clearTimeout(timer);
      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [src, fallbacks.join('|')]);

    const handleLoad = (e: React.SyntheticEvent<HTMLImageElement>) => {
      setStatus('loaded');
      onLoad?.(e);
    };

    const handleError = (e: React.SyntheticEvent<HTMLImageElement>) => {
      console.warn(`이미지 로딩 실패: ${currentSrc}`, {
        currentIndex: currentSrcIndex,
        totalSources: sources.length,
        error: e.type,
      });

      if (currentSrcIndex < sources.length - 1) {
        // 다음 fallback 시도
        setCurrentSrcIndex((i) => i + 1);
        setStatus('loading');
        console.log(`다음 이미지 시도: ${sources[currentSrcIndex + 1]}`);
      } else {
        setStatus('error');
        console.error('모든 이미지 소스 로딩 실패');
      }
      onError?.(e);
    };

    const showImg = status === 'loaded' || status === 'loading';
    const showSkeletonUI = showSkeleton && status === 'loading' && sources.length > 0;
    const showFallbackUI = status === 'error' || (status === 'idle' && sources.length === 0);

    return (
      <span className={clsx('relative block overflow-hidden', wrapperClassName)}>
        {/* 스켈레톤 / 플레이스홀더 레이어 */}
        {(showSkeletonUI || showFallbackUI) && (
          <span
            className={clsx(
              'absolute inset-0 grid place-items-center',
              placeholderBgClassName,
              showSkeletonUI && 'animate-pulse',
            )}
          >
            {showFallbackUI ? (
              (fallback ?? (
                <div className="flex flex-col items-center justify-center p-4 text-center">
                  <div className="mb-2 text-3xl">📰</div>
                  <span className="select-none text-xs font-medium text-gray-500">뉴스 이미지</span>
                </div>
              ))
            ) : (
              <div className="flex flex-col items-center justify-center">
                <div className="mb-2 h-6 w-6 animate-spin rounded-full border-2 border-gray-300 border-t-brand-main-500"></div>
                <span className="select-none text-xs text-gray-400">로딩 중…</span>
              </div>
            )}
          </span>
        )}

        {/* 실제 이미지 */}
        {showImg && currentSrc && (
          <img
            key={`${currentSrc}-${retryKey}`}
            ref={ref}
            src={currentSrc}
            alt={alt}
            onLoad={handleLoad}
            onError={handleError}
            className={clsx(
              'block transition-opacity duration-300 ease-out',
              status === 'loaded' ? 'opacity-100' : 'opacity-0',
              className,
            )}
            loading="eager"
            decoding="sync"
            referrerPolicy="no-referrer"
            {...imgProps}
          />
        )}
      </span>
    );
  },
);

ImageWithFallback.displayName = 'ImageWithFallback';

export default ImageWithFallback;
