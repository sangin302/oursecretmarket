import { MyInfo } from '../features/my/components/MyInfo';
import { MyTransactionHistory } from '../features/my/components/MyTransactionHistory';
import { SchoolRankingPanel } from '../features/my/components/SchoolRankingPanel';

export default function MyPage() {
  return (
    <div>
      {/* 콘텐츠: MyInfo만 가운데 배치 */}
      <main className="relative z-10 mx-auto flex min-h-screen w-full max-w-7xl flex-col items-center justify-start px-4 pb-12 pt-[80px]">
        <MyInfo />
        <SchoolRankingPanel />
        <MyTransactionHistory />
      </main>
    </div>
  );
}
