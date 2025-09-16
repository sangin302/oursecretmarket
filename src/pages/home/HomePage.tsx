// src/pages/HomePage.tsx
import { useEffect, useMemo, useRef, useState } from 'react';
import quizImage1 from '../../assets/images/home/quiz_image1.png';
import './homepage.css';

const BRAND_INTRO_COLORS = ['#C7E8D0', '#92D4A4', '#4CAC67', '#2E673E'];

export const HomePage: React.FC = () => {
  const section1 = useRef<HTMLDivElement | null>(null);
  const section2 = useRef<HTMLDivElement | null>(null);
  const section3 = useRef<HTMLDivElement | null>(null);

  const sectionRefs = useMemo(() => [section1, section2, section3], []);

  const [currentSection, setCurrentSection] = useState(0);
  const [sectionAnimations, setSectionAnimations] = useState<boolean[]>([false, false, false]);
  const [showMainContent, setShowMainContent] = useState(false);
  const [showIntro, setShowIntro] = useState(true);
  const [navbarHeight, setNavbarHeight] = useState(64); // 기본값

  // Navbar 높이 실시간 감지
  useEffect(() => {
    const updateNavbarHeight = () => {
      const height =
        parseInt(getComputedStyle(document.documentElement).getPropertyValue('--navbar-h')) || 64;
      setNavbarHeight(height);
    };

    // 초기 설정
    updateNavbarHeight();

    // ResizeObserver로 navbar 높이 변화 감지
    const observer = new ResizeObserver(updateNavbarHeight);
    const navbar = document.querySelector('nav[role="navigation"]');
    if (navbar) {
      observer.observe(navbar);
    }

    // resize 이벤트로도 감지 (fallback)
    window.addEventListener('resize', updateNavbarHeight);

    return () => {
      observer.disconnect();
      window.removeEventListener('resize', updateNavbarHeight);
    };
  }, []);

  // 인트로 타이밍
  useEffect(() => {
    const t1 = setTimeout(
      () => {
        setShowIntro(false);
        const t2 = setTimeout(() => setShowMainContent(true), 400);
        return () => clearTimeout(t2);
      },
      BRAND_INTRO_COLORS.length * 300 + 700,
    );
    return () => clearTimeout(t1);
  }, []);

  // 섹션 스크롤 - navbarHeight state 사용
  const scrollToSection = (index: number) => {
    if (index < 0 || index >= sectionRefs.length) return;

    const el = sectionRefs[index]?.current;
    if (!el) return;

    const elementTop = el.offsetTop;
    const scrollTop = index === 0 ? elementTop - navbarHeight : elementTop;

    window.scrollTo({
      top: scrollTop,
      behavior: 'smooth',
    });
    setCurrentSection(index);
  };

  // 휠 스크롤
  const wheelTimeout = useRef<number | null>(null);
  useEffect(() => {
    const onWheel = (e: WheelEvent) => {
      if (wheelTimeout.current) return;
      wheelTimeout.current = window.setTimeout(() => (wheelTimeout.current = null), 800);

      const delta = e.deltaY;
      const maxIndex = sectionRefs.length - 1;

      if (delta > 0 && currentSection < maxIndex) {
        scrollToSection(currentSection + 1);
      } else if (delta < 0 && currentSection > 0) {
        scrollToSection(currentSection - 1);
      }
    };

    window.addEventListener('wheel', onWheel, { passive: true });
    return () => window.removeEventListener('wheel', onWheel);
  }, [currentSection, sectionRefs.length, navbarHeight]);

  // 키보드 네비게이션
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const maxIndex = sectionRefs.length - 1;

      if (e.key === 'ArrowDown' || e.key === 'PageDown') {
        e.preventDefault();
        if (currentSection < maxIndex) scrollToSection(currentSection + 1);
      } else if (e.key === 'ArrowUp' || e.key === 'PageUp') {
        e.preventDefault();
        if (currentSection > 0) scrollToSection(currentSection - 1);
      }
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [currentSection, sectionRefs.length, navbarHeight]);

  // 화면 클릭
  useEffect(() => {
    const onMouseDown = (e: MouseEvent) => {
      const target = e.target as Element | null;
      if (target && (target.tagName.toLowerCase() === 'button' || target.closest('button'))) return;

      const screenH = window.innerHeight;
      const clickY = e.clientY;
      const maxIndex = sectionRefs.length - 1;

      if (clickY < screenH / 2 && currentSection > 0) {
        scrollToSection(currentSection - 1);
      } else if (clickY >= screenH / 2 && currentSection < maxIndex) {
        scrollToSection(currentSection + 1);
      }
    };
    window.addEventListener('mousedown', onMouseDown);
    return () => window.removeEventListener('mousedown', onMouseDown);
  }, [currentSection, sectionRefs.length, navbarHeight]);

  // IntersectionObserver - 첫 번째 섹션은 paddingTop을 고려
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          const idx = sectionRefs.findIndex((r) => r.current === entry.target);
          if (idx === -1) return;

          if (entry.isIntersecting && entry.intersectionRatio > 0.5) {
            setCurrentSection(idx);
            setSectionAnimations((prev) => {
              const next = [...prev];
              next[idx] = true;
              return next;
            });
          }
        });
      },
      {
        threshold: [0.3, 0.5, 0.7],
        // 첫 번째 섹션은 이미 패딩이 적용되어 있으므로 rootMargin 불필요
        rootMargin: '0px',
      },
    );

    sectionRefs.forEach((r) => r.current && observer.observe(r.current));
    return () => observer.disconnect();
  }, [sectionRefs]);

  const NextArrow = ({ index }: { index: number }) => {
    const isLast = index >= sectionRefs.length - 1;

    return (
      <button
        type="button"
        className="hover:text-brand-main-600 animate-bounce cursor-pointer font-serif text-2xl text-brand-main-500 transition-colors"
        onClick={() => (isLast ? scrollToSection(0) : scrollToSection(index + 1))}
        aria-label={isLast ? '처음 섹션으로' : '다음 섹션으로'}
      >
        {isLast ? '▲' : '▼'}
      </button>
    );
  };

  return (
    <div className="w-full pt-[var(--navbar-h,64px)]">
      {showIntro && <BrandIntro colors={BRAND_INTRO_COLORS} />}

      {/* Section 1 - navbar 높이 고려한 컨테이너 */}
      <section
        ref={section1}
        data-section="0"
        className="relative flex min-h-[calc(100svh-var(--navbar-h,64px))] scroll-mt-[var(--navbar-h,64px)] flex-col items-center justify-center bg-gradient-to-b from-white to-brand-point-500 px-6 text-center"
      >
        <div className={showMainContent ? 'rf-slide-fade-down-in' : 'rf-slide-fade-down-init'}>
          <div className="mb-12">
            <h1 className="text-4xl font-bold leading-snug md:text-5xl">
              <span className="font-bmjua text-brand-main-500">우비장</span>{' '}
              <span className="font-bmjua">QUIZ로</span>
              <br />
              <br />
              <span className="font-bmjua text-brand-main-700">금융 지식을 쌓아보세요</span>
            </h1>
          </div>
        </div>

        <div className={showMainContent ? 'rf-fade-in mt-10' : 'rf-fade-init'}>
          <div className="flex flex-col items-center justify-center gap-12 md:flex-row">
            <img
              src={quizImage1}
              alt="퀴즈 안내 일러스트"
              loading="lazy"
              className="w-56 rounded-xl object-cover shadow-sm md:w-72"
            />
          </div>
        </div>

        <div className="absolute bottom-8 left-1/2 flex -translate-x-1/2 flex-col items-center gap-4">
          <div className={showMainContent ? 'rf-fade-in' : 'rf-fade-init'}>
            <button
              type="button"
              className="cursor-pointer text-center text-xl font-bold text-brand-main-700/70 transition-colors hover:text-brand-main-700"
              onClick={() => scrollToSection(1)}
            >
              우비장의 기능들을 함께 둘러보세요
            </button>
          </div>
          <NextArrow index={0} />
        </div>
      </section>

      {/* Section 2 - 전체 화면 높이 */}
      <section
        ref={section2}
        data-section="1"
        className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-b from-white to-brand-main-400/30 px-6 md:flex-row md:gap-80"
      >
        <div className={sectionAnimations[1] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
          <div className="flex flex-col items-center text-center font-bmjua md:items-start md:text-left">
            <h2 className="mb-6 text-2xl font-normal md:text-4xl">
              상품과 은행을
              <br />
              주변에서 찾아보세요
            </h2>
            <button
              className="cursor-pointer rounded-full bg-brand-main-500 px-6 py-3 text-base font-normal text-white transition duration-200 hover:brightness-95"
              onClick={() => alert('지도 페이지로 이동')}
            >
              지도로 찾기
            </button>
          </div>
        </div>

        <div className={sectionAnimations[1] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
          <div className="w-[260px] rounded-xl bg-white/70 p-6 shadow-lg md:w-[400px]">
            <div className="from-brand-main-200 to-brand-main-300 flex h-48 items-center justify-center rounded-lg bg-gradient-to-br">
              <span className="font-bold text-brand-main-700">지도 이미지</span>
            </div>
          </div>
        </div>

        <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
          <NextArrow index={1} />
        </div>
      </section>

      {/* Section 3 - 전체 화면 높이 */}
      <section
        ref={section3}
        data-section="2"
        className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-b from-white to-brand-main-400/20 px-6 md:flex-row md:gap-80"
      >
        <div className={sectionAnimations[2] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
          <div className="w-[260px] rounded-xl bg-white/70 p-6 shadow-lg md:w-[400px]">
            <div className="from-brand-point-200 to-brand-point-400 flex h-48 items-center justify-center rounded-lg bg-gradient-to-br">
              <span className="font-bold text-brand-main-700">상품 이미지</span>
            </div>
          </div>
        </div>

        <div className={sectionAnimations[2] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
          <div className="flex flex-col items-center text-center md:items-start md:text-left">
            <h2 className="mb-6 text-2xl font-normal md:text-4xl">
              다양한 예적금 상품을
              <br />
              조회해보세요
            </h2>
            <button
              className="cursor-pointer rounded-full bg-brand-main-500 px-6 py-3 text-base font-normal text-white transition duration-200 hover:brightness-95"
              onClick={() => alert('상품 조회 페이지로 이동')}
            >
              금융 상품 조회
            </button>
          </div>
        </div>

        <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
          <NextArrow index={2} />
        </div>
      </section>
    </div>
  );
};

// BrandIntro 컴포넌트
function BrandIntro({ colors }: { colors: string[] }) {
  return (
    <div className="pointer-events-none fixed inset-0 z-[9999] overflow-hidden">
      <div className="absolute inset-0 flex">
        {colors.map((c, i) => (
          <div
            key={i}
            className="intro-stripe"
            style={{
              width: `${100 / colors.length}%`,
              left: `${(100 / colors.length) * i}%`,
              backgroundColor: c,
              animationDelay: `${i * 0.3}s`,
            }}
          />
        ))}
      </div>
    </div>
  );
}

export default HomePage;
