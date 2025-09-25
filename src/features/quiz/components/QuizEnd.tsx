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
  const { refreshUserInfo } = useLoginInfoStore();

  const RICE_PER_CORRECT_MULTIPLE = 5000;
  const RICE_PER_CORRECT_SHORT = 10000;

  const isMultipleChoice = (quiz: any) => normalizeQuizType(quiz?.type) === 'OBJECTIVE';

  const handleSubmit = async () => {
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

      // 3초 후 퀴즈 메인 페이지로 이동
      setTimeout(() => {
        navigate('/quiz');
      }, 3000);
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
    <div
      className="relative flex min-h-screen flex-col items-center justify-center overflow-hidden bg-gradient-to-br from-brand-point-500/10 via-white to-brand-main-400/5 px-4 py-12"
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
            <div className={`mb-4 text-center ${isSubmitted ? 'text-green-600' : 'text-red-600'}`}>
              {submitResult}
              {isSubmitted && (
                <div className="mt-2 text-sm text-gray-600">3초 후 퀴즈 메인으로 이동합니다...</div>
              )}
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
              disabled={isSubmitting || isSubmitted}
            >
              {isSubmitting ? '제출 중...' : isSubmitted ? '✅ 제출 완료' : '완료'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
