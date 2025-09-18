import React, { useState, useEffect, useRef } from 'react';
import { QuizEnd } from './QuizEnd';

interface ArticleType {
  title: string;
  date: string;
  summary: string[];
  content: string;
}

type MultipleChoiceQuestion = {
  type: 'multiple';
  num: number;
  text: string;
  choices: string[];
  correctAnswerIndex: number;
  explanation: string;
};

type ShortAnswerQuestion = {
  type: 'short';
  num: number;
  text: string;
  correctAnswer: string;
  explanation: string;
};

type QuestionType = MultipleChoiceQuestion | ShortAnswerQuestion;

const article: ArticleType = {
  title: "[S리포트⑤]AI·빅데이터·인력 '삼각 공조'…한화 보험 사기 적발 비결",
  date: '2025. 8. 15. 10:32',
  summary: [
    'AI 기반 사기 탐지 시스템으로 적발률 300% 증가',
    '빅데이터 분석을 통한 신속한 위변조 평가',
    '인력과 기술의 효과적인 연계 모델 구축',
  ],
  content: `한화생명은 인공지능(AI)과 빅데이터, 보험사기조사팀의 협업으로 보험 사기, 위조/과실 사고의 탐지 시스템을 고도화하고 있다... (예시 텍스트)`,
};

const questions: QuestionType[] = [
  {
    type: 'multiple',
    num: 1,
    text: 'AI 기반 보험사기 탐지 시스템의 주요 장점은 무엇인가요?',
    choices: ['인플레이션', '빅데이터', '금리', '디플레이션'],
    correctAnswerIndex: 1,
    explanation: '빅데이터 분석을 통해 빠르고 정확하게 사기를 탐지할 수 있기 때문입니다.',
  },
  {
    type: 'short',
    num: 2,
    text: '보험 사기 탐지에서 가장 중요한 개념을 한 문장으로 적어보세요.',
    correctAnswer: '빅데이터',
    explanation: '빅데이터가 탐지의 핵심 기술입니다.',
  },
  {
    type: 'multiple',
    num: 3,
    text: '보험 사기 탐지에 가장 중요한 요소는?',
    choices: ['가격', '빅데이터', '인력과 기술 연계', '광고'],
    correctAnswerIndex: 2,
    explanation: '인력과 기술의 협력이 사기 탐지의 효율성을 높입니다.',
  },
  {
    type: 'short',
    num: 4,
    text: '보험 사기 적발 시스템의 효과를 높이는 방법은?',
    correctAnswer: '수동 처리',
    explanation: 'AI와 빅데이터를 결합하면 탐지 정확도가 크게 향상됩니다.',
  },
  {
    type: 'multiple',
    num: 5,
    text: 'AI가 사기 탐지에 어떻게 기여하나요?',
    choices: ['예측 모델', '마케팅', '고객 관리', '재무 분석'],
    correctAnswerIndex: 0,
    explanation: 'AI는 예측 모델을 통해 사기 가능성을 판별합니다.',
  },
  {
    type: 'short',
    num: 6,
    text: '삼각 공조란 무엇을 의미하나요?',
    correctAnswer: '몰라요',
    explanation: '세 가지 요소가 협력하여 보험 사기를 탐지하는 것을 의미합니다.',
  },
  {
    type: 'short',
    num: 7,
    text: '빅데이터 분석의 핵심 포인트는 무엇인가요?',
    correctAnswer: '데이터분석',
    explanation: '정확한 데이터 분석이 사기 탐지에 필수적입니다.',
  },
  {
    type: 'short',
    num: 8,
    text: '보험사기조사팀의 역할은?',
    correctAnswer: '사기 사례 조사',
    explanation: '보험사기조사팀은 사기 사례를 조사해 정확성을 확보합니다.',
  },
  {
    type: 'multiple',
    num: 9,
    text: 'AI 기반 탐지시스템 도입 후 변화는?',
    choices: ['적발률 증가', '비용 증가', '서비스 저하', '무관심 증가'],
    correctAnswerIndex: 0,
    explanation: '도입 이후 보험 사기 적발률이 크게 증가했습니다.',
  },
  {
    type: 'multiple',
    num: 10,
    text: '위변조 평가란 무엇인가요?',
    choices: ['정확도 평가', '불법 변조 탐지', '마케팅 전략', '고객 만족도'],
    correctAnswerIndex: 1,
    explanation: '불법 변조를 탐지해 보험 사고의 신뢰도를 높입니다.',
  },
];

interface QuizSolveProps {
  onBack: () => void;
}

export const QuizSolve: React.FC<QuizSolveProps> = () => {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [, setSelectedChoiceIndex] = useState<number | null>(null);
  const [shortAnswer, setShortAnswer] = useState('');
  const [selectedAnswers, setSelectedAnswers] = useState<{ [key: number]: number | string }>({});
  const [showModal, setShowModal] = useState(false);
  const [elapsedSeconds, setElapsedSeconds] = useState(0);

  // 쌀 애니메이션 상태
  const [riceAnimationKey, setRiceAnimationKey] = useState(0);
  const [fallingRice, setFallingRice] = useState<
    { id: number; x: number; delay: number; rotation: number }[]
  >([]);
  const [accumulatedRice, setAccumulatedRice] = useState<
    { id: number; x: number; y: number; size: number }[]
  >([]);

  const intervalRef = useRef<number | null>(null);

  // 퀴즈 완료 상태 추가
  const [isFinished, setIsFinished] = useState(false);

  useEffect(() => {
    intervalRef.current = window.setInterval(() => {
      setElapsedSeconds((prev) => prev + 1);
    }, 1000);
    return () => {
      if (intervalRef.current !== null) clearInterval(intervalRef.current);
    };
  }, []);

  const answeredCount = Object.keys(selectedAnswers).length;

  useEffect(() => {
    if (answeredCount === 0) {
      setFallingRice([]);
      setAccumulatedRice([]);
      setRiceAnimationKey((prev) => prev + 1);
      return;
    }
    const newRice = Array.from({ length: 6 }, (_, i) => ({
      id: Date.now() + i + riceAnimationKey * 100,
      x: Math.random() * 80 + 10,
      delay: Math.random() * 800,
      rotation: Math.random() * 180 - 90,
    }));
    setFallingRice(newRice);
    setTimeout(() => setFallingRice([]), 2000);
    setRiceAnimationKey((prev) => prev + 1);

    const accRice = Array.from({ length: Math.min(answeredCount * 2, 15) }, (_, i) => ({
      id: Date.now() + i + riceAnimationKey * 1000,
      x: Math.random() * 80 + 5,
      y: Math.random() * 50 + 5,
      size: Math.random() * 1 + 1,
    }));
    setAccumulatedRice(accRice);
  }, [answeredCount, riceAnimationKey]);

  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}분 ${s < 10 ? '0' + s : s}초`;
  };

  const currentQuestion = questions[currentIndex];

  const isMultipleChoice = (question: QuestionType): question is MultipleChoiceQuestion =>
    question.type === 'multiple';

  const handleChoiceClick = (choiceIndex: number) => {
    if (showModal) return;
    setSelectedChoiceIndex(choiceIndex);
    setSelectedAnswers((prev) => ({
      ...prev,
      [currentIndex]: choiceIndex,
    }));
    setShowModal(true);
  };

  const handleShortAnswerSubmit = () => {
    if (showModal || shortAnswer.trim() === '') return;
    setSelectedAnswers((prev) => ({
      ...prev,
      [currentIndex]: shortAnswer.trim().toLowerCase(),
    }));
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setSelectedChoiceIndex(null);
    setShortAnswer('');
    setCurrentIndex((prev) => {
      if (prev < questions.length - 1) {
        return prev + 1;
      }
      return prev;
    });
  };

  // 쌀 계산: 객관식 5000, 주관식 10000
  const RICE_PER_CORRECT_MULTIPLE = 5000;
  const RICE_PER_CORRECT_SHORT = 10000;

  const calculateEstimatedRice = () => {
    let rice = 0;
    Object.entries(selectedAnswers).forEach(([idxStr, answer]) => {
      const idx = Number(idxStr);
      const question = questions[idx];
      if (isMultipleChoice(question)) {
        if (answer === question.correctAnswerIndex) rice += RICE_PER_CORRECT_MULTIPLE;
      } else {
        if (
          typeof answer === 'string' &&
          answer.toLowerCase() === question.correctAnswer.toLowerCase()
        )
          rice += RICE_PER_CORRECT_SHORT;
      }
    });
    return rice;
  };

  const isCorrect = () => {
    const answer = selectedAnswers[currentIndex];
    if (answer === undefined) return false;
    if (isMultipleChoice(currentQuestion)) {
      return answer === currentQuestion.correctAnswerIndex;
    } else {
      return (
        typeof answer === 'string' &&
        answer.toLowerCase() === currentQuestion.correctAnswer.toLowerCase()
      );
    }
  };

  const isAnswered = currentIndex in selectedAnswers;
  const isLastQuestion = currentIndex === questions.length - 1;

  // 완료 버튼 클릭 핸들러
  const handleCompleteClick = () => {
    setIsFinished(true);
    if (intervalRef.current !== null) {
      clearInterval(intervalRef.current);
    }
  };

  // 결과 화면에서 돌아가기
  const handleBack = () => {
    setIsFinished(false);
    setCurrentIndex(0);
    setSelectedAnswers({});
  };

  // 퀴즈 완료 시 결과 컴포넌트 렌더링
  if (isFinished) {
    return (
      <QuizEnd
        questions={questions}
        selectedAnswers={selectedAnswers}
        elapsedSeconds={elapsedSeconds}
        onBack={handleBack}
        onRetry={() => {
          setIsFinished(false);
          setCurrentIndex(0);
          setSelectedAnswers({});
          setElapsedSeconds(0);
        }}
      />
    );
  }

  return (
    <div
      className="relative flex min-h-screen w-full flex-col items-center bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50"
      style={{ paddingTop: 'var(--navbar-h, 64px)' }}
    >
      {/* 상단 문제 번호 */}
      <div className="flex w-full max-w-6xl flex-row items-start justify-start gap-8">
        {/* 왼쪽: 학습 현황 + 쌀 보상 */}
        <div className="flex w-[280px] min-w-[260px] max-w-[300px] flex-col gap-4">
          {/* 학습 현황 카드 */}
          <div className="rounded-xl border border-emerald-200 bg-gradient-to-br from-emerald-50 to-emerald-100 p-6 shadow-lg">
            <div className="mb-4 flex items-center gap-3">
              <div className="rounded-lg bg-emerald-500 p-2">
                <svg
                  className="h-5 w-5 text-white"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"
                  />
                </svg>
              </div>
              <h3 className="text-lg font-bold text-emerald-800">학습 현황</h3>
            </div>
            {/* Circular Progress */}
            <div className="mb-6 flex items-center justify-center">
              <div className="relative h-24 w-24">
                <svg className="h-24 w-24 -rotate-90 transform" viewBox="0 0 100 100">
                  <circle
                    cx="50"
                    cy="50"
                    r="40"
                    stroke="currentColor"
                    strokeWidth="8"
                    fill="transparent"
                    className="text-emerald-200"
                  />
                  <circle
                    cx="50"
                    cy="50"
                    r="40"
                    stroke="currentColor"
                    strokeWidth="8"
                    fill="transparent"
                    strokeDasharray={`${(answeredCount / questions.length) * 251.2} 251.2`}
                    className="text-emerald-500 transition-all duration-500 ease-out"
                  />
                </svg>
                <div className="absolute inset-0 flex items-center justify-center">
                  <span className="text-lg font-bold text-emerald-700">
                    {Math.round((answeredCount / questions.length) * 100)}%
                  </span>
                </div>
              </div>
            </div>
            {/* Progress Stats */}
            <div className="space-y-3">
              <div className="flex items-center justify-between rounded-lg bg-white/70 p-3">
                <div className="flex items-center gap-2">
                  <div className="h-2 w-2 rounded-full bg-emerald-500"></div>
                  <span className="text-sm font-medium text-emerald-700">완료 문제</span>
                </div>
                <span className="text-sm font-bold text-emerald-800">
                  {answeredCount} / {questions.length}
                </span>
              </div>
              <div className="flex items-center justify-between rounded-lg bg-white/70 p-3">
                <div className="flex items-center gap-2">
                  <div className="h-2 w-2 rounded-full bg-blue-500"></div>
                  <span className="text-sm font-medium text-emerald-700">학습 시간</span>
                </div>
                <span className="text-sm font-bold text-emerald-800">
                  {formatTime(elapsedSeconds)}
                </span>
              </div>
            </div>
          </div>
          {/* 쌀 보상 카드 */}
          <div className="relative overflow-hidden rounded-xl border border-amber-200 bg-gradient-to-br from-amber-50 to-orange-100 p-6 shadow-lg">
            <div className="pointer-events-none absolute inset-0 z-20">
              {fallingRice.map((rice) => (
                <div
                  key={`${rice.id}-${riceAnimationKey}`}
                  className="absolute h-2 w-2 rounded-full bg-gradient-to-br from-amber-200 to-amber-400 shadow-sm"
                  style={{
                    left: `${rice.x}%`,
                    top: '-10px',
                    animationName: 'fall',
                    animationDuration: '2s',
                    animationDelay: `${rice.delay}ms`,
                    animationFillMode: 'forwards',
                    animationTimingFunction: 'cubic-bezier(0.25, 0.46, 0.45, 0.94)',
                    transform: `rotate(${rice.rotation}deg)`,
                  }}
                />
              ))}
            </div>
            <div className="mb-4 flex items-center gap-3">
              <div className="rounded-lg bg-amber-500 p-2">
                <svg
                  className="h-5 w-5 text-white"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1"
                  />
                </svg>
              </div>
              <h3 className="text-lg font-bold text-amber-800">쌀 보상</h3>
            </div>
            <div className="mb-4 flex items-center justify-center">
              <div className="relative">
                <div className="relative h-24 w-20 overflow-hidden rounded-b-2xl border-2 border-amber-300 bg-gradient-to-b from-amber-100 to-amber-200">
                  <div className="absolute inset-0 z-10">
                    {accumulatedRice.map((rice) => (
                      <div
                        key={rice.id}
                        className="absolute animate-pulse rounded-full bg-gradient-to-br from-amber-200 to-amber-400"
                        style={{
                          left: `${rice.x}%`,
                          bottom: `${rice.y}%`,
                          width: `${rice.size * 3}px`,
                          height: `${rice.size * 3}px`,
                          animationDelay: `${Math.random() * 2}s`,
                          animationDuration: `${2 + Math.random() * 2}s`,
                        }}
                      />
                    ))}
                  </div>
                  <div
                    className="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-amber-300 via-amber-200 to-amber-100 transition-all duration-1000 ease-out"
                    style={{
                      height: `${Math.min((answeredCount / questions.length) * 100, 100)}%`,
                    }}
                  >
                    <div className="absolute inset-0 opacity-40">
                      {Array.from({ length: Math.min(answeredCount * 6, 30) }).map((_, i) => (
                        <div
                          key={i}
                          className="absolute animate-pulse rounded-full bg-white"
                          style={{
                            width: `${2 + (i % 3)}px`,
                            height: `${2 + (i % 3)}px`,
                            left: `${10 + ((i * 13) % 80)}%`,
                            top: `${5 + ((i * 17) % 90)}%`,
                            animationDelay: `${i * 0.1}s`,
                            animationDuration: `${1.5 + (i % 3) * 0.5}s`,
                          }}
                        />
                      ))}
                    </div>
                    <div className="absolute bottom-0 left-0 right-0 h-2 bg-gradient-to-t from-amber-400 to-transparent opacity-80"></div>
                  </div>
                  <div className="absolute -top-2 left-1/2 h-4 w-16 -translate-x-1/2 transform rounded-t-lg border-2 border-amber-700 bg-amber-600">
                    <div className="absolute left-1/2 top-1 h-1 w-8 -translate-x-1/2 transform rounded-full bg-amber-800"></div>
                  </div>
                  <div className="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 transform rounded bg-white/80 px-2 py-1 text-xs font-bold text-amber-800">
                    쌀
                  </div>
                </div>
                <div className="absolute -right-1 -top-1 flex h-6 w-6 animate-bounce items-center justify-center rounded-full bg-emerald-500">
                  <span className="text-xs font-bold text-white">{answeredCount}</span>
                </div>
                {answeredCount > 0 && (
                  <>
                    <div className="absolute -left-2 -top-2 animate-ping text-yellow-400">✨</div>
                    <div
                      className="absolute -bottom-1 -right-2 animate-ping text-yellow-400"
                      style={{ animationDelay: '0.5s' }}
                    >
                      ✨
                    </div>
                  </>
                )}
              </div>
            </div>
            <div className="text-center">
              <div className="mb-1 text-2xl font-bold text-amber-800">
                {calculateEstimatedRice().toLocaleString()}
              </div>
              <div className="text-sm text-amber-600">예상 획득 쌀</div>
            </div>
            <div className="mt-4 h-2 overflow-hidden rounded-full bg-amber-200">
              <div
                className="h-full bg-gradient-to-r from-amber-400 to-amber-500 transition-all duration-500 ease-out"
                style={{ width: `${(answeredCount / questions.length) * 100}%` }}
              ></div>
            </div>
            {answeredCount > 0 && (
              <div className="mt-3 text-center">
                <div className="text-xs font-medium text-amber-700">
                  🌾 쌀 {answeredCount}개 수확 완료!
                </div>
              </div>
            )}
          </div>
        </div>
        {/* 가운데: 기사 박스 */}
        <div className="flex-1 rounded-2xl border-2 border-emerald-200 bg-white p-6 shadow-[0_4px_24px_0_rgba(0,128,64,0.06)]">
          <h2 className="mb-2 text-lg font-bold">{article.title}</h2>
          <div className="mb-3 text-xs text-gray-400">{article.date}</div>
          <div className="mb-4">
            <div className="mb-1 text-base font-bold text-emerald-700">핵심 포인트</div>
            <ul className="mb-2 list-disc rounded-lg bg-emerald-50 p-3 pl-4 text-sm text-emerald-800">
              {article.summary.map((line, i) => (
                <li key={i}>{line}</li>
              ))}
            </ul>
          </div>
          <p className="whitespace-pre-line text-sm leading-relaxed text-gray-700">
            {article.content}
          </p>
        </div>
        {/* 오른쪽: 문제/선지 박스 */}
        <div className="flex w-[360px] min-w-[290px] flex-col gap-6">
          <div className="rounded-2xl border-2 border-emerald-300 bg-white p-6 shadow-lg">
            <div className="mb-4 font-semibold text-emerald-700">문제 {currentQuestion.num}</div>
            <div className="mb-6 font-bold">{currentQuestion.text}</div>
            {isMultipleChoice(currentQuestion) ? (
              <div className="flex flex-col gap-3">
                {currentQuestion.choices.map((choice, idx) => (
                  <button
                    key={idx}
                    className={`w-full rounded-lg border-2 py-3 text-center font-semibold transition-all ${
                      isAnswered
                        ? selectedAnswers[currentIndex] === idx
                          ? idx === currentQuestion.correctAnswerIndex
                            ? 'border-green-500 bg-green-100'
                            : 'border-red-500 bg-red-100'
                          : 'border-emerald-200 bg-white'
                        : 'border-emerald-200 bg-white hover:bg-emerald-50 active:bg-emerald-100'
                    }`}
                    onClick={() => handleChoiceClick(idx)}
                    disabled={showModal || isAnswered}
                  >
                    {choice}
                  </button>
                ))}
              </div>
            ) : (
              <div className="flex flex-col gap-3">
                <input
                  type="text"
                  className="rounded-lg border px-3 py-2 focus:outline-none focus:ring-2 focus:ring-emerald-500"
                  value={shortAnswer}
                  onChange={(e) => setShortAnswer(e.target.value)}
                  disabled={showModal || isAnswered}
                  placeholder="답안을 입력하세요"
                />
                <button
                  className="rounded-lg bg-emerald-500 py-2 font-semibold text-white hover:bg-emerald-600 disabled:opacity-50"
                  onClick={handleShortAnswerSubmit}
                  disabled={showModal || shortAnswer.trim() === '' || isAnswered}
                >
                  제출
                </button>
              </div>
            )}
          </div>
          <div className="mt-2 flex justify-between">
            {isLastQuestion && (
              <button
                className="rounded-lg border border-green-500 bg-green-500 px-6 py-2 text-white hover:bg-green-600 disabled:opacity-50"
                onClick={handleCompleteClick}
              >
                완료
              </button>
            )}
          </div>
        </div>
      </div>
      {/* 결과 모달 */}
      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-40">
          <div className="max-w-md rounded-lg bg-white p-6 shadow-lg">
            <h3
              className={`mb-4 text-xl font-bold ${
                isCorrect() ? 'text-green-600' : 'text-red-600'
              }`}
            >
              {isCorrect() ? '정답입니다! 🎉' : '오답입니다. ❌'}
            </h3>
            <p className="mb-6 whitespace-pre-line text-gray-700">{currentQuestion.explanation}</p>
            <button
              onClick={closeModal}
              className="w-full rounded-lg bg-green-500 px-4 py-2 font-semibold text-white hover:bg-green-600"
            >
              닫기
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
