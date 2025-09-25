import React, { useState } from 'react';
import type { QuizEndProps } from '../types/QuizQuestion';
import { submitQuizAnswers } from '../services/api/quizApi';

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

export const QuizEnd: React.FC<QuizEndProps> = ({
  questions,
  selectedAnswers,
  correctness,
  elapsedSeconds,
}) => {
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitResult, setSubmitResult] = useState<string | null>(null);

  const handleSubmit = async () => {
    setIsSubmitting(true);
    try {
      // API 호출용 배열 생성
      const payload = questions.map((q, idx) => ({
        quizId: q.id,
        quizAnswer: q.answer,
        userAnswer: String(selectedAnswers[q.id] ?? ''),
        boolCorrect: correctness[idx] ?? false,
        earnedSsal: correctness[idx] ? (q.type === 'MULTIPLE_CHOICE' ? 5000 : 10000) : 0,
      }));
      const res = await submitQuizAnswers(payload);
      setSubmitResult(res.message);
    } catch (e) {
      console.error('Quiz 제출 실패 에러:', e);
      setSubmitResult('제출 실패. 다시 시도해주세요.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}분 ${s < 10 ? '0' + s : s}초`;
  };

  const RICE_PER_CORRECT_MULTIPLE = 5000;
  const RICE_PER_CORRECT_SHORT = 10000;

  // correctness 배열로 정답 개수 계산
  const correctCount = correctness.filter(Boolean).length;

  // correctness 배열로 총 마일리지 계산
  const totalRice = questions.reduce((acc, q, idx) => {
    return correctness[idx]
      ? acc + (q.type === 'MULTIPLE_CHOICE' ? RICE_PER_CORRECT_MULTIPLE : RICE_PER_CORRECT_SHORT)
      : acc;
  }, 0);

  const stats = quizStats(correctCount, totalRice, formatTime(elapsedSeconds));

  return (
    <div
      className="relative flex min-h-screen flex-col items-center justify-center overflow-hidden bg-gradient-to-br from-emerald-50 via-white to-green-50 px-4 py-12"
      style={{ paddingTop: 'var(--navbar-h, 64px)' }}
    >
      {/* 통계 카드 */}
      <div className="relative z-10 mx-auto mb-12 grid max-w-3xl grid-cols-1 gap-6 md:grid-cols-3">
        {stats.map((stat) => (
          <div
            key={stat.label}
            className={`${stat.bgClass} rounded-2xl border-2 p-6 text-center shadow-lg`}
          >
            <div className={`mb-2 text-3xl font-bold ${stat.colorClass}`}>{stat.value}</div>
            <div className="text-sm font-medium uppercase tracking-wide text-gray-600">
              {stat.label}
            </div>
          </div>
        ))}
      </div>

      {/* 결과 박스 */}
      <div
        className="relative mx-auto w-full max-w-md rounded-xl border-2 p-8 text-center"
        style={{ borderColor: '#22c55e', boxShadow: '0 6px 24px 0 rgba(34,197,94,0.08)' }}
      >
        <h2 className="mb-8 text-3xl font-bold tracking-tight text-emerald-600">퀴즈 완료</h2>
        <div className="mb-8 flex flex-col items-center gap-4">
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

        {/* 문제별 정답 결과 */}
        <div>
          <div className="mb-3 text-left text-base font-bold text-emerald-600">문제별 결과</div>
          <div className="flex justify-center gap-4">
            {questions.map((q, idx) => (
              <div
                key={idx}
                className="relative flex h-12 w-12 flex-col items-center justify-center rounded-lg border-2 border-emerald-300 bg-white"
                style={{ boxShadow: '0 2px 8px rgba(34,197,94,0.09)' }}
              >
                <span className="absolute left-1 top-1 text-xs text-gray-400">{idx + 1}</span>
                {correctness[idx] ? (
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
            ))}
          </div>
        </div>
        <div>
          {/* 기존 퀴즈 완료/결과 UI */}
          {submitResult && <div className="mb-4 text-center text-red-600">{submitResult}</div>}
          <button
            className="rounded bg-green-600 px-8 py-3 text-white hover:bg-green-700 disabled:opacity-50"
            onClick={handleSubmit}
            disabled={isSubmitting}
          >
            {isSubmitting ? '제출 중...' : '완료'}
          </button>
        </div>
      </div>
    </div>
  );
};
