// src/features/common/components/NotFound.tsx
import { Link, useNavigate } from 'react-router-dom';

export function NotFound() {
  const navigate = useNavigate();

  return (
    <main className="mx-auto flex min-h-[calc(100vh-var(--navbar-h))] max-w-3xl flex-col items-center justify-center px-4 text-center">
      <h1 className="mb-2 text-3xl font-extrabold text-neutral-900">404 Not Found</h1>
      <p className="mb-6 text-neutral-500">요청하신 페이지를 찾을 수 없어요.</p>
      <div className="flex gap-3">
        <Link
          to="/"
          className="rounded-full bg-brand-main-500 px-5 py-2 text-white shadow hover:brightness-95"
        >
          홈으로
        </Link>
        <button
          onClick={() => navigate(-1)}
          className="rounded-full bg-brand-point-500 px-5 py-2 text-white shadow hover:brightness-95"
        >
          이전으로
        </button>
      </div>
    </main>
  );
}
