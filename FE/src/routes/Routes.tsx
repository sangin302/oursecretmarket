// src/routes/Routes.tsx - Navbar 링크와 정확히 일치
import { lazy, Suspense, type JSX } from 'react';
import { Navigate, useRoutes, useLocation } from 'react-router-dom';
import ProductsLayout from '../pages/products/ProductsLayout';
import ItemListPage from '../pages/products/ItemListPage';
import ManitoListPage from '../pages/products/ManitoListPage';
import ItemDetailPage from '../pages/products/ItemDetailPage';
import ManitoDetailPage from '../pages/products/ManitoDetailPage';
import { useLoginInfoStore } from '../features/auth/stores/useLoginInfoStore';
import ItemCreatePage from '../pages/products/ItemCreatePage';
import ManitoCreatePage from '../pages/products/ManitoCreatePage';
import { OAuthCallbackPage } from '../pages/auth/OAuthCallbackPage';
import DynamicBackgroundLayout from '../components/layout/DynamicBackgroundLayout';
import FaqMount from '../features/faq/components/FaqMount';

const HomePage = lazy(() => import('../pages/home/HomePage'));
const QuizMainPage = lazy(() => import('../../src/pages/quizpage/QuizMainPage'));
const QuizSolvePage = lazy(() => import('../../src/pages/quizpage/QuizSolvePage'));
const LoginPage = lazy(() => import('../pages/auth/LoginPage'));
const SignupPage = lazy(() => import('../pages/auth/SignupPage'));
const ItemEditPage = lazy(() => import('../pages/products/ItemEditPage'));
const ManitoEditPage = lazy(() => import('../pages/products/ManitoEditPage'));
const NewsPage = lazy(() => import('../pages/news/NewsPage'));
const MyPage = lazy(() => import('../pages/MyPage'));
const NotFoundPage = lazy(() => import('../pages/NotFoundPage'));

// ── Route Guards
function Protected({ children }: { children: JSX.Element }) {
  const isLoggedIn = useLoginInfoStore((s) => s.isLoggedIn);
  const hasToken = !!localStorage.getItem('accessToken');
  const location = useLocation();

  if (!isLoggedIn && !hasToken) {
    return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
  }
  return children;
}

function GuestOnly({ children }: { children: JSX.Element }) {
  const isLoggedIn = useLoginInfoStore((s) => s.isLoggedIn);
  const hasToken = !!localStorage.getItem('accessToken');
  if (isLoggedIn || hasToken) {
    return <Navigate to="/" replace />;
  }
  return children;
}

export function AppRoutes() {
  const element = useRoutes([
    // Auth routes (no background layout)
    { path: '/login', element: <LoginPage /> },
    { path: '/signup', element: <SignupPage /> },
    { path: '/oauth/redirect', element: <OAuthCallbackPage /> },

    // All other routes with DynamicBackgroundLayout
    {
      path: '/',
      children: [
        // 홈 (Navbar "홈" 버튼 - 현재 제거됨)
        { index: true, element: <HomePage /> },

        // 퀴즈 (Navbar "퀴즈" 버튼)
        {
          path: 'quiz',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <QuizMainPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'quiz/solve',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <QuizSolvePage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },

        // 상품 (Navbar "상품" 버튼)
        {
          path: 'products',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ProductsLayout />
              </DynamicBackgroundLayout>
            </Protected>
          ), // 검색창과 탭이 있는 레이아웃
          children: [
            { index: true, element: <Navigate to="item" replace /> }, // /products -> /products/item 리다이렉트
            { path: 'item', element: <ItemListPage /> },
            { path: 'manito', element: <ManitoListPage /> },
          ],
        },
        {
          path: 'products/item/:productId',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ItemDetailPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'products/manito/:productId',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ManitoDetailPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'products/item/create',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ItemCreatePage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'products/manito/create',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ManitoCreatePage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'products/item/edit/:productId',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ItemEditPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },
        {
          path: 'products/manito/edit/:productId',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <ManitoEditPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },

        {
          path: 'mypage',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <MyPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },

        // 뉴스 (Navbar "뉴스" 버튼)
        {
          path: 'news',
          element: (
            <Protected>
              <DynamicBackgroundLayout>
                <NewsPage />
              </DynamicBackgroundLayout>
            </Protected>
          ),
        },

        // 로그인 (Navbar "로그인" 버튼)
        {
          path: 'login',
          element: (
            <GuestOnly>
              <DynamicBackgroundLayout>
                <LoginPage />
              </DynamicBackgroundLayout>
            </GuestOnly>
          ),
        },

        // 404
        { path: '*', element: <NotFoundPage /> },
      ],
    },
  ]);

  return (
    <Suspense
      fallback={
        <div className="min-h-screen-minus-navbar flex items-center justify-center">
          <div className="text-brand-main-500">로딩 중...</div>
        </div>
      }
    >
      {element}
      <FaqMount />
    </Suspense>
  );
}
