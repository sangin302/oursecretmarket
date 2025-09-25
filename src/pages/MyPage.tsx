import React from 'react';
import { MyInfo } from '../features/my/components/MyInfo';
import { MyTransactionHistory } from '../features/my/components/MyTransactionHistory';

export default function MyPage() {
  return (
    <div className="to-white-100 relative min-h-screen w-full overflow-hidden bg-gradient-to-br from-emerald-100 via-emerald-50">
      {/* 배경 장식 요소 */}
      <div className="absolute left-10 top-20 h-40 w-40 animate-pulse rounded-full bg-gradient-to-br from-emerald-400/20 to-green-600/10 blur-2xl"></div>
      <div
        className="absolute right-20 top-60 h-32 w-32 animate-bounce rounded-full bg-gradient-to-br from-lime-400/25 to-emerald-500/15 blur-xl"
        style={{ animationDuration: '3s' }}
      ></div>
      <div className="absolute bottom-40 left-1/4 h-48 w-48 rounded-full bg-gradient-to-br from-green-300/15 to-emerald-400/10 blur-3xl"></div>
      <div
        className="absolute right-1/3 top-1/2 h-36 w-36 animate-pulse rounded-full bg-gradient-to-br from-emerald-500/20 to-lime-400/10 blur-2xl"
        style={{ animationDelay: '1s' }}
      ></div>
      <div
        className="absolute right-1/4 top-32 h-8 w-8 rotate-45 animate-spin rounded-lg bg-gradient-to-br from-emerald-400 to-green-500 shadow-lg"
        style={{ animationDuration: '8s' }}
      ></div>
      <div
        className="absolute bottom-1/3 left-1/3 h-6 w-6 animate-bounce rounded-full bg-gradient-to-br from-lime-400 to-emerald-500 shadow-md"
        style={{ animationDelay: '2s' }}
      ></div>
      <div className="absolute right-10 top-2/3 h-10 w-10 rotate-12 animate-pulse rounded-lg bg-gradient-to-br from-green-400 to-emerald-600 shadow-lg"></div>
      <div className="absolute left-1/2 top-1/4 h-4 w-4 animate-ping rounded-full bg-emerald-400/30"></div>
      <div
        className="absolute bottom-1/4 right-1/2 h-3 w-3 animate-ping rounded-full bg-lime-400/40"
        style={{ animationDelay: '1.5s' }}
      ></div>

      {/* 콘텐츠: MyInfo만 가운데 배치 */}
      <main className="relative z-10 mx-auto flex min-h-screen w-full max-w-7xl flex-col items-center justify-start px-4 pb-12 pt-[80px]">
        <MyInfo />
        <MyTransactionHistory />
      </main>
    </div>
  );
}
