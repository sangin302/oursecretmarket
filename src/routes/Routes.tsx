import { lazy, Suspense } from 'react';
import { useRoutes } from 'react-router-dom';

// 필요한 페이지들 (파일이 아직 없다면 우선 간단 스텁으로 만들어 두세요)
const HomePage = lazy(() => import('../pages/HomePage'));
// const ProductsList    = lazy(() => import('../pages/products/ProductsListPage'));
// const ProductDetail   = lazy(() => import('../pages/products/ProductDetailPage'));
// const ProductEdit     = lazy(() => import('../pages/products/ProductEditPage'));
// const NewsList        = lazy(() => import('../pages/news/NewsListPage'));
// const QuizPage        = lazy(() => import('../pages/QuizPage'));
// const MyPage          = lazy(() => import('../pages/MyPage'));
// const LoginPage       = lazy(() => import('../pages/LoginPage'));
// const SignupPage      = lazy(() => import('../pages/SignupPage'));
// const NotFoundPage    = lazy(() => import('../pages/NotFoundPage'));

export function AppRoutes() {
  const element = useRoutes([
    { path: '/', element: <HomePage /> },
    // products: 목록/상세/수정
    // {
    //   path: '/products',
    //   children: [
    //     { index: true, element: <ProductsList /> },
    //     { path: ':productId', element: <ProductDetail /> },
    //     { path: ':productId/edit', element: <ProductEdit /> },
    //   ],
    // },

    // // news: 목록
    // { path: '/news', element: <NewsList /> },

    // // quiz
    // { path: '/quiz', element: <QuizPage /> },

    // // mypage
    // { path: '/mypage', element: <MyPage /> },

    // // auth
    // { path: '/login', element: <LoginPage /> },
    // { path: '/signup', element: <SignupPage /> },

    // // 기타
    // { path: '/home', element: <Navigate to="/" replace /> },
    // { path: '*', element: <NotFoundPage /> },
  ]);

  // suspense로 lazy 로딩 처리
  // To do: 로딩 화면 개선
  return <Suspense fallback={<div className="p-4">로딩 중…</div>}>{element}</Suspense>;
}
