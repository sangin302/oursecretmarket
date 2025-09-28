// src/pages/HomePage.tsx
import { useEffect, useMemo, useRef, useState } from 'react';
import quizImage1 from '../../assets/images/home/quiz_image1.png';
import './homepage.css';

const BRAND_INTRO_COLORS = ['#C7E8D0', '#92D4A4', '#4CAC67', '#2E673E'];

export const HomePage: React.FC = () => {
  const section1 = useRef<HTMLDivElement | null>(null);
  const section2 = useRef<HTMLDivElement | null>(null);
  const section3 = useRef<HTMLDivElement | null>(null);
  const section4 = useRef<HTMLDivElement | null>(null);
  const section5 = useRef<HTMLDivElement | null>(null);

  const sectionRefs = useMemo(() => [section1, section2, section3, section4, section5], []);

  const [currentSection, setCurrentSection] = useState(0);
  const [sectionAnimations, setSectionAnimations] = useState<boolean[]>([
    false,
    false,
    false,
    false,
    false,
  ]);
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
    // 초기에 splash 상태 설정
    sessionStorage.setItem('showingSplash', 'true');

    const t1 = setTimeout(
      () => {
        setShowIntro(false);
        sessionStorage.setItem('showingSplash', 'false');
        const t2 = setTimeout(() => setShowMainContent(true), 400);
        return () => clearTimeout(t2);
      },
      BRAND_INTRO_COLORS.length * 300 + 700,
    );
    return () => {
      clearTimeout(t1);
      sessionStorage.removeItem('showingSplash');
    };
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

      {/* 메인 콘텐츠 - splash screen이 보일 때는 숨김 */}
      <div
        className={showIntro ? 'pointer-events-none opacity-0' : 'opacity-100'}
        style={{
          transition: 'opacity 0.5s ease',
          visibility: showIntro ? 'hidden' : 'visible',
        }}
      >
        {/* Section 1 - navbar 높이 고려한 컨테이너 */}
        <section
          ref={section1}
          data-section="0"
          className="relative flex min-h-[calc(100svh-var(--navbar-h,64px))] scroll-mt-[var(--navbar-h,64px)] flex-col items-center justify-between bg-gradient-to-b from-white to-brand-point-500 px-6 py-8 text-center"
        >
          <div className={showMainContent ? 'rf-slide-fade-down-in' : 'rf-slide-fade-down-init'}>
            <div className="mb-8 mt-4 sm:mb-12 md:mb-16">
              <h1 className="text-3xl font-bold leading-snug sm:text-4xl md:text-5xl">
                <span className="font-bmjua text-brand-main-500">우리 학교</span>에서만 쓰는
                <br />
                <span className="font-bmjua text-brand-main-400">쉿! </span>
                <span className="font-bmjua text-brand-main-700">비밀 장터야!</span>
                <br />
              </h1>
              <p className="mx-auto mt-4 max-w-2xl text-sm text-gray-700 sm:mt-6 sm:text-base md:text-lg">
                <strong className="text-brand-main-600">우비장(우리들의 비밀장터)</strong>에서{' '}
                <span className="font-medium">AI가 만든 경제 퀴즈</span>를 풀고 쌀을 모아보세요.{' '}
                <br />
                모은 쌀로 <span className="font-medium text-blue-600">교내 장터</span>에서
                거래하거나 <span className="font-medium text-purple-600">마니또 미션</span>에 참여할
                수 있어요!
              </p>
            </div>
          </div>

          <div className={showMainContent ? 'rf-fade-in mb-8 mt-8' : 'rf-fade-init'}>
            <div className="flex flex-col items-center justify-center">
              <img
                src={quizImage1}
                alt="퀴즈 3D 일러스트"
                loading="lazy"
                className="w-64 object-cover sm:w-72 md:w-80 lg:w-96"
              />
            </div>
          </div>

          <div className="mb-8 mt-auto flex flex-col items-center gap-4">
            <div className={showMainContent ? 'rf-fade-in' : 'rf-fade-init'}>
              <button
                type="button"
                className="inline-flex cursor-pointer items-center justify-center px-4 text-center text-base font-bold leading-tight text-brand-main-700/70 transition-colors hover:text-brand-main-700 sm:text-lg md:px-6 md:text-xl"
                onClick={() => scrollToSection(1)}
              >
                우비장의 모든 기능을 알아볼까요?
              </button>
            </div>
            <NextArrow index={0} />
          </div>
        </section>

        {/* Section 2 - 퀴즈 소개 */}
        <section
          ref={section2}
          data-section="1"
          className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-br from-emerald-50 to-green-100 px-6 md:flex-row md:gap-16"
        >
          <div className={sectionAnimations[1] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="flex flex-col items-center text-center md:items-start md:text-left">
              <div className="mb-4 flex items-center gap-3">
                <div className="flex h-12 w-12 items-center justify-center rounded-full bg-emerald-500 text-2xl">
                  🧠
                </div>
                <h2 className="text-3xl font-bold text-emerald-800 md:text-4xl">오늘의 퀴즈</h2>
              </div>
              <p className="mb-6 text-lg text-emerald-700 md:text-xl">
                <span className="font-semibold">AI가 뉴스에서 핵심을 추출</span>해{' '}
                <span className="font-semibold">매일 10문항</span>을 자동 출제합니다. <br />
                풀이하면 <span className="font-semibold">최대 80,000쌀</span> 보상!
              </p>
              <button
                className="inline-flex cursor-pointer items-center justify-center rounded-full bg-emerald-500 px-8 py-3 text-center text-lg font-medium leading-none text-white transition-all duration-200 hover:scale-105 hover:bg-emerald-600"
                onClick={() => (window.location.href = '/quiz')}
              >
                퀴즈 시작하기
              </button>
            </div>
          </div>

          <div className={sectionAnimations[1] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="relative">
              <div className="h-80 w-80 rotate-3 transform rounded-3xl bg-gradient-to-br from-emerald-200 to-emerald-400 p-8 shadow-2xl">
                <div className="relative flex h-full w-full flex-col items-center justify-center rounded-2xl bg-white/90">
                  {/* AI 배지 */}
                  <span className="absolute right-3 top-3 rounded-full border border-emerald-300 bg-emerald-50 px-3 py-1 text-xs font-semibold text-emerald-700">
                    AI 출제
                  </span>
                  <div className="mb-4 text-6xl">🎯</div>
                  <div className="text-center">
                    <div className="mb-2 text-2xl font-bold text-emerald-800">오늘의 퀴즈</div>
                    <div className="text-emerald-600">매일 10문항</div>
                    <div className="text-emerald-600">최대 80,000쌀 획득</div>
                  </div>
                </div>
              </div>
              <div className="absolute -right-4 -top-4 flex h-16 w-16 animate-bounce items-center justify-center rounded-full bg-yellow-400 text-2xl">
                💡
              </div>
            </div>
          </div>

          <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
            <NextArrow index={1} />
          </div>
        </section>

        {/* Section 3 - 장터 소개 */}
        <section
          ref={section3}
          data-section="2"
          className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-br from-blue-50 to-indigo-100 px-6 md:flex-row md:gap-16"
        >
          <div className={sectionAnimations[2] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="relative">
              <div className="h-80 w-80 -rotate-3 transform rounded-3xl bg-gradient-to-br from-blue-200 to-indigo-400 p-8 shadow-2xl">
                <div className="flex h-full w-full flex-col items-center justify-center rounded-2xl bg-white/90">
                  <div className="mb-4 text-6xl">🛍️</div>
                  <div className="text-center">
                    <div className="mb-2 text-2xl font-bold text-blue-800">장터</div>
                    <div className="text-blue-600">안전한 거래 보장</div>
                  </div>
                </div>
              </div>
              <div className="absolute -left-4 -top-4 flex h-16 w-16 animate-pulse items-center justify-center rounded-full bg-orange-400 text-2xl">
                💰
              </div>
            </div>
          </div>

          <div className={sectionAnimations[2] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="flex flex-col items-center text-center md:items-start md:text-left">
              <div className="mb-4 flex items-center gap-3">
                <div className="flex h-12 w-12 items-center justify-center rounded-full bg-blue-500 text-2xl">
                  🏪
                </div>
                <h2 className="text-3xl font-bold text-blue-800 md:text-4xl">
                  쌀로 주고받는 교내 장터
                </h2>
              </div>
              <p className="mb-6 text-lg text-blue-700 md:text-xl">
                퀴즈를 통해 얻은 쌀로, 교내에서 친구들끼리 안전하게 거래해요!
              </p>
              <button
                className="inline-flex cursor-pointer items-center justify-center rounded-full bg-blue-500 px-8 py-3 text-center text-lg font-medium leading-none text-white transition-all duration-200 hover:scale-105 hover:bg-blue-600"
                onClick={() => (window.location.href = '/products')}
              >
                장터 둘러보기
              </button>
            </div>
          </div>

          <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
            <NextArrow index={2} />
          </div>
        </section>

        {/* Section 4 - 마니또 소개 */}
        <section
          ref={section4}
          data-section="3"
          className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-br from-purple-50 to-pink-100 px-6 md:flex-row md:gap-16"
        >
          <div className={sectionAnimations[3] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="flex flex-col items-center text-center md:items-start md:text-left">
              <div className="mb-4 flex items-center gap-3">
                <div className="flex h-12 w-12 items-center justify-center rounded-full bg-purple-500 text-2xl">
                  🎭
                </div>
                <h2 className="text-3xl font-bold text-purple-800 md:text-4xl">마니또 미션</h2>
              </div>
              <p className="mb-6 text-lg text-purple-700 md:text-xl">
                어려운 일은 마니또와 함께하고, 나의 재능도 나누어 보세요!
                {/* <span className="font-semibold">한 번의 일</span>을 올리면, 익명의 ‘마니또’가 도와주고
              보상은 <span className="font-semibold">쌀(SSAL)</span>로 주고받아요. 교내 커뮤니티
              안에서 안전하게 연결됩니다. */}
              </p>
              <p className="mb-6 text-sm text-purple-600/80">
                ✨마니또는 본래 숨은 도우미라는 뜻에서 착안해,
                <br /> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;우리 서비스에서는 익명으로 작은 도움을
                주고받는 파트너를 의미해요.
              </p>

              <button
                className="inline-flex cursor-pointer items-center justify-center rounded-full bg-purple-500 px-8 py-3 text-center text-lg font-medium leading-none text-white transition-all duration-200 hover:scale-105 hover:bg-purple-600"
                onClick={() => (window.location.href = '/products/manito')}
              >
                마니또 참여하기
              </button>
            </div>
          </div>

          <div className={sectionAnimations[3] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="relative">
              <div className="h-80 w-80 rotate-2 transform rounded-3xl bg-gradient-to-br from-purple-200 to-pink-400 p-8 shadow-2xl">
                <div className="flex h-full w-full flex-col items-center justify-center rounded-2xl bg-white/90">
                  <div className="mb-4 text-6xl">🎁</div>
                  <div className="text-center">
                    <div className="mb-2 text-2xl font-bold text-purple-800">마니또</div>
                    <div className="text-purple-600">익명 도움 매칭</div>
                    <div className="text-purple-600">보상은 쌀(SSAL)</div>
                  </div>
                </div>
              </div>
              <div
                className="absolute -bottom-4 -right-4 flex h-16 w-16 animate-spin items-center justify-center rounded-full bg-pink-400 text-2xl"
                style={{ animationDuration: '3s' }}
              >
                ✨
              </div>
            </div>
          </div>

          <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
            <NextArrow index={3} />
          </div>
        </section>

        {/* Section 5 - 경제 뉴스 소개 */}
        <section
          ref={section5}
          data-section="4"
          className="relative flex h-screen flex-col items-center justify-center gap-10 bg-gradient-to-br from-amber-50 to-orange-100 px-6 md:flex-row md:gap-16"
        >
          <div className={sectionAnimations[4] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="relative">
              <div className="h-80 w-80 -rotate-1 transform rounded-3xl bg-gradient-to-br from-amber-200 to-orange-400 p-8 shadow-2xl">
                <div className="relative flex h-full w-full flex-col items-center justify-center rounded-2xl bg-white/90">
                  {/* AI 배지 */}
                  <span className="absolute right-3 top-3 rounded-full border border-amber-300 bg-amber-50 px-3 py-1 text-xs font-semibold text-amber-800">
                    AI 요약
                  </span>
                  <div className="mb-4 text-6xl">📰</div>
                  <div className="text-center">
                    <div className="mb-2 text-2xl font-bold text-orange-800">AI 요약 뉴스</div>
                    <div className="text-orange-600">핵심만 담긴 카드 뉴스</div>
                    <div className="text-orange-600">빠르게 트렌드 파악</div>
                  </div>
                </div>
              </div>
              <div
                className="absolute -left-4 -top-4 flex h-16 w-16 animate-bounce items-center justify-center rounded-full bg-red-400 text-2xl"
                style={{ animationDelay: '0.5s' }}
              >
                📈
              </div>
            </div>
          </div>

          <div className={sectionAnimations[4] ? 'rf-fade-slide-in' : 'rf-fade-slide-init'}>
            <div className="flex flex-col items-center text-center md:items-start md:text-left">
              <div className="mb-4 flex items-center gap-3">
                <div className="flex h-12 w-12 items-center justify-center rounded-full bg-orange-500 text-2xl">
                  📊
                </div>
                <h2 className="text-3xl font-bold text-orange-800 md:text-4xl">AI 요약 뉴스</h2>
              </div>
              <p className="mb-6 text-lg text-orange-700 md:text-xl">
                <span className="font-semibold">AI가 수많은 경제 기사를 요약</span>해 핵심만
                카드뉴스로 보여줍니다.
                <br />
                빠르게 읽고, 바로 퀴즈로 복습하세요.
              </p>
              <button
                className="inline-flex cursor-pointer items-center justify-center rounded-full bg-orange-500 px-8 py-3 text-center text-lg font-medium leading-none text-white transition-all duration-200 hover:scale-105 hover:bg-orange-600"
                onClick={() => (window.location.href = '/news')}
              >
                경제 뉴스 보러가기
              </button>
            </div>
          </div>

          <div className="absolute bottom-8 left-1/2 -translate-x-1/2">
            <NextArrow index={4} />
          </div>
        </section>
      </div>
    </div>
  );
};

// BrandIntro 컴포넌트
function BrandIntro({ colors }: { colors: string[] }) {
  return (
    <div className="pointer-events-none fixed inset-0 z-[9999] overflow-hidden">
      {/* 강제로 전체 화면을 덮는 하얀색 배경 */}
      <div
        className="intro-white-bg absolute inset-0 bg-white"
        style={{
          width: '100vw',
          height: '100vh',
          position: 'fixed',
          top: 0,
          left: 0,
          zIndex: 9999,
        }}
      />

      {/* 색상 스트라이프들 */}
      <div
        className="intro-full-screen flex flex-col"
        style={{
          width: '100vw',
          height: '100vh',
          position: 'fixed',
          top: 0,
          left: 0,
          zIndex: 10000,
        }}
      >
        {colors.map((c, i) => (
          <div
            key={i}
            style={{
              height: `${100 / colors.length}%`,
              backgroundColor: c,
            }}
          />
        ))}
      </div>
    </div>
  );
}

export default HomePage;
