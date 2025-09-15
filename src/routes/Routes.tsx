// src/routes/Routes.tsx - Navbar 링크와 정확히 일치
import { lazy, Suspense } from 'react';
import { useRoutes } from 'react-router-dom';

const HomePage = lazy(() => import('../pages/home/HomePage'));
const QuizMainPage = lazy(() => import('../../src/pages/quizpage/QuizMainPage'));
const QuizSolvePage = lazy(() => import('../../src/pages/quizpage/QuizSolvePage'));
const ProductsPage = lazy(() => import('../pages/products/ProductListPage'));
const LoginPage = lazy(() => import('../pages/auth/LoginPage'));
const SignupPage = lazy(() => import('../pages/auth/SignupPage'));

// const NewsPage = lazy(() => import('../pages/news/NewsPage'));

// const NotFoundPage = lazy(() => import('../pages/NotFoundPage'));

export function AppRoutes() {
  const element = useRoutes([
    // 홈 (Navbar "홈" 버튼 - 현재 제거됨)
    { path: '/', element: <HomePage /> },

    // 퀴즈 (Navbar "퀴즈" 버튼)
    {
      path: '/quiz',
      element: <QuizMainPage />,
      children: [
        // { path: 'solve', element: <QuizSolvePage /> },
        //   { path: 'finance', element: lazy(() => import('../pages/quiz/FinanceQuizPage')) },
      ],
    },
    { path: '/quiz/solve', element: <QuizSolvePage /> },
    { path: '/login', element: <LoginPage /> },
    { path: '/signup', element: <SignupPage /> },

    // 상품 (Navbar "상품" 버튼)
    {
      path: '/products',
      element: <ProductsPage />,
      children: [
        // { path: 'savings', element: lazy(() => import('../pages/products/SavingsPage')) },
        // { path: 'deposits', element: lazy(() => import('../pages/products/DepositsPage')) },
      ],
    },

    // 뉴스 (Navbar "뉴스" 버튼)
    // {
    //   path: '/news',
    //   element: <NewsPage />,
    //   children: [{ path: ':newsId', element: lazy(() => import('../pages/news/NewsDetailPage')) }],
    // },

    // 로그인 (Navbar "로그인" 버튼)
    // { path: '/login', element: <LoginPage /> },

    // 404
    // { path: '*', element: <NotFoundPage /> },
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
    </Suspense>
  );
}
