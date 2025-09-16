// src/features/quiz/components/QuizMain.tsx
import React from 'react';
import { useNavigate } from 'react-router-dom';

interface QuizStat {
  label: string;
  value: string;
  colorClass: string;
  bgClass: string;
}

const quizStats: QuizStat[] = [
  {
    label: '오늘 참여자',
    value: '1,234',
    colorClass: 'text-blue-700',
    bgClass: 'bg-gradient-to-br from-blue-50 to-blue-100 border-blue-200',
  },
  {
    label: '총 회원 수',
    value: '1,234',
    colorClass: 'text-emerald-700',
    bgClass: 'bg-gradient-to-br from-emerald-50 to-emerald-100 border-emerald-200',
  },
  {
    label: '평균 정답률',
    value: '87%',
    colorClass: 'text-amber-700',
    bgClass: 'bg-gradient-to-br from-amber-50 to-amber-100 border-amber-200',
  },
];

const QuizMain: React.FC = () => {
  const navigate = useNavigate();

  const handleStartClick = () => {
    navigate('/quiz/solve');
  };

  return (
    <div className="relative h-screen overflow-hidden bg-gradient-to-br from-emerald-100 via-emerald-50 to-green-100">
      <div className="flex flex-col items-center justify-center px-4 py-12 pt-[var(--navbar-h,64px)]">
        {/* 배경 요소 */}
        {/* <div className="pointer-events-none absolute inset-0 overflow-hidden"> */}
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
        {/* </div> */}

        {/* 퀴즈 통계 카드 및 본문 */}
        <div className="relative z-10 mx-auto max-w-4xl">
          <div className="mb-16 grid grid-cols-1 gap-6 md:grid-cols-3">
            {quizStats.map((stat) => (
              <div
                key={stat.label}
                className={`${stat.bgClass} transform rounded-2xl border-2 p-6 text-center shadow-lg transition-all duration-300 hover:scale-105 hover:shadow-xl`}
              >
                <div className={`mb-2 text-3xl font-bold ${stat.colorClass}`}>{stat.value}</div>
                <div className="text-sm font-medium uppercase tracking-wide text-gray-600">
                  {stat.label}
                </div>
              </div>
            ))}
          </div>

          <div className="text-center">
            <div className="mb-6 inline-flex items-center rounded-full border border-green-200 bg-gradient-to-r from-green-100 to-emerald-100 px-6 py-2 text-sm font-semibold text-green-800 shadow-md">
              <div className="mr-2 h-2 w-2 animate-pulse rounded-full bg-green-500"></div>
              실시간 퀴즈 진행 중
            </div>

            <h1 className="mb-4 bg-gradient-to-r from-green-600 to-emerald-600 bg-clip-text text-5xl font-extrabold text-transparent md:text-6xl">
              오늘의 퀴즈
            </h1>

            <div className="mx-auto mb-12 max-w-md text-lg leading-relaxed text-gray-600">
              💡지식을 쌓고 마일리지도 받아보세요!
              <br />
              💡매일 새로운 퀴즈로 실력을 향상시켜보세요!
            </div>

            <div className="relative mx-auto max-w-md overflow-hidden rounded-3xl border-2 border-green-200 bg-white p-8 shadow-2xl">
              <div className="absolute right-0 top-0 -mr-16 -mt-16 h-32 w-32 rounded-full bg-gradient-to-br from-green-100 to-transparent opacity-50"></div>
              <div className="relative z-10">
                <div className="mb-8 space-y-6">
                  <div className="rounded-2xl border-2 border-green-200 bg-gradient-to-r from-green-50 to-emerald-50 p-6">
                    <div className="mb-2 text-lg font-semibold text-green-700">총 문제 갯수</div>
                    <div className="text-4xl font-bold text-green-800">
                      10<span className="ml-1 text-lg font-medium">개</span>
                    </div>
                  </div>
                  <div className="rounded-2xl border-2 border-amber-200 bg-gradient-to-r from-amber-50 to-yellow-50 p-6">
                    <div className="mb-2 text-lg font-semibold text-amber-700">
                      획득 가능 마일리지
                    </div>
                    <div className="text-4xl font-bold text-amber-800">
                      80,000<span className="ml-1 text-lg font-medium">P</span>
                    </div>
                  </div>
                </div>

                <button
                  className="w-full transform rounded-2xl bg-gradient-to-r from-green-500 to-emerald-500 px-8 py-4 text-lg font-bold text-white shadow-lg transition-all duration-300 hover:scale-105 hover:from-green-600 hover:to-emerald-600 hover:shadow-xl"
                  onClick={handleStartClick}
                >
                  퀴즈 시작하기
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
