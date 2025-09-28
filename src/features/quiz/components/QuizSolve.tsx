import React, { useState, useEffect, useRef } from 'react';
import { createPortal } from 'react-dom';
import { QuizEnd } from './QuizEnd';
import { fetchDailyQuizzes } from '../services/api/quizApi';
import type { ApiQuiz as RawQuiz, News, ApiQuiz } from '../types/QuizQuestion';

interface QuizSolveProps {
  onBack: () => void;
}

export const QuizSolve: React.FC<QuizSolveProps> = () => {
  const [questions, setQuestions] = useState<RawQuiz[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [shortAnswer, setShortAnswer] = useState('');
  const [selectedAnswers, setSelectedAnswers] = useState<{ [key: number]: number | string }>({});
  const [showModal, setShowModal] = useState(false);
  const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const [article, setArticle] = useState<News | null>(null);
  const [showHintModal, setShowHintModal] = useState(false);
  const [isFinished, setIsFinished] = useState(false);
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const currentQuestion = questions[currentIndex];

  const getChoiceList = (quiz: RawQuiz): string[] => {
    const src =
      (quiz as unknown as { choices?: string[] | string | null }).choices ?? quiz.choiceList;

    if (Array.isArray(src)) return src.filter(Boolean);
    if (typeof src === 'string')
      return src
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean);
    return [];
  };
  useEffect(() => {
    fetchDailyQuizzes()
      .then((data) => {
        setQuestions(data.data.quizzes);
        if (data.data.quizzes.length > 0) setArticle(data.data.quizzes[0].news);
      })
      .catch((error) => {
        console.error('퀴즈 불러오기 실패:', error);
      });
  }, []);

  useEffect(() => {
    if (questions.length > 0) setArticle(questions[currentIndex].news);
  }, [questions, currentIndex]);

  useEffect(() => {
    intervalRef.current = setInterval(() => {
      setElapsedSeconds((prev) => prev + 1);
    }, 1000);
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
    };
  }, []);

  const answeredCount = Object.keys(selectedAnswers).length;

  const isMultipleChoice = (quiz: ApiQuiz) => {
    const normalizedType = String(quiz.type ?? '').toUpperCase();
    return (
      normalizedType === 'MULTIPLE_CHOICE' ||
      normalizedType === 'OBJECTIVE' ||
      normalizedType === 'MCQ' ||
      normalizedType === 'CHOICE'
    );
  };

  const handleChoiceClick = (choiceIdx: number) => {
    if (showModal) return;
    setSelectedAnswers((prev) => ({
      ...prev,
      [currentIndex]: choiceIdx,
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
    setShortAnswer('');
    if (currentIndex < questions.length - 1) {
      setCurrentIndex(currentIndex + 1);
    } else {
      // 마지막 문제까지 다 풀었으면 종료 상태로 변경 - QuizEnd 화면으로 전환
      setIsFinished(true);
      if (intervalRef.current) clearInterval(intervalRef.current);
    }
  };

  const isCorrect = () => {
    const answer = selectedAnswers[currentIndex];
    if (answer === undefined) return false;
    const currentQuestion = questions[currentIndex];

    if (isMultipleChoice(currentQuestion)) {
      const choices = getChoiceList(currentQuestion);
      if (typeof currentQuestion.answer === 'string' && !isNaN(Number(currentQuestion.answer))) {
        const correctIndex = Number(currentQuestion.answer) - 1;
        return correctIndex === Number(answer);
      }
      return choices[answer as number] === currentQuestion.answer;
    }
    if (typeof answer === 'string' && typeof currentQuestion.answer === 'string') {
      return answer.toLowerCase() === currentQuestion.answer.toLowerCase();
    }
    return false;
  };

  // 정답 여부 계산 함수 추가
  const calculateCorrectness = (): boolean[] => {
    return questions.map((q, idx) => {
      const userAnswer = selectedAnswers[idx];
      if (userAnswer === undefined) return false;

      if (isMultipleChoice(q)) {
        const choices = getChoiceList(q);
        if (typeof q.answer === 'string' && !isNaN(Number(q.answer))) {
          const correctIndex = Number(q.answer) - 1;
          return correctIndex === Number(userAnswer);
        }
        return choices[userAnswer as number] === q.answer;
      }

      if (typeof userAnswer === 'string' && typeof q.answer === 'string') {
        return userAnswer.trim().toLowerCase() === q.answer.trim().toLowerCase();
      }
      return false;
    });
  };

  const isAnswered = currentIndex in selectedAnswers;
  const openHintModal = () => setShowHintModal(true);
  const closeHintModal = () => setShowHintModal(false);

  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}분 ${s < 10 ? '0' + s : s}초`;
  };

  if (questions.length === 0)
    return <div className="p-6 text-center text-gray-600">퀴즈를 불러오는 중입니다...</div>;

  // 완료시 정답여부 계산 후 QuizEnd에 전달
  if (isFinished) {
    const correctness = calculateCorrectness();

    return (
      <QuizEnd
        questions={questions}
        selectedAnswers={selectedAnswers}
        correctness={correctness}
        elapsedSeconds={elapsedSeconds}
        onBack={() => {
          setIsFinished(false);
          setCurrentIndex(0);
          setSelectedAnswers({});
          setElapsedSeconds(0);
        }}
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
      className="relative flex min-h-screen w-full flex-col items-center"
      style={{ paddingTop: 'var(--navbar-h, 64px)' }}
    >
      <div className="flex w-full max-w-7xl flex-row items-start justify-start gap-10">
        <div className="flex w-[350px] min-w-[330px] max-w-[370px] flex-col gap-6">
          <div className="rounded-xl border border-brand-point-500 bg-gradient-to-br from-brand-point-500/20 to-brand-main-400/10 p-8 shadow-lg">
            <div className="mb-6 flex items-center gap-4">
              <div className="rounded-lg bg-brand-main-500 p-3">
                <svg
                  className="h-6 w-6 text-white"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14"
                  />
                </svg>
              </div>
              <h3 className="text-xl font-bold text-brand-main-500">📊 학습 현황</h3>
            </div>
            <div className="mb-8 flex items-center justify-center">
              <div className="relative h-32 w-32">
                <svg className="h-32 w-32 -rotate-90 transform" viewBox="0 0 100 100">
                  <circle
                    cx="50"
                    cy="50"
                    r="40"
                    stroke="currentColor"
                    strokeWidth="8"
                    fill="transparent"
                    className="text-brand-point-500/40"
                  />
                  <circle
                    cx="50"
                    cy="50"
                    r="40"
                    stroke="currentColor"
                    strokeWidth="8"
                    fill="transparent"
                    strokeDasharray={`${(answeredCount / questions.length) * 251.2} 251.2`}
                    className="text-brand-main-500 transition-all duration-500 ease-out"
                  />
                </svg>
                <div className="absolute inset-0 flex items-center justify-center">
                  <span className="text-xl font-bold text-brand-main-500">
                    {Math.round((answeredCount / questions.length) * 100)}%
                  </span>
                </div>
              </div>
            </div>
            <div className="space-y-4">
              <div className="flex items-center justify-between rounded-lg bg-white/80 p-4 shadow-sm">
                <div className="flex items-center gap-2">
                  <div className="h-2 w-2 rounded-full bg-brand-main-500"></div>
                  <span className="text-base font-medium text-brand-main-500">✅ 완료 문제</span>
                </div>
                <span className="text-base font-bold text-brand-main-500">
                  {answeredCount} / {questions.length}
                </span>
              </div>
              <div className="flex items-center justify-between rounded-lg bg-white/80 p-4 shadow-sm">
                <div className="flex items-center gap-2">
                  <div className="h-2 w-2 rounded-full bg-blue-500"></div>
                  <span className="text-base font-medium text-brand-main-500">⏱️ 학습 시간</span>
                </div>
                <span className="text-base font-bold text-brand-main-500">
                  {formatTime(elapsedSeconds)}
                </span>
              </div>
            </div>
          </div>
        </div>

        {showHintModal &&
          createPortal(
            <div className="fixed inset-0 z-[2000] flex items-center justify-center bg-black bg-opacity-40">
              <div className="max-h-[90vh] max-w-3xl overflow-auto rounded-lg bg-white p-8 shadow-lg">
                <div className="mb-6 rounded border border-brand-point-500 bg-brand-point-500/20 p-4">
                  <div className="mb-2 font-semibold text-brand-main-500">💡 핵심 포인트</div>
                  <ul className="list-disc pl-5 text-sm text-brand-main-500">
                    {article?.summary.split('\n').map((line, i) => (
                      <li key={i}>{line}</li>
                    ))}
                  </ul>
                </div>
                <div className="rounded border border-gray-300 bg-gray-50 p-4">
                  <div className="mb-2 font-semibold text-gray-700">본문</div>
                  <p className="whitespace-pre-line text-sm leading-relaxed text-gray-700">
                    {article?.body}
                  </p>
                </div>
                <button
                  onClick={closeHintModal}
                  className="mt-6 w-full rounded-lg bg-brand-main-500 py-3 font-semibold text-white transition-colors hover:bg-brand-main-400 focus:outline-none focus:ring-2 focus:ring-brand-main-500/50"
                >
                  📖 힌트 닫기
                </button>
              </div>
            </div>,
            document.body,
          )}

        <div className="flex flex-1 flex-col gap-8">
          <div className="rounded-2xl border-2 border-brand-point-500 bg-white p-10 shadow-lg">
            <div className="mb-8 flex items-center justify-between">
              <div className="text-2xl font-bold text-brand-main-500">
                🧩 문제 {currentIndex + 1}
              </div>
              <button
                className="rounded-lg bg-gradient-to-r from-amber-500 to-orange-500 px-6 py-3 text-lg font-semibold text-white transition-all hover:from-amber-600 hover:to-orange-600 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
                onClick={openHintModal}
              >
                💡 힌트 보기
              </button>
            </div>
            <div className="mb-8 text-xl font-bold leading-relaxed">{currentQuestion.question}</div>
            {isMultipleChoice(currentQuestion) ? (
              <div className="flex flex-col gap-4">
                {getChoiceList(currentQuestion).map((choice: string, idx: number) => {
                  const choices = getChoiceList(currentQuestion);
                  const correctAnswerIndex =
                    choices.findIndex((c) => c === currentQuestion.answer) ?? -1;
                  return (
                    <button
                      key={idx}
                      className={`w-full rounded-lg border-2 py-4 text-center text-lg font-semibold transition-all ${
                        isAnswered
                          ? selectedAnswers[currentIndex] === idx
                            ? idx === correctAnswerIndex
                              ? 'border-brand-main-500 bg-brand-main-500/20 text-brand-main-500'
                              : 'border-red-500 bg-red-100 text-red-600'
                            : 'border-gray-300 bg-white text-gray-600'
                          : 'border-brand-point-500 bg-white hover:border-brand-main-500 hover:bg-brand-point-500/10 active:bg-brand-main-500/20'
                      }`}
                      onClick={() => handleChoiceClick(idx)}
                      disabled={showModal || isAnswered}
                    >
                      {choice}
                    </button>
                  );
                })}
              </div>
            ) : (
              <div className="flex flex-col gap-4">
                <input
                  type="text"
                  className="rounded-full border border-brand-point-500 px-4 py-3 text-lg placeholder:text-gray-400 focus:border-brand-main-500 focus:outline-none focus:ring-2 focus:ring-brand-main-500"
                  value={shortAnswer}
                  onChange={(e) => setShortAnswer(e.target.value)}
                  disabled={showModal || isAnswered}
                  placeholder="답안을 입력하세요"
                />
                <button
                  className="rounded-lg bg-brand-main-500 py-3 text-lg font-semibold text-white transition-colors hover:bg-brand-main-400 disabled:opacity-50"
                  onClick={handleShortAnswerSubmit}
                  disabled={showModal || shortAnswer.trim() === '' || isAnswered}
                >
                  제출
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-40">
          <div className="max-w-lg rounded-lg bg-white p-8 shadow-lg">
            <h3
              className={`mb-6 text-2xl font-bold ${isCorrect() ? 'text-brand-main-500' : 'text-red-600'}`}
            >
              {isCorrect() ? '정답입니다! 🎉' : '오답입니다. ❌'}
            </h3>
            <p className="mb-8 whitespace-pre-line text-lg leading-relaxed text-gray-700">
              {currentQuestion.explanation}
            </p>
            <button
              onClick={closeModal}
              className="w-full rounded-lg bg-brand-main-500 px-6 py-3 text-lg font-semibold text-white transition-colors hover:bg-brand-main-400"
            >
              닫기
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
