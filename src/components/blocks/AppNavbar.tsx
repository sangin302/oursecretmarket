// src/components/blocks/AppNavbar.tsx
import { NavLink, useLocation } from 'react-router-dom';
import { useLoginInfoStore } from '../../features/auth/stores/useLoginInfoStore';
import { useLayoutEffect, useRef, useEffect, useState } from 'react';
import { useNotificationStore } from '../../features/notifications/stores/useNotificationStore';
import clsx from 'clsx';
import { Button } from '../atoms/Button';
import logoImage from '../../assets/logo.png';
import mascotImage from '../../assets/mascot.png';

function formatNumber(n: number) {
  return n.toLocaleString('ko-KR');
}

export const AppNavbar: React.FC = () => {
  const { userInfo, logout, checkLogin } = useLoginInfoStore();
  const unreadTradeCount = useNotificationStore((state) => state.unreadTradeCount);
  const connectNotifications = useNotificationStore((state) => state.connect);
  const disconnectNotifications = useNotificationStore((state) => state.disconnect);
  const loadInitialNotifications = useNotificationStore((state) => state.loadInitial);
  const resetNotifications = useNotificationStore((state) => state.reset);
  const ref = useRef<HTMLElement>(null);
  const location = useLocation();
  const [isScrolled, setIsScrolled] = useState(false);
  const userId = userInfo?.userId;
  const tradeBadgeText = unreadTradeCount > 99 ? '99+' : String(unreadTradeCount);

  useEffect(() => {
    checkLogin();
  }, []);

  // 스크롤 이벤트 리스너
  useEffect(() => {
    const handleScroll = () => {
      const scrollTop = window.scrollY;
      setIsScrolled(scrollTop > 20); // 20px 이상 스크롤하면 배경 표시
    };

    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  useLayoutEffect(() => {
    const update = () => {
      const h = ref.current?.offsetHeight ?? 64;
      document.documentElement.style.setProperty('--navbar-h', `${h}px`);
    };
    update();
    window.addEventListener('resize', update);
    return () => window.removeEventListener('resize', update);
  }, []);

  useEffect(() => {
    if (!userId) {
      resetNotifications();
      return;
    }

    void loadInitialNotifications();
    connectNotifications();

    return () => {
      disconnectNotifications();
    };
  }, [
    userId,
    loadInitialNotifications,
    connectNotifications,
    disconnectNotifications,
    resetNotifications,
  ]);

  const isProductsRoute = location.pathname.startsWith('/products');

  return (
    <nav
      ref={ref}
      role="navigation"
      aria-label="Global"
      className={clsx(
        'fixed top-0 z-50 w-full pb-2 pt-4 transition-all duration-300',
        isScrolled ? 'bg-white/95 shadow-lg backdrop-blur-md' : 'bg-transparent',
      )}
    >
      {/* 좌 | 중 | 우 */}
      <div className="mx-auto grid max-w-7xl grid-cols-[auto_1fr_auto] items-center gap-2 px-4 py-2 md:gap-3 md:px-6 md:py-3">
        {/* Left: Logo */}
        <div className="flex items-center">
          <a href="/" aria-label="홈">
            <img src={logoImage} alt="logo" className="h-24 w-auto" />
          </a>
        </div>

        {/* Center: 네비게이션 (퀴즈 · 장터/마니또 · 경제 뉴스) */}
        <div className="flex justify-center">
          <ul className="flex items-center gap-2 md:gap-4">
            {/* 퀴즈 */}
            <li>
              <NavLink
                to="/quiz"
                className={({ isActive }) =>
                  clsx(
                    'inline-flex h-9 items-center rounded-full px-3.5 text-sm md:h-10 md:px-4 md:text-base',
                    'font-extrabold transition-all duration-200 hover:scale-105 active:scale-95',
                    isActive
                      ? 'bg-brand-main-500 text-white shadow-md'
                      : 'text-gray-600 hover:bg-brand-main-500/60 hover:text-white',
                  )
                }
              >
                퀴즈
              </NavLink>
            </li>

            {/* 장터 / 마니또 */}
            <li aria-label="장터 및 마니또">
              <div
                className={clsx(
                  'inline-flex h-9 items-center rounded-full md:h-10',
                  'text-base font-extrabold transition-all duration-200 md:text-lg',
                  'hover:scale-105 active:scale-95',
                  isProductsRoute
                    ? 'bg-brand-main-500/15 text-brand-main-700 shadow-sm'
                    : 'text-gray-600 hover:bg-brand-main-500/10',
                )}
              >
                <NavLink
                  to="/products/item"
                  end={false}
                  className={({ isActive }) =>
                    clsx(
                      'rounded-full px-3.5 py-1.5 md:px-5',
                      isActive
                        ? 'bg-brand-main-500 text-white shadow-md'
                        : 'hover:bg-brand-main-500/60 hover:text-white',
                    )
                  }
                >
                  장터
                </NavLink>
                <span className="px-1.5 text-gray-400">/</span>
                <NavLink
                  to="/products/manito"
                  end={false}
                  className={({ isActive }) =>
                    clsx(
                      'rounded-full px-3.5 py-1.5 md:px-5',
                      isActive
                        ? 'bg-brand-main-500 text-white shadow-md'
                        : 'hover:bg-brand-main-500/60 hover:text-white',
                    )
                  }
                >
                  마니또
                </NavLink>
              </div>
            </li>

            {/* 경제 뉴스 */}
            <li>
              <NavLink
                to="/news"
                className={({ isActive }) =>
                  clsx(
                    'inline-flex h-9 items-center rounded-full px-3.5 text-sm md:h-10 md:px-4 md:text-base',
                    'font-extrabold transition-all duration-200 hover:scale-105 active:scale-95',
                    isActive
                      ? 'bg-brand-main-500 text-white shadow-md'
                      : 'text-gray-600 hover:bg-brand-main-500/60 hover:text-white',
                  )
                }
              >
                경제 뉴스
              </NavLink>
            </li>
          </ul>
        </div>

        {/* Right: User Profile */}
        <div className="flex justify-end">
          <div className="flex h-11 items-center gap-2 whitespace-nowrap rounded-full bg-brand-main-400/40 px-2 shadow-sm md:h-14 md:gap-4 md:px-3">
            {/* 아바타 + 환영 */}
            <div className="flex h-full items-center gap-2 md:gap-3">
              <div className="relative grid h-9 w-9 place-items-center overflow-hidden rounded-full bg-white/80 shadow md:h-10 md:w-10">
                <img className="h-8 w-auto" src={userInfo?.imageUrl ?? mascotImage} />
                {unreadTradeCount > 0 && (
                  <span className="absolute -right-1.5 -top-1.5 min-h-[18px] min-w-[18px] rounded-full bg-red-500 px-1 text-center text-[11px] font-bold leading-[18px] text-white shadow-md">
                    {tradeBadgeText}
                  </span>
                )}
              </div>
              <div className="hidden leading-tight lg:block">
                <p className="text-xs font-extrabold text-brand-main-500 md:text-sm">
                  {userInfo ? `${userInfo.nickname} 님` : '게스트 님'}
                </p>
                <p className="-mt-0.5 text-[11px] font-extrabold text-brand-main-500/55 md:text-xs">
                  환영합니다
                </p>
              </div>
            </div>

            {/* 잔액 */}
            <div className="hidden h-10 items-center justify-center rounded-full bg-white/90 px-4 shadow-inner lg:inline-flex">
              <span className="text-lg font-extrabold text-brand-main-700 md:text-xl">
                {formatNumber(userInfo?.ssal ?? 0)} <span className="font-bold">쌀</span>
              </span>
            </div>

            {/* 인증 버튼 */}
            {userInfo ? (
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
