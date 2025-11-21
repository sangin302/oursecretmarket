// src/components/blocks/AppNavbar.tsx
import { NavLink, useLocation, useNavigate } from 'react-router-dom';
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
  const navigate = useNavigate();
  const { userInfo, logout, checkLogin, refreshUserInfo } = useLoginInfoStore();
  const unreadCount = useNotificationStore((state) => state.unreadCount);
  const notifications = useNotificationStore((state) => state.notifications);
  const connectNotifications = useNotificationStore((state) => state.connect);
  const disconnectNotifications = useNotificationStore((state) => state.disconnect);
  const loadInitialNotifications = useNotificationStore((state) => state.loadInitial);
  const resetNotifications = useNotificationStore((state) => state.reset);
  const ref = useRef<HTMLElement>(null);
  const location = useLocation();
  const [isScrolled, setIsScrolled] = useState(false);
  const userId = userInfo?.userId;
  const tradeBadgeText = unreadCount > 99 ? '99+' : String(unreadCount);
  const markAsRead = useNotificationStore((state) => state.markAsRead);
  const [showNotifications, setShowNotifications] = useState(false);
  const [hoverTimeout, setHoverTimeout] = useState<NodeJS.Timeout | null>(null);
  const [showNavbarWithDelay, setShowNavbarWithDelay] = useState(true);

  // HomePage인지 확인
  const isHomePage = location.pathname === '/';

  useEffect(() => {
    checkLogin();
  }, []);

  // HomePage 접근 시 navbar 딜레이 처리
  useEffect(() => {
    if (isHomePage) {
      setShowNavbarWithDelay(false);
      const timer = setTimeout(() => {
        setShowNavbarWithDelay(true);
      }, 2500); // 2.5초 딜레이

      return () => clearTimeout(timer);
    } else {
      setShowNavbarWithDelay(true);
    }
  }, [isHomePage]);

  // 스크롤 이벤트 리스너
  useEffect(() => {
    const handleScroll = () => {
      const scrollTop = window.scrollY;
      // HomePage에서는 항상 투명하게 유지, 다른 페이지에서는 스크롤 시 배경 표시
      setIsScrolled(!isHomePage && scrollTop > 20);
    };

    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, [isHomePage]);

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

  // Cleanup timeout on unmount
  useEffect(() => {
    return () => {
      if (hoverTimeout) {
        clearTimeout(hoverTimeout);
      }
    };
  }, [hoverTimeout]);

  const isProductsRoute = location.pathname.startsWith('/products');

  const handleAvatarClick = () => {
    navigate('/mypage');
  };

  const handleNotificationHover = (show: boolean) => {
    if (hoverTimeout) {
      clearTimeout(hoverTimeout);
      setHoverTimeout(null);
    }

    if (show) {
      setShowNotifications(true);
    } else {
      // 마우스가 벗어날 때 약간의 지연시간을 둠
      const timeout = setTimeout(() => {
        setShowNotifications(false);
      }, 100);
      setHoverTimeout(timeout);
    }
  };

  const handleNotificationClick = (notification: any) => {
    const notificationId = notification.id || notification.notificationId;

    if (!notificationId) {
      console.error('알림 ID가 없습니다:', notification);
      return;
    }

    markAsRead(notificationId);

    // 댓글 알림 처리 - QnA 탭으로 이동
    if (notification.title?.includes('댓글을 남겼습니다')) {
      const productId = notification.productId || notification.product?.productId;
      if (productId) {
        setShowNotifications(false);
        // 상품 타입에 따라 적절한 URL 생성
        const productType = notification.product?.type || 'ITEM';
        const basePath = productType === 'MANITO' ? '/products/manito' : '/products/item';
        window.location.href = `${basePath}/${productId}?tab=qna`;
        return;
      }
    }

    // TRADE 타입 알림 처리
    if (notification.type === 'TRADE') {
      // 거래 체결 알림인 경우 사용자 정보 갱신
      if (
        notification.title?.includes('거래가 체결') ||
        notification.title?.includes('교류가 체결') ||
        notification.title?.includes('체결') ||
        notification.title?.includes('성사') ||
        notification.title?.includes('완료')
      ) {
        console.log('거래 체결 알림 감지, 사용자 정보 갱신:', notification.title);
        refreshUserInfo(); // 사용자 정보 갱신 (쌀 잔액 등)
      }

      // 예치금 관련 알림인 경우 상품 디테일 페이지로 이동
      if (notification.title?.includes('예치금')) {
        const productId = notification.productId || notification.product?.productId;
        if (productId) {
          setShowNotifications(false);
          window.location.href = `/products/item/${productId}`;
          return;
        } else if (notification.url) {
          // productId가 없으면 URL 사용
          setShowNotifications(false);
          window.location.href = notification.url;
          return;
        }
      }

      // 기타 TRADE 타입 알림은 읽음 처리만
      setShowNotifications(false);
      return;
    }

    if (notification.url) {
      window.location.href = notification.url;
    } else if (notification.productId || notification.product?.productId) {
      const productId = notification.productId || notification.product?.productId;
      window.location.href = `/products/item/${productId}`;
    }
    setShowNotifications(false);
  };

  // Handle notification dropdown scroll events
  const handleDropdownScroll = (e: React.WheelEvent) => {
    e.stopPropagation();
  };

  // HomePage에서 splash screen 상태 확인
  const shouldHideNavbar =
    isHomePage && (sessionStorage.getItem('showingSplash') === 'true' || !showNavbarWithDelay);

  return (
    <nav
      ref={ref}
      role="navigation"
      aria-label="Global"
      className={clsx(
        'fixed top-0 z-[1000] w-full pb-2 pt-4 transition-all duration-300',
        isScrolled ? 'bg-white/95 shadow-lg backdrop-blur-md' : 'bg-transparent',
        shouldHideNavbar && 'pointer-events-none opacity-0',
      )}
    >
      {/* 좌 | 중 | 우 */}
      <div className="mx-auto grid max-w-7xl grid-cols-[auto_1fr_auto] items-center gap-2 px-4 py-2 md:gap-3 md:px-6 md:py-3">
        {/* Left: Logo */}
        <div className="flex items-center">
          <NavLink to="/mypage" aria-label="마이페이지">
            <img src={logoImage} alt="logo" className="h-24 w-auto cursor-pointer" />
          </NavLink>
        </div>

        {/* Center: 네비게이션 (퀴즈 · 장터/마니또 · 경제 뉴스) - 로그인한 사용자만 표시 */}
        {userInfo && (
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
                        : isHomePage
                          ? 'text-gray-800 hover:bg-brand-main-500/60 hover:text-white'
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
                      : isHomePage
                        ? 'text-gray-800 hover:bg-brand-main-500/10'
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
        )}

        {/* Right: User Profile */}
        <div className="flex justify-end">
          {userInfo ? (
            <div className="flex h-11 items-center gap-2 whitespace-nowrap rounded-full bg-brand-main-400/40 px-2 shadow-sm md:h-14 md:gap-4 md:px-3">
              {/* 아바타 + 환영 */}
              <div className="flex h-full items-center gap-2 md:gap-3">
                <div
                  className="notification-dropdown relative"
                  onMouseEnter={() => handleNotificationHover(true)}
                  onMouseLeave={() => handleNotificationHover(false)}
                >
                  <button
                    onClick={handleAvatarClick}
                    className="grid h-9 w-9 place-items-center overflow-hidden rounded-full bg-white/80 shadow transition-transform hover:scale-105 md:h-10 md:w-10"
                  >
                    <img
                      className="h-full w-full object-cover"
                      src={userInfo?.imageUrl ?? mascotImage}
                    />
                  </button>
                  {unreadCount > 0 && (
                    <div className="absolute -right-1 -top-1 z-10 min-h-[18px] min-w-[18px] rounded-full bg-red-500 px-1 text-center text-[11px] font-bold leading-[18px] text-white shadow-md">
                      {tradeBadgeText}
                    </div>
                  )}

                  {/* Notification Dropdown */}
                  {showNotifications && (
                    <div
                      className="absolute right-0 top-full z-50 mt-2 w-80 rounded-lg border bg-white shadow-xl"
                      onWheel={handleDropdownScroll}
                      onMouseEnter={() => handleNotificationHover(true)}
                      onMouseLeave={() => handleNotificationHover(false)}
                    >
                      <div className="border-b p-3">
                        <h3 className="font-bold text-gray-800">알림</h3>
                      </div>
                      <div
                        className="max-h-96 overflow-y-auto overscroll-contain"
                        onWheel={handleDropdownScroll}
                      >
                        {notifications.length === 0 ? (
                          <div className="p-4 text-center text-gray-500">알림이 없습니다</div>
                        ) : (
                          notifications.slice(0, 10).map((notification) => (
                            <div
                              key={notification.id}
                              onClick={() => handleNotificationClick(notification)}
                              className={clsx(
                                'cursor-pointer border-b p-3 transition-colors last:border-b-0 hover:bg-gray-50',
                                !notification.boolRead && 'bg-blue-50',
                              )}
                            >
                              <div className="flex items-start gap-3">
                                <div className="flex-1">
                                  <p className="text-sm font-medium text-gray-800">
                                    {notification.title}
                                  </p>
                                  <p className="mt-1 text-xs text-gray-500">
                                    {notification.publisher.nickname}
                                  </p>
                                  <p className="mt-1 text-xs text-gray-400">
                                    {new Date(notification.createdAt).toLocaleDateString('ko-KR', {
                                      month: 'short',
                                      day: 'numeric',
                                      hour: '2-digit',
                                      minute: '2-digit',
                                    })}
                                  </p>
                                </div>
                                {!notification.boolRead && (
                                  <div className="mt-1 h-2 w-2 rounded-full bg-blue-500"></div>
                                )}
                              </div>
                            </div>
                          ))
                        )}
                      </div>
                    </div>
                  )}
                </div>
                <div className="hidden leading-tight lg:block">
                  <p className="text-xs font-extrabold text-brand-main-500 md:text-sm">
                    {userInfo.nickname} 님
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

              {/* 로그아웃 버튼 */}
              <Button
                onClick={logout}
                className="h-9 rounded-full bg-brand-main-500 px-4 text-xs font-extrabold text-white shadow-md hover:brightness-95 md:h-10 md:px-5 md:text-sm"
              >
                로그아웃
              </Button>
            </div>
          ) : (
            /* 게스트 상태 - 로그인 페이지가 아닐 때만 로그인 버튼 표시 */
            location.pathname !== '/login' && (
              <div className="flex items-center">
                <Button
                  onClick={() => (window.location.href = '/login')}
                  className="h-9 rounded-full bg-brand-main-500 px-4 text-xs font-extrabold text-white shadow-md hover:brightness-95 md:h-10 md:px-5 md:text-sm"
                >
                  로그인
                </Button>
              </div>
            )
          )}
        </div>
      </div>
    </nav>
  );
};
