// src/features/quiz/components/QuizMain.tsx
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchQuizHistories } from '../services/api/quizApi';

const QuizMain: React.FC = () => {
  const navigate = useNavigate();
  const [hasCompletedToday, setHasCompletedToday] = useState<boolean | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const handleStartClick = () => {
    if (!hasCompletedToday) {
      navigate('/quiz/solve');
    }
  };

  // 오늘 퀴즈를 풀었는지 확인
  useEffect(() => {
    const checkTodayQuizStatus = async () => {
      try {
        // 한국 시간(KST, UTC+9) 기준으로 오늘 날짜 계산
        const today = new Intl.DateTimeFormat('en-CA', {
          timeZone: 'Asia/Seoul',
        }).format(new Date()); // YYYY-MM-DD 형식으로 반환
        const response = await fetchQuizHistories({
          fromDate: today,
          toDate: today,
          page: 1,
          size: 1,
        });

        // 오늘 날짜에 풀이 기록이 있는지 확인
        const todayRecord = response.data.dailySummaries.find(
          (summary) => summary.solvedAt === today,
        );

        setHasCompletedToday(!!todayRecord);
      } catch (error) {
        console.error('퀴즈 히스토리 조회 실패:', error);
        setHasCompletedToday(false); // 에러 시 퀴즈를 풀 수 있도록 설정
      } finally {
        setIsLoading(false);
      }
    };

    checkTodayQuizStatus();
  }, []);

  return (
    <div className="relative h-screen bg-gradient-to-br from-emerald-100 via-emerald-50 to-green-100">
      <div className="flex flex-col items-center justify-center px-4 py-12 pt-[var(--navbar-h,64px)]">
        {/* 배경 요소 (생략 없이 유지) */}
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

        {/* 본문 */}
        <div className="relative z-10 mx-auto mt-40 max-w-4xl">
          <div className="text-center">
            <div
              className={`mb-6 inline-flex items-center rounded-full border px-6 py-2 text-sm font-semibold shadow-md ${
                isLoading
                  ? 'border-gray-300 bg-gray-100 text-gray-500'
                  : hasCompletedToday
                    ? 'border-green-500 bg-gradient-to-r from-green-500/30 to-emerald-400/20 text-green-600'
                    : 'border-brand-point-500 bg-gradient-to-r from-brand-point-500/30 to-brand-main-400/20 text-brand-main-500'
              }`}
            >
              <div
                className={`mr-2 h-2 w-2 rounded-full ${
                  isLoading
                    ? 'bg-gray-400'
                    : hasCompletedToday
                      ? 'bg-green-500'
                      : 'animate-pulse bg-brand-main-500'
                }`}
              ></div>
              {isLoading
                ? '로딩 중...'
                : hasCompletedToday
                  ? '✅ 오늘 퀴즈 완료'
                  : '⚡ 실시간 퀴즈 진행 중'}
            </div>

            <h1
              className={`mb-4 bg-gradient-to-r bg-clip-text text-5xl font-extrabold text-transparent md:text-6xl ${
                hasCompletedToday
                  ? 'from-green-500 to-emerald-400'
                  : 'from-brand-main-500 to-brand-main-400'
              }`}
            >
              오늘의 퀴즈
            </h1>

            <div className="mx-auto mb-12 max-w-md text-lg leading-relaxed text-gray-600">
              {hasCompletedToday ? (
                <>
                  🎉 오늘 퀴즈를 완료하셨습니다!
                  <br />✨ 내일 또 다른 퀴즈로 만나요!
                </>
              ) : (
                <>
                  💡지식을 쌓고 마일리지도 받아보세요!
                  <br />
                  💡매일 새로운 퀴즈로 실력을 향상시켜보세요!
                </>
              )}
            </div>

            {/* 더 넓어진 카드 */}
            <div className="relative mx-auto w-full max-w-lg overflow-hidden rounded-3xl border-2 border-brand-point-500 bg-white p-6 shadow-2xl sm:max-w-xl sm:p-8 md:max-w-2xl md:p-10 lg:max-w-3xl">
              <div className="absolute right-0 top-0 -mr-16 -mt-16 h-32 w-32 rounded-full bg-gradient-to-br from-brand-point-500/30 to-transparent opacity-50"></div>

              <div className="relative z-10 grid grid-cols-1 gap-6 md:grid-cols-2">
                {/* 통계 카드 - 좌측 */}
                <div className="rounded-2xl border-2 border-brand-point-500 bg-gradient-to-r from-brand-point-500/20 to-brand-main-400/10 p-6">
                  <div className="mb-2 text-lg font-semibold text-brand-main-500">
                    📝 총 문제 갯수
                  </div>
                  <div className="text-4xl font-bold text-brand-main-500">
                    10<span className="ml-1 text-lg font-medium">개</span>
                  </div>
                </div>

                {/* 통계 카드 - 우측 */}
                <div className="rounded-2xl border-2 border-amber-200 bg-gradient-to-r from-amber-50 to-yellow-50 p-6">
                  <div className="mb-2 text-lg font-semibold text-amber-700">🍚 획득 가능 쌀</div>
                  <div className="text-4xl font-bold text-amber-800">
                    80,000<span className="ml-1 text-lg font-medium">쌀</span>
                  </div>
                </div>

                {/* CTA 버튼 - 전체 폭 */}
                <button
                  className={`w-full transform rounded-2xl px-8 py-4 text-lg font-bold shadow-lg transition-all duration-300 focus:outline-none md:col-span-2 ${
                    isLoading
                      ? 'cursor-not-allowed bg-gray-400 text-white'
                      : hasCompletedToday
                        ? 'cursor-not-allowed bg-gradient-to-r from-gray-400 to-gray-500 text-white'
                        : 'bg-gradient-to-r from-brand-main-500 to-brand-main-400 text-white hover:scale-105 hover:shadow-xl hover:brightness-110 focus:ring-4 focus:ring-brand-main-500/50'
                  }`}
                  onClick={handleStartClick}
                >
                  {isLoading
                    ? '로딩 중...'
                    : hasCompletedToday
                      ? '✅ 오늘 퀴즈 완료'
                      : '🚀 퀴즈 시작하기'}
                </button>
              </div>
            </div>

            <div className="mt-12 text-center">
              <div className="inline-flex items-center rounded-full bg-gray-50 px-4 py-2 text-sm text-gray-500"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default QuizMain;
