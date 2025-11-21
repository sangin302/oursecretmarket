import React, { useState, useEffect, useRef } from 'react';
import { createPortal } from 'react-dom';
import { QuizEnd } from './QuizEnd';
import { fetchDailyQuizzes } from '../services/api/quizApi';
import type { ApiQuiz as RawQuiz, News, ApiQuiz } from '../types/QuizQuestion';

interface QuizSolveProps {
  onBack: () => void;
}

/* ----------------------------- Markdown utils ----------------------------- */
/** 매우 간단한 XSS 방어용 escape */
function escapeHtml(s: string) {
  return s
    .replaceAll(/&/g, '&amp;')
    .replaceAll(/</g, '&lt;')
    .replaceAll(/>/g, '&gt;')
    .replaceAll(/"/g, '&quot;')
    .replaceAll(/'/g, '&#39;');
}

/** 간단 Markdown → HTML (제목/목록/링크/볼드/이탤릭/코드/줄바꿈) */
function markdownToHtml(md: string): string {
  if (!md) return '';

  // 통일
  let source = md.replace(/\r\n/g, '\n');

  // 1) 코드블록( ``` ... ``` )을 플레이스홀더로 보관
  const codeBlocks: string[] = [];
  source = source.replace(/```([\s\S]*?)```/g, (_, code) => {
    const idx = codeBlocks.length;
    codeBlocks.push(
      `<pre class="rounded-md bg-gray-100 p-3 overflow-auto"><code>${escapeHtml(code.trim())}</code></pre>`,
    );
    return `__CODEBLOCK_${idx}__`;
  });

  // 2) 나머지 전체 escape
  source = escapeHtml(source);

  // 3) 인라인 코드 `code`
  source = source.replace(
    /`([^`]+?)`/g,
    (_, code) => `<code class="rounded bg-gray-100 px-1">${code}</code>`,
  );

  // 4) 링크 [text](https://...)
  source = source.replace(/\[([^\]]+?)\]\((https?:\/\/[^\s)]+)\)/g, (_m, text, url) => {
    const t = text; // 이미 escape됨
    const u = url; // 이미 escape됨
    return `<a href="${u}" target="_blank" rel="noopener noreferrer" class="underline text-blue-600">${t}</a>`;
  });

  // 5) 굵게 **bold** (노션 스타일의 강조 색상)
  source = source.replace(/\*\*(.+?)\*\*/g, '<strong class="font-bold text-gray-900">$1</strong>');
  // 6) 기울임 *italic* (겹별표 제외 대충 처리)
  source = source.replace(
    /(^|[^*])\*([^*\n]+?)\*(?!\*)/g,
    '$1<em class="italic text-gray-700">$2</em>',
  );

  // 7) 라인 단위 구조: 제목/목록/문단
  const lines = source.split('\n');

  const htmlParts: string[] = [];
  let listBuffer: string[] = [];
  let paraBuffer: string[] = [];

  const flushList = () => {
    if (listBuffer.length > 0) {
      htmlParts.push(
        `<ul class="list-disc pl-6 my-3 space-y-1.5">${listBuffer.map((li) => `<li class="leading-relaxed">${li}</li>`).join('')}</ul>`,
      );
      listBuffer = [];
    }
  };
  const flushPara = () => {
    if (paraBuffer.length > 0) {
      const paragraph = paraBuffer.join('<br/>');
      htmlParts.push(`<p class="my-3 leading-[1.7] text-gray-800">${paragraph}</p>`);
      paraBuffer = [];
    }
  };

  for (const raw of lines) {
    const line = raw.trimEnd(); // 좌측 공백은 유지

    // 빈 줄 => 문단/목록 종료
    if (line.trim() === '') {
      flushList();
      flushPara();
      continue;
    }

    // 제목
    const h = line.match(/^(#{1,6})\s+(.*)$/);
    if (h) {
      flushList();
      flushPara();
      const level = h[1].length;
      const text = h[2];
      const headingClasses = [
        'text-3xl font-bold my-5 text-gray-900', // h1
        'text-2xl font-bold my-4 text-gray-900', // h2
        'text-xl font-bold my-3 text-gray-900', // h3
        'text-lg font-bold my-3 text-gray-800', // h4
        'text-base font-bold my-2 text-gray-800', // h5
        'text-sm font-bold my-2 text-gray-800', // h6
      ];
      htmlParts.push(`<h${level} class="${headingClasses[level - 1]}">${text}</h${level}>`);
      continue;
    }

    // 목록 (- ) 또는 (* )
    const ul = line.match(/^[-*]\s+(.*)$/);
    if (ul) {
      flushPara();
      listBuffer.push(ul[1]);
      continue;
    }

    // 일반 문단 -> buffer
    paraBuffer.push(line);
  }
  // 마무리 flush
  flushList();
  flushPara();

  // 8) 코드블록 복원
  let html = htmlParts.join('\n');
  html = html.replace(/__CODEBLOCK_(\d+)__/g, (_, n) => codeBlocks[Number(n)] ?? '');

  return html;
}

/** Markdown 뷰 */
const MarkdownView: React.FC<{ text?: string; className?: string }> = ({ text, className }) => {
  const html = markdownToHtml(text ?? '');
  return <div className={className} dangerouslySetInnerHTML={{ __html: html }} />;
};
/* ------------------------------------------------------------------------- */

export const QuizSolve: React.FC<QuizSolveProps> = () => {
  const [questions, setQuestions] = useState<RawQuiz[]>([]);
  const [currentIndex, setCurrentIndex] = useState(7); // 8번 문제부터 시작 (0-based index)
  const [shortAnswer, setShortAnswer] = useState('');
  const [selectedAnswers, setSelectedAnswers] = useState<{ [key: number]: number | string }>({
    0: 3, // 1번 문제 답: 4 (0-based index로 3)
    1: 0, // 2번 문제 답: 1 (0-based index로 0)
    2: 1, // 3번 문제 답: 2 (0-based index로 1)
    3: 0, // 4번 문제 답: 1 (0-based index로 0)
    4: 2, // 5번 문제 답: 3 (0-based index로 2)
    5: 3, // 6번 문제 답: 4 (0-based index로 3)
    6: 0, // 7번 문제 답: 1 (0-based index로 0)
  });
  const [showModal, setShowModal] = useState(false); // 정답/오답 모달
  const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const [article, setArticle] = useState<News | null>(null);
  const [showHintModal, setShowHintModal] = useState(false); // 힌트 모달
  const [isFinished, setIsFinished] = useState(false);
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const currentQuestion = questions[currentIndex];

  const getChoiceList = (quiz: RawQuiz): string[] => {
    const src =
      (quiz as unknown as { choices?: string[] | string | null }).choices ?? quiz.choiceList;
    if (Array.isArray(src)) return src.filter((v): v is string => !!v && v.length > 0);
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
        const arr: RawQuiz[] = data?.data?.quizzes ?? [];
        // quizId 기준으로 내림차순 정렬
        const sortedArr = arr.sort((a, b) => {
          const idA = a.quizId ?? 0;
          const idB = b.quizId ?? 0;
          return Number(idB) - Number(idA);
        });
        setQuestions(sortedArr);
        if (sortedArr.length > 0) setArticle(sortedArr[0].news ?? null);
      })
      .catch((error) => {
        console.error('퀴즈 불러오기 실패:', error);
      });
  }, []);

  useEffect(() => {
    if (questions.length > 0) setArticle(questions[currentIndex].news ?? null);
  }, [questions, currentIndex]);

  useEffect(() => {
    intervalRef.current = setInterval(() => {
      setElapsedSeconds((prev) => prev + 1);
    }, 1000);
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
    };
  }, []);

  // Esc로 모달 닫기
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (showHintModal) setShowHintModal(false);
        else if (showModal) closeModal();
      }
    };
    if (showHintModal || showModal) {
      window.addEventListener('keydown', onKeyDown);
    }
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [showHintModal, showModal]);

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
    setSelectedAnswers((prev) => ({ ...prev, [currentIndex]: choiceIdx }));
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
      setCurrentIndex((idx) => idx + 1);
    } else {
      setIsFinished(true);
      if (intervalRef.current) clearInterval(intervalRef.current);
    }
  };

  const isCorrect = () => {
    const answer = selectedAnswers[currentIndex];
    if (answer === undefined) return false;
    const q = questions[currentIndex];

    if (isMultipleChoice(q)) {
      const choices = getChoiceList(q);
      if (typeof q.answer === 'string' && !isNaN(Number(q.answer))) {
        const correctIndex = Number(q.answer) - 1;
        return correctIndex === Number(answer);
      }
      return choices[answer as number] === q.answer;
    }
    if (typeof answer === 'string' && typeof q.answer === 'string') {
      return answer.toLowerCase() === q.answer.toLowerCase();
    }
    return false;
  };

  const calculateCorrectness = (): boolean[] =>
    questions.map((q, idx) => {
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
          setCurrentIndex(7);
          setSelectedAnswers({
            0: 3,
            1: 0,
            2: 1,
            3: 0,
            4: 2,
            5: 3,
            6: 0,
          });
          setElapsedSeconds(0);
        }}
        onRetry={() => {
          setIsFinished(false);
          setCurrentIndex(7);
          setSelectedAnswers({
            0: 3,
            1: 0,
            2: 1,
            3: 0,
            4: 2,
            5: 3,
            6: 0,
          });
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
        {/* 좌측 진행 현황 */}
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

        {/* 힌트 모달 */}
        {showHintModal &&
          createPortal(
            <div
              className="fixed inset-0 z-[2000] flex items-center justify-center bg-black/40"
              onClick={closeHintModal}
              aria-modal
              role="dialog"
            >
              <div
                className="relative max-h-[90vh] max-w-3xl overflow-auto rounded-lg bg-white p-8 shadow-lg"
                onClick={(e) => e.stopPropagation()}
              >
                {/* 닫기 X 버튼 (모달 내부 기준 고정) */}
                <button
                  onClick={closeHintModal}
                  className="absolute right-3 top-3 z-10 grid h-10 w-10 place-items-center rounded-full border border-gray-300 bg-white/90 text-gray-600 shadow backdrop-blur transition hover:bg-white"
                  aria-label="힌트 닫기"
                >
                  <svg
                    viewBox="0 0 24 24"
                    className="h-5 w-5"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                    <line x1="6" y1="6" x2="18" y2="18"></line>
                  </svg>
                </button>

                {/* 본문 */}
                <div className="mb-6 rounded-lg border border-gray-300 bg-white p-6 shadow-sm">
                  <div className="mb-4 border-b border-gray-200 pb-2 text-xl font-bold text-gray-900">
                    📄 본문
                  </div>
                  <MarkdownView text={article?.body ?? ''} className="prose prose-lg max-w-none" />
                </div>

                {/* 요약 */}
                <div className="rounded-lg border-2 border-brand-point-500 bg-gradient-to-br from-brand-point-500/10 to-brand-main-400/5 p-6 shadow-sm">
                  <div className="mb-3 flex items-center gap-2 border-b border-brand-point-500/30 pb-2 text-lg font-bold text-brand-main-500">
                    <span className="text-2xl">💡</span>
                    <span>AI가 뽑은 핵심 포인트</span>
                  </div>
                  {article?.summary ? (
                    <MarkdownView
                      text={article.summary}
                      className="prose prose-base max-w-none text-brand-main-500"
                    />
                  ) : (
                    <div className="text-base text-brand-main-500 opacity-70">요약이 없습니다.</div>
                  )}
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

        {/* 우측 문제 패널 */}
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
                    typeof currentQuestion.answer === 'string' &&
                    !isNaN(Number(currentQuestion.answer))
                      ? Number(currentQuestion.answer) - 1
                      : choices.findIndex((c) => c === currentQuestion.answer);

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

      {/* 정답/오답 모달 */}
      {showModal &&
        createPortal(
          <div
            className="fixed inset-0 z-[2000] flex items-center justify-center bg-black/40"
            role="dialog"
            aria-modal
            onClick={closeModal}
          >
            <div
              className="relative max-h-[90vh] max-w-3xl overflow-auto rounded-lg bg-white p-8 shadow-lg"
              onClick={(e) => e.stopPropagation()}
            >
              {/* 닫기 X 버튼 (우상단) */}
              <button
                onClick={closeModal}
                className="absolute right-3 top-3 grid h-8 w-8 place-items-center rounded-full border border-gray-300 text-gray-500 transition hover:bg-gray-100"
                aria-label="닫기"
              >
                <svg
                  viewBox="0 0 24 24"
                  className="h-5 w-5"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                >
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
              <h3
                className={`mb-6 text-2xl font-bold ${
                  isCorrect() ? 'text-brand-main-500' : 'text-red-600'
                }`}
              >
                {isCorrect() ? '정답입니다! 🎉' : '오답입니다. ❌'}
              </h3>

              {/* 해설을 Markdown으로 렌더링 */}
              <div className="mb-6 rounded-lg bg-gray-50 p-6">
                <MarkdownView
                  text={currentQuestion.explanation ?? ''}
                  className="prose prose-base max-w-none"
                />
              </div>

              <button
                onClick={closeModal}
                className="w-full rounded-lg bg-brand-main-500 px-6 py-3 text-lg font-semibold text-white transition-colors hover:bg-brand-main-400"
              >
                닫기
              </button>
            </div>
          </div>,
          document.body,
        )}
    </div>
  );
};
