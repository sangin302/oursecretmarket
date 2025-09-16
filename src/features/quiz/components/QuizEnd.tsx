import React from 'react';

interface MultipleChoiceQuestion {
  type: 'multiple';
  num: number;
  text: string;
  choices: string[];
  correctAnswerIndex: number;
  explanation: string;
}

interface ShortAnswerQuestion {
  type: 'short';
  num: number;
  text: string;
  correctAnswer: string;
  explanation: string;
}

type QuestionType = MultipleChoiceQuestion | ShortAnswerQuestion;

interface QuizEndProps {
  questions: QuestionType[];
  selectedAnswers: { [key: number]: number | string };
  elapsedSeconds: number;
  onRetry?: () => void;
  onBack: () => void;
}

const quizStats = (correctCount: number, totalRice: number, timeText: string) => [
  {
    label: '총 맞은 개수',
    value: `${correctCount}`,
    colorClass: 'text-emerald-700',
    bgClass: 'bg-gradient-to-br from-emerald-50 to-emerald-100 border-emerald-200',
  },
  {
    label: '획득한 쌀',
    value: totalRice.toLocaleString(),
    colorClass: 'text-amber-700',
    bgClass: 'bg-gradient-to-br from-amber-50 to-amber-100 border-amber-200',
  },
  {
    label: '걸린 시간',
    value: timeText,
    colorClass: 'text-blue-700',
    bgClass: 'bg-gradient-to-br from-blue-50 to-blue-100 border-blue-200',
  },
];

export const QuizEnd: React.FC<QuizEndProps> = ({ questions, selectedAnswers, elapsedSeconds }) => {
  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}분 ${s < 10 ? '0' + s : s}초`;
  };

  const RICE_PER_CORRECT_MULTIPLE = 5000;
  const RICE_PER_CORRECT_SHORT = 10000;

  const getIsCorrect = (q: QuestionType, answer: number | string) => {
    if (q.type === 'multiple') return typeof answer === 'number' && answer === q.correctAnswerIndex;
    else
      return (
        typeof answer === 'string' && answer.trim().toLowerCase() === q.correctAnswer.toLowerCase()
      );
  };

  const correctCount = questions.reduce(
    (acc, q, idx) => acc + (getIsCorrect(q, selectedAnswers[idx]) ? 1 : 0),
    0,
  );
  const totalRice = questions.reduce(
    (acc, q, idx) =>
      getIsCorrect(q, selectedAnswers[idx])
        ? acc + (q.type === 'multiple' ? RICE_PER_CORRECT_MULTIPLE : RICE_PER_CORRECT_SHORT)
        : acc,
    0,
  );
  const stats = quizStats(correctCount, totalRice, formatTime(elapsedSeconds));

  return (
    <div
      className="relative flex flex-col items-center justify-center overflow-hidden bg-gradient-to-br from-emerald-50 via-white to-green-50 px-4 py-12"
      style={{
        minHeight: 'calc(100svh - var(--navbar-h, 64px))',
        scrollMarginTop: 'var(--navbar-h, 64px)',
      }}
    >
      {/* 배경 요소 - QuizMain 코드 재활용 */}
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

      {/* 카드 영역 */}
      <div className="relative z-10 mx-auto mb-12 grid max-w-3xl grid-cols-1 gap-6 md:grid-cols-3">
        {stats.map((stat) => (
          <div
            key={stat.label}
            className={`${stat.bgClass} transform rounded-2xl border-2 p-6 text-center shadow-lg transition-all duration-300`}
          >
            <div className={`mb-2 text-3xl font-bold ${stat.colorClass}`}>{stat.value}</div>
            <div className="text-sm font-medium uppercase tracking-wide text-gray-600">
              {stat.label}
            </div>
          </div>
        ))}
      </div>

      {/* 중앙 퀴즈 완료/결과 박스 */}
      <div
        className="relative mx-auto w-full max-w-md rounded-xl border-2 p-8 text-center"
        style={{ borderColor: '#22c55e', boxShadow: '0 6px 24px 0 rgba(34,197,94,0.08)' }}
      >
        <h2 className="mb-8 text-3xl font-bold tracking-tight text-emerald-600">퀴즈 완료</h2>
        <div className="mb-8 flex flex-col items-center gap-4">
          {/* pill 스타일 */}
          <div className="rounded-full border border-emerald-200 bg-gray-50 px-7 py-3 text-lg font-bold text-emerald-700 shadow">
            총 정답 개수{' '}
            <span className="font-bold text-emerald-600">
              {correctCount}/{questions.length}개
            </span>
          </div>
          <div className="rounded-full border border-amber-200 bg-gray-50 px-7 py-3 text-lg font-bold text-amber-700 shadow">
            획득 가능 마일리지 <span className="font-bold">{totalRice.toLocaleString()}</span>
          </div>
        </div>
        <div>
          <div className="mb-3 text-left text-base font-bold text-emerald-600">문제별 결과</div>
          <div className="flex justify-center gap-4">
            {questions.map((q, idx) => {
              const correct = getIsCorrect(q, selectedAnswers[idx]);
              return (
                <div
                  key={idx}
                  className="relative flex h-12 w-12 flex-col items-center justify-center rounded-lg border-2 border-emerald-300 bg-white"
                  style={{ boxShadow: '0 2px 8px rgba(34,197,94,0.09)' }}
                >
                  <span className="absolute left-1 top-1 text-xs text-gray-400">{q.num}</span>
                  {correct ? (
                    <svg
                      width="28"
                      height="28"
                      viewBox="0 0 20 20"
                      className="absolute inset-2"
                      fill="none"
                    >
                      <path
                        d="M4 10L9 15L16 6"
                        stroke="#22c55e"
                        strokeWidth="3"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      />
                    </svg>
                  ) : (
                    <svg
                      width="28"
                      height="28"
                      viewBox="0 0 20 20"
                      className="absolute inset-2"
                      fill="none"
                    >
                      <path
                        d="M5 5L15 15M15 5L5 15"
                        stroke="#ef4444"
                        strokeWidth="3"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      />
                    </svg>
                  )}
                </div>
              );
            })}
          </div>
        </div>
        {/* 하단 버튼 */}
        <div className="mt-10 flex justify-center gap-3"></div>
      </div>
    </div>
  );
};
