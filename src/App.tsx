// src/App.tsx
import { useState } from 'react';
import reactLogo from './assets/react.svg';
import './App.css';

// ✅ 미리보기 항목(재렌더 비용 줄이려 컴포넌트 밖에 선언)
type Swatch = {
  name: string;
  bg: string; // Tailwind bg- 클래스
  text?: string; // Tailwind text- 클래스
  withBorder?: boolean;
};

const SWATCHES: ReadonlyArray<Swatch> = [
  { name: 'brand-point-500', bg: 'bg-brand-point-500', text: 'text-neutral-900' },
  { name: 'brand-main-400', bg: 'bg-brand-main-400', text: 'text-white' },
  { name: 'brand-main-500', bg: 'bg-brand-main-500', text: 'text-white' },
  { name: 'brand-main-700', bg: 'bg-brand-main-700', text: 'text-white' },
  { name: 'neutral-500', bg: 'bg-neutral-500', text: 'text-white' },
  { name: 'neutral-900', bg: 'bg-neutral-900', text: 'text-white' },
  { name: 'warn-500', bg: 'bg-warn-500', text: 'text-neutral-900' },
  { name: 'error-600', bg: 'bg-error-600', text: 'text-white' },
  // UI 토큰
  { name: 'bg-elev (card)', bg: 'bg-bg-elev', text: 'text-neutral-900', withBorder: true },
];

function App() {
  const [count, setCount] = useState(0);

  return (
    <>
      {/* 기존 Vite+React 데모 */}
      <div className="p-4">
        <a href="https://react.dev" target="_blank" rel="noreferrer">
          <img src={reactLogo} className="h-12 w-12" alt="React logo" />
        </a>
      </div>
      <h1 className="text-2xl font-bold">Vite + React</h1>
      <div className="space-y-2 p-4">
        <button
          type="button"
          className="rounded-lg bg-brand-main-500 px-4 py-2 font-medium text-white hover:bg-brand-main-700"
          onClick={() => setCount((c) => c + 1)}
        >
          count is {count}
        </button>
        <p className="text-neutral-900">
          Edit <code className="font-mono">src/App.tsx</code> and save to test HMR
        </p>
      </div>
      <p className="px-4 text-neutral-500">Click on the Vite and React logos to learn more</p>

      {/* ✅ 색상 토큰 샌드박스 */}
      <section className="mx-auto mt-8 max-w-5xl space-y-6 px-4">
        <header>
          <h2 className="text-xl font-semibold text-neutral-900">Color Sandbox</h2>
          <p className="text-sm text-neutral-500">
            Tailwind config에 등록된 색상을 빠르게 테스트하세요. 클래스가 없으면(데이터 없음) 기본
            배경처럼 보일 수 있습니다.
          </p>
        </header>

        {/* 팔레트 카드 그리드 */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 md:grid-cols-3">
          {SWATCHES.map((s) => (
            <div
              key={s.name}
              className={[
                'rounded-xl p-4 shadow-sm',
                s.bg,
                s.text ?? 'text-neutral-900',
                s.withBorder ? 'border border-border' : '',
              ].join(' ')}
            >
              <div className="text-sm opacity-80">bg-{s.name}</div>
              <div className="mt-1 text-lg font-semibold">Sample Text</div>
              <div className="mt-3 flex gap-2">
                <span className="rounded-md bg-white/20 px-2 py-1 text-xs backdrop-blur">
                  .{s.bg}
                </span>
                {s.text && (
                  <span className="rounded-md bg-white/20 px-2 py-1 text-xs backdrop-blur">
                    .{s.text}
                  </span>
                )}
              </div>
            </div>
          ))}
        </div>

        {/* 버튼/배지 컴포넌트 예시 */}
        <div className="space-y-3">
          <h3 className="text-lg font-semibold text-neutral-900">Components</h3>
          <div className="flex flex-wrap items-center gap-3">
            <button className="rounded-lg bg-brand-main-500 px-4 py-2 text-white hover:bg-brand-main-700">
              Primary
            </button>
            <button className="rounded-lg bg-brand-point-500 px-4 py-2 text-neutral-900 hover:brightness-95">
              Secondary
            </button>
            <button className="rounded-lg bg-warn-500 px-4 py-2 text-neutral-900 hover:brightness-95">
              Warning
            </button>
            <button className="rounded-lg bg-error-600 px-4 py-2 text-white hover:brightness-95">
              Danger
            </button>
            <span className="rounded-full border border-border bg-bg-elev px-3 py-1 text-sm text-neutral-900">
              Badge
            </span>
          </div>

          {/* 카드/보더 테스트 */}
          <div className="rounded-xl border border-border bg-bg-elev p-4">
            <div className="text-neutral-900">Elevated Card</div>
            <p className="text-sm text-neutral-500">
              bg-bg-elev + border-border + text-neutral-900
            </p>
          </div>
        </div>
      </section>
    </>
  );
}

export default App;
