import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import type { QuizEndProps, QuizType, RawQuizType } from '../types/QuizQuestion';
import { submitQuizAnswers } from '../services/api/quizApi';
import type { QuizSubmitResultItem } from '../types/QuizQuestion';
import { useLoginInfoStore } from '../../auth/stores/useLoginInfoStore';

const quizStats = (correctCount: number, totalRice: number, timeText: string) => [
  {
    label: '정답 개수',
    value: `${correctCount}`,
    colorClass: 'text-brand-main-500',
    bgClass:
      'bg-gradient-to-br from-brand-point-500/20 to-brand-main-400/10 border-brand-point-500',
  },
  {
    label: '획득 쌀',
    value: totalRice.toLocaleString('ko-KR'),
    colorClass: 'text-amber-700',
    bgClass: 'bg-gradient-to-br from-amber-50 to-amber-100 border-amber-200',
  },
  {
    label: '걸린 시간',
    value: timeText,
    colorClass: 'text-brand-main-500',
    bgClass: 'bg-gradient-to-br from-brand-point-500/10 to-brand-main-400/5 border-brand-point-400',
  },
];

// 타입 표기를 최대한 넓게 수용하도록 정규화
const normalizeQuizType = (t: RawQuizType): QuizType => {
  const u = String(t ?? '').toUpperCase();
  if (u === 'OBJECTIVE' || u === 'MULTIPLE_CHOICE' || u === 'MCQ' || u === 'CHOICE')
    return 'OBJECTIVE';
  if (u === 'SUBJECTIVE' || u === 'SHORT' || u === 'SUBJECTIVCE') return 'SUBJECTIVE';
  return 'OBJECTIVE';
};

// id 정규화 (문자/숫자 혼합을 모두 허용)
const normalizeQuizId = (q: any, idx: number) => {
  const id = q?.id ?? q?.quizId ?? q?.questionId ?? q?._id;
  if (!id) {
    throw new Error(`문항 ${idx + 1}의 id가 없습니다. (id/quizId/questionId/_id 모두 없음)`);
  }
  return String(id);
};

// 세금 구간 정보
const TAX_BRACKETS = [
  { min: 0, max: 400_000, rate: 0.06, name: '소득세구간1' },
  { min: 401_000, max: 900_000, rate: 0.1, name: '소득세구간2' },
  { min: 901_000, max: 1_300_000, rate: 0.13, name: '소득세구간3' },
  { min: 1_301_000, max: 1_600_000, rate: 0.15, name: '소득세구간4' },
];

// 세금 계산 함수
const calculateTax = (income: number) => {
  for (const bracket of TAX_BRACKETS) {
    if (income >= bracket.min && income <= bracket.max) {
      return {
        tax: Math.floor(income * bracket.rate),
        afterTax: income - Math.floor(income * bracket.rate),
        bracket: bracket.name,
        rate: bracket.rate * 100,
      };
    }
  }
  // 최고 구간을 벗어나면 최고 세율 적용
  const highestBracket = TAX_BRACKETS[TAX_BRACKETS.length - 1];
  return {
    tax: Math.floor(income * highestBracket.rate),
    afterTax: income - Math.floor(income * highestBracket.rate),
    bracket: highestBracket.name,
    rate: highestBracket.rate * 100,
  };
};

export const QuizEnd: React.FC<QuizEndProps> = ({
  questions,
  selectedAnswers,
  correctness,
  elapsedSeconds,
}) => {
  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isSubmitted, setIsSubmitted] = useState(false);
  const [submitResult, setSubmitResult] = useState<string | null>(null);
  const [showTaxModal, setShowTaxModal] = useState(false);
  const { refreshUserInfo } = useLoginInfoStore();

  const RICE_PER_CORRECT_MULTIPLE = 5000;
  const RICE_PER_CORRECT_SHORT = 10000;

  const isMultipleChoice = (quiz: any) => normalizeQuizType(quiz?.type) === 'OBJECTIVE';

  const handleSubmit = async () => {
    if (isSubmitted) {
      // 이미 제출된 경우 세금 모달 표시
      setShowTaxModal(true);

      // 5초 후 퀴즈 메인 페이지로 이동
      setTimeout(() => {
        navigate('/quiz');
      }, 5000);

      return;
    }

    setIsSubmitting(true);
    try {
      // 길이 불일치 검사: 정답 여부 배열만 확인
      if (questions.length !== correctness.length) {
        setSubmitResult('결과 계산에 필요한 데이터 길이가 일치하지 않습니다.');
        setIsSubmitting(false);
        return;
      }

      // 사전검증: id 누락 검사 (여러 키 지원)
      const missing: number[] = [];
      questions.forEach((q, i) => {
        const id = q?.id ?? q?.quizId ?? q?.questionId ?? q?._id;
        if (!id) missing.push(i + 1);
      });
      if (missing.length) {
        setSubmitResult(`다음 문항의 id가 없습니다: ${missing.join(', ')}번`);
        setIsSubmitting(false);
        return;
      }

      // payload (서버 명세에 맞게 results 배열 생성)
      const results: QuizSubmitResultItem[] = questions.map((q, idx) => {
        const rawAns = (selectedAnswers as any)[idx];
        const userAnswer = isMultipleChoice(q)
          ? String(rawAns !== undefined && rawAns !== null ? Number(rawAns) + 1 : '')
          : String(rawAns ?? '');
        const boolCorrect = Boolean(correctness[idx]);
        const earnedSsal = boolCorrect
          ? isMultipleChoice(q)
            ? RICE_PER_CORRECT_MULTIPLE
            : RICE_PER_CORRECT_SHORT
          : 0;
        return {
          quizId: Number(normalizeQuizId(q, idx)),
          quizAnswer: String(q.answer ?? ''),
          userAnswer,
          boolCorrect,
          earnedSsal,
        };
      });

      const res = await submitQuizAnswers({ results });
      setSubmitResult(res.message);
      setIsSubmitted(true);

      // 퀴즈 제출 성공 후 사용자 정보 갱신 (쌀 증가 반영)
      await refreshUserInfo();
    } catch (e) {
      console.error('Quiz 제출 실패 오류:', e);
      setSubmitResult(e instanceof Error ? e.message : '제출 실패. 다시 시도해주세요.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}분${s < 10 ? '0' + s : s}초`;
  };

  const correctCount = correctness.filter(Boolean).length;

  const totalRice = questions.reduce((acc, q, idx) => {
    return correctness[idx]
      ? acc + (isMultipleChoice(q) ? RICE_PER_CORRECT_MULTIPLE : RICE_PER_CORRECT_SHORT)
      : acc;
  }, 0);

  const stats = quizStats(correctCount, totalRice, formatTime(elapsedSeconds));

  return (
    <div className="relative h-screen bg-gradient-to-br from-emerald-100 via-emerald-50 to-green-100">
      <div
        className="flex min-h-screen flex-col items-center justify-center overflow-hidden px-4 py-12"
        style={{ paddingTop: 'var(--navbar-h, 64px)' }}
      >
        {/* 배경 요소들 (QuizMain에서 복사) */}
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
        <div className="relative mx-auto w-full max-w-md rounded-xl border-2 border-brand-point-500 bg-white p-8 text-center shadow-lg">
          <h2 className="mb-8 text-3xl font-bold tracking-tight text-brand-main-500">퀴즈 종료</h2>
          <div className="mb-8 flex flex-col items-center gap-4">
            <div className="rounded-full border border-brand-point-500 bg-gray-50 px-7 py-3 text-lg font-bold text-brand-main-500 shadow">
              정답 개수{' '}
              <span className="font-bold text-brand-main-500">
                {correctCount}/{questions.length}개
              </span>
            </div>
            <div className="rounded-full border border-amber-200 bg-gray-50 px-7 py-3 text-lg font-bold text-amber-700 shadow">
              획득 가능 마일리지{' '}
              <span className="font-bold">{totalRice.toLocaleString('ko-KR')}</span>
            </div>
          </div>

          {/* 문제별 정답 결과 */}
          <div>
            <div className="mb-3 text-center text-base font-bold text-brand-main-500">
              문제별 결과
            </div>
            <div className="grid grid-cols-5 justify-items-center gap-3">
              {questions.map((_, idx) => (
                <div
                  key={idx}
                  className="relative flex h-12 w-12 flex-col items-center justify-center rounded-lg border-2 border-brand-point-500 bg-white shadow-sm"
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
                        stroke="#10B981"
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
            {submitResult && (
              <div
                className={`mb-4 text-center ${isSubmitted ? 'text-green-600' : 'text-red-600'}`}
              >
                {submitResult}
              </div>
            )}
            <div className="flex justify-center">
              <button
                className={`mt-4 rounded-lg px-8 py-3 text-white transition-colors disabled:opacity-50 ${
                  isSubmitted
                    ? 'bg-green-500 hover:bg-green-400'
                    : 'bg-brand-main-500 hover:bg-brand-main-400'
                }`}
                onClick={handleSubmit}
                disabled={isSubmitting}
              >
                {isSubmitting ? '제출 중...' : isSubmitted ? '완료' : '완료'}
              </button>
            </div>
          </div>
        </div>

        {/* 세금 정보 모달 */}
        {showTaxModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4">
            <div className="relative w-full max-w-2xl rounded-3xl bg-white p-8 shadow-2xl md:max-w-3xl md:p-10">
              {/* 모달 헤더 */}
              <div className="mb-8 text-center">
                <div className="mb-3 text-4xl">💰</div>
                <h3 className="text-2xl font-extrabold text-gray-900 md:text-3xl">세금 정보</h3>
                <p className="mt-3 text-base text-gray-600 md:text-lg">
                  획득한 쌀에서 세금이 차감됩니다
                </p>
              </div>

              {/* 세금 계산 결과 */}
              <div className="space-y-6">
                {(() => {
                  const taxInfo = calculateTax(totalRice);
                  return (
                    <>
                      <div className="rounded-xl bg-gray-50 p-5 md:p-6">
                        <div className="mb-3 flex justify-between text-base md:text-lg">
                          <span className="text-gray-700">총 획득 쌀</span>
                          <span className="font-extrabold text-gray-900">
                            {totalRice.toLocaleString('ko-KR')} 쌀
                          </span>
                        </div>
                        <div className="mb-3 flex justify-between text-base md:text-lg">
                          <span className="text-gray-700">세금 구간</span>
                          <span className="font-bold text-orange-600">
                            {taxInfo.bracket} ({taxInfo.rate}%)
                          </span>
                        </div>
                        <div className="mb-3 flex justify-between text-base md:text-lg">
                          <span className="text-gray-700">납부 세금</span>
                          <span className="font-bold text-red-600">
                            -{taxInfo.tax.toLocaleString('ko-KR')} 쌀
                          </span>
                        </div>
                        <div className="border-t border-gray-200 pt-3">
                          <div className="flex items-center justify-between">
                            <span className="text-lg font-bold text-gray-900 md:text-xl">
                              실제 획득
                            </span>
                            <span className="text-2xl font-extrabold text-green-600 md:text-3xl">
                              {taxInfo.afterTax.toLocaleString('ko-KR')} 쌀
                            </span>
                          </div>
                        </div>
                      </div>

                      {/* 세금 구간 표 */}
                      <div className="rounded-xl bg-blue-50 p-5 md:p-6">
                        <h4 className="mb-4 text-base font-semibold text-blue-900 md:text-xl">
                          💡 세금 구간표
                        </h4>
                        <div className="space-y-2 text-sm md:text-base">
                          {TAX_BRACKETS.map((bracket, index) => (
                            <div
                              key={index}
                              className={`flex justify-between ${
                                bracket.name === taxInfo.bracket
                                  ? 'font-extrabold text-orange-600'
                                  : 'text-gray-700'
                              }`}
                            >
                              <span>
                                {bracket.min.toLocaleString('ko-KR')} ~{' '}
                                {bracket.max.toLocaleString('ko-KR')} 쌀
                              </span>
                              <span>{bracket.rate * 100}%</span>
                            </div>
                          ))}
                        </div>
                      </div>

                      {/* 진행 바 */}
                      <div className="mt-4">
                        <div className="mb-3 text-center text-base text-gray-600 md:text-lg">
                          5초 후 퀴즈 메인으로 이동합니다...
                        </div>
                        <div className="h-3 w-full rounded-full bg-gray-200">
                          <div
                            className="h-3 rounded-full bg-gradient-to-r from-brand-main-500 to-brand-main-400"
                            style={{
                              animation: 'progress 5s linear forwards',
                              width: '0%',
                            }}
                          />
                        </div>
                      </div>
                    </>
                  );
                })()}
              </div>

              {/* 진행바 애니메이션 키프레임 */}
              <style>{`
                @keyframes progress {
                  from { width: 0%; }
                  to { width: 100%; }
                }
              `}</style>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
