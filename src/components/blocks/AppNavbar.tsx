// src/components/blocks/AppNavbar.tsx
import { NavLink } from 'react-router-dom';
import { useLoginStatusStore } from '../../features/auth/stores/login-status';
import { useLayoutEffect, useRef } from 'react';
import clsx from 'clsx';
import { Button } from '../atoms/Button';

function formatNumber(n: number) {
  return n.toLocaleString('ko-KR');
}

export const AppNavbar: React.FC = () => {
  const { user, logout } = useLoginStatusStore();
  const ref = useRef<HTMLElement>(null);

  const NAV_LINKS = [
    { path: '/quiz', label: '퀴즈' },
    { path: '/products', label: '상품' },
    { path: '/news', label: '뉴스' },
  ];

  useLayoutEffect(() => {
    const update = () => {
      const h = ref.current?.offsetHeight ?? 64;
      document.documentElement.style.setProperty('--navbar-h', `${h}px`);
    };
    update();
    window.addEventListener('resize', update);
    return () => window.removeEventListener('resize', update);
  }, []);
  return (
    <nav
      ref={ref}
      role="navigation"
      aria-label="Global"
      // className="fixed top-0 z-50 w-full bg-brand-point-500 pb-2 pt-4 shadow-[0_2px_10px_rgba(0,0,0,0.12)]"
      className="fixed top-0 z-50 w-full pb-2 pt-4"
      // className="fixed top-5 z-50 mx-auto w-full max-w-6xl rounded-full border border-white/20 bg-brand-point-500 pb-2 pt-4 shadow-[0_4px_20px_rgba(0,0,0,0.15)] backdrop-blur-sm" // 위아래 여백 추가
    >
      {/* 좌 | 중 | 우 */}
      <div className="mx-auto grid max-w-7xl grid-cols-[auto_1fr_auto] items-center gap-2 px-4 py-2 md:gap-3 md:px-6 md:py-3">
        {/* Left: Logo / Brand */}
        <div className="flex justify-start">
          <div className="flex items-center">
            <a
              href="/"
              className="grid h-9 w-9 place-items-center rounded-full bg-brand-main-500 text-base font-bold text-white md:h-10 md:w-10"
            >
              💰
            </a>
            <span className="ml-2 hidden text-lg font-extrabold text-brand-main-500 md:block">
              우비장
            </span>
          </div>
        </div>

        {/* Center: Navigation Links (버튼 높이/폰트 크기 동일) */}
        <div className="flex justify-center">
          <ul className="flex items-center gap-2 md:gap-4">
            {NAV_LINKS.map((link) => (
              <li key={link.path}>
                <NavLink
                  to={link.path}
                  className={({ isActive }) =>
                    clsx(
                      // 높이 및 수직 정렬을 버튼과 동일하게
                      'inline-flex h-9 items-center rounded-full px-3.5 md:h-10 md:px-5',
                      'text-lg font-extrabold transition-all duration-200',
                      'hover:scale-105 active:scale-95',
                      isActive
                        ? 'bg-brand-main-500 text-white shadow-md'
                        : 'text-gray-600 hover:bg-brand-main-500/60 hover:text-white',
                    )
                  }
                >
                  {link.label}
                </NavLink>
              </li>
            ))}
          </ul>
        </div>

        {/* Right: User Profile (Compact) */}
        <div className="flex justify-end">
          <div className="flex h-11 items-center gap-2 whitespace-nowrap rounded-full bg-brand-main-400/40 px-2 shadow-sm md:h-14 md:gap-4 md:px-3">
            {/* (좌) 아바타 + 환영문구(넓은 화면에서만) */}
            <div className="flex h-full items-center gap-2 md:gap-3">
              <div className="grid h-9 w-9 place-items-center overflow-hidden rounded-full bg-white/80 shadow md:h-10 md:w-10">
                {user?.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={`${user.name} 프로필`}
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <span className="text-base md:text-lg">🥚</span>
                )}
              </div>

              {/* 환영문구: lg 이상에서만 표시 */}
              <div className="hidden leading-tight lg:block">
                <p className="text-xs font-extrabold text-brand-main-500 md:text-sm">
                  {user ? `${user.name} 님` : '게스트 님'}
                </p>
                <p className="-mt-0.5 text-[11px] font-extrabold text-brand-main-500/55 md:text-xs">
                  환영합니다
                </p>
              </div>
            </div>

            {/* (중) 잔액 배지: lg 이상에서만 표시 */}
            <div className="hidden h-10 items-center justify-center rounded-full bg-white/90 px-4 shadow-inner lg:inline-flex">
              <span className="text-lg font-extrabold text-brand-main-700 md:text-xl">
                {formatNumber(user?.ssal ?? 0)} <span className="font-bold">쌀</span>
              </span>
            </div>

            {/* (우) 버튼: 높이/글자 크기 기준 */}
            {user ? (
              <Button
                onClick={logout}
                className="h-9 rounded-full bg-brand-main-500 px-4 text-xs font-extrabold text-white shadow-md hover:brightness-95 md:h-10 md:px-5 md:text-sm"
              >
                로그아웃
              </Button>
            ) : (
              <div className="flex items-center gap-2">
                <Button
                  onClick={() => (window.location.href = '/login')}
                  className="h-9 rounded-full bg-brand-main-500 px-4 text-xs font-extrabold text-white shadow-md hover:brightness-95 md:h-10 md:px-5 md:text-sm"
                >
                  로그인
                </Button>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};
