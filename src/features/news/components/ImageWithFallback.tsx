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
    const sources = React.useMemo(
      () => [src ?? '', ...fallbacks].filter(Boolean),
      [src, fallbacks],
    );
    const [status, setStatus] = React.useState<'idle' | 'loading' | 'loaded' | 'error'>(
      sources.length ? 'loading' : 'error',
    );

    const currentSrc = sources[currentSrcIndex];

    // src 변경 시 상태 초기화
    React.useEffect(() => {
      setCurrentSrcIndex(0);
      setStatus(sources.length ? 'loading' : 'error');
      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [src, fallbacks.join('|')]);

    const handleLoad = (e: React.SyntheticEvent<HTMLImageElement>) => {
      setStatus('loaded');
      onLoad?.(e);
    };

    const handleError = (e: React.SyntheticEvent<HTMLImageElement>) => {
      if (currentSrcIndex < sources.length - 1) {
        // 다음 fallback 시도
        setCurrentSrcIndex((i) => i + 1);
        setStatus('loading');
      } else {
        setStatus('error');
      }
      onError?.(e);
    };

    const showImg = status === 'loaded' || status === 'loading';
    const showSkeletonUI = showSkeleton && status === 'loading';
    const showFallbackUI = status === 'error';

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
                <span className="select-none text-sm font-medium text-gray-400">
                  이미지를 불러올 수 없습니다
                </span>
              ))
            ) : (
              <span className="select-none text-sm text-gray-300">로딩 중…</span>
            )}
          </span>
        )}

        {/* 실제 이미지 */}
        {showImg && currentSrc && (
          <img
            ref={ref}
            src={currentSrc}
            alt={alt}
            onLoad={handleLoad}
            onError={handleError}
            className={clsx(
              'block transition-opacity duration-300',
              status === 'loaded' ? 'opacity-100' : 'opacity-0',
              className,
            )}
            {...imgProps}
          />
        )}
      </span>
    );
  },
);

ImageWithFallback.displayName = 'ImageWithFallback';

export default ImageWithFallback;
