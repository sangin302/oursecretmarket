import { useEffect, useState } from 'react';
import type { UserSummaryResponse } from '../types/MyUserSummary';
import type { QuizRecordData } from '../types/QuizRecord';
import { fetchUserSummary, fetchQuizRecords } from '../service/api/myApi';
import { format, getDay, parse } from 'date-fns';

type DayCell = { date: string; count: number; inYear: boolean };

/** 월요일(0)~일요일(6) 인덱스로 보정 */
const monFirstIndex = (d: Date) => {
  const w = getDay(d); // 0=일,1=월,...6=토
  return w === 0 ? 6 : w - 1; // 0=월, ... 6=일
};

/** 현재 연도를 월요일 시작~일요일 끝으로 패딩 포함해 반환 */
function getPaddedYearDays(year: number): DayCell[] {
  const jan1 = new Date(year, 0, 1);
  const dec31 = new Date(year, 11, 31);

  const start = new Date(jan1);
  start.setDate(start.getDate() - monFirstIndex(start)); // 직전 월요일로 이동

  const end = new Date(dec31);
  end.setDate(end.getDate() + (6 - monFirstIndex(end))); // 다음 일요일로 이동

  const days: DayCell[] = [];
  const cur = new Date(start);
  while (cur <= end) {
    const ds = format(cur, 'yyyy-MM-dd');
    const inYear = cur >= jan1 && cur <= dec31;
    days.push({ date: ds, inYear, count: 0 });
    cur.setDate(cur.getDate() + 1);
  }
  return days;
}

/** 일자별 풀이수를 맵에 누적 후 DayCell에 반영 (최대 4회로 클램프) */
function createDaysArray(dailySummaries: { solvedAt: string }[]): DayCell[] {
  const year = new Date().getFullYear();
  const padded = getPaddedYearDays(year);

  const dayMap = new Map<string, number>();
  dailySummaries.forEach(({ solvedAt }) => {
    dayMap.set(solvedAt, (dayMap.get(solvedAt) ?? 0) + 1);
  });

  return padded.map((d) => ({
    ...d,
    count: d.inYear ? Math.min(dayMap.get(d.date) ?? 0, 4) : 0,
  }));
}

/** 7일씩 잘라 주(열) 배열로 변환 */
function toWeeklyGrid(days: DayCell[]) {
  const weeks: DayCell[][] = [];
  for (let i = 0; i < days.length; i += 7) {
    weeks.push(days.slice(i, i + 7));
  }
  return weeks;
}

/** 주(열) 배열을 요일(행)으로 전치 */
function toDaysByWeekday(weeks: DayCell[][]) {
  const rows: DayCell[][] = [];
  for (let weekday = 0; weekday < 7; weekday++) {
    rows.push(weeks.map((w) => w[weekday]));
  }
  return rows;
}

/** 월 라벨: 각 주의 첫날이 이전 주와 월이 다르면 라벨 표기 */
function createMonthLabels(weeks: DayCell[][]) {
  const labels: string[] = [];
  let prevMonth = '';
  for (let i = 0; i < weeks.length; i++) {
    const first = weeks[i]?.[0];
    if (!first) {
      labels.push('');
      continue;
    }
    const dt = parse(first.date, 'yyyy-MM-dd', new Date());
    const m = format(dt, 'M');
    if (m !== prevMonth) {
      labels.push(`${m}월`);
      prevMonth = m;
    } else {
      labels.push('');
    }
  }
  return labels;
}

export function MyInfo() {
  const [user, setUser] = useState<UserSummaryResponse['data'] | null>(null);
  const [quizRecords, setQuizRecords] = useState<QuizRecordData | null>(null);
  const [loading, setLoading] = useState(true);
  const [days, setDays] = useState<DayCell[]>([]);

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        const [userRes, quizRes] = await Promise.all([fetchUserSummary(), fetchQuizRecords()]);
        setUser(userRes.data);
        setQuizRecords(quizRes.data);

        if (quizRes.data && quizRes.data.dailySummaries.length > 0) {
          setDays(createDaysArray(quizRes.data.dailySummaries));
        } else {
          // 기록이 없어도 연도 패딩 그리드는 유지 (모두 0회)
          setDays(createDaysArray([]));
        }
      } catch (error) {
        console.error('Failed to load user or quiz data:', error);
      } finally {
        setLoading(false);
      }
    }
    loadData();
  }, []);

  // 색상 스케일: 0~4단계
  const colorScale = [
    'bg-gray-100',
    'bg-green-200',
    'bg-green-400',
    'bg-green-600',
    'bg-green-800',
  ];

  // 격자 데이터
  const weeklyGrid = toWeeklyGrid(days);
  const monthLabels = createMonthLabels(weeklyGrid);
  const daysByWeekday = toDaysByWeekday(weeklyGrid);

  if (loading) return <div>Loading...</div>;
  if (!user) return <div>사용자 정보를 불러올 수 없습니다.</div>;

  return (
    <section className="mx-auto mt-20 grid w-full max-w-7xl grid-cols-3 items-start gap-8">
      {/* 왼쪽 프로필 카드 */}
      <div className="col-span-1 row-span-3 flex h-full max-h-[500px] flex-col overflow-auto rounded-2xl border-2 border-brand-main-500 bg-gradient-to-br from-white to-brand-point-500 p-6 shadow-lg">
        <div className="mb-6 flex items-center justify-center">
          <div className="mr-6 flex h-24 w-24 items-center justify-center rounded-full border-4 border-brand-main-500 bg-white shadow-lg">
            <img
              src={user.imageUrl}
              alt="avatar"
              className="h-full w-full rounded-full object-cover"
            />
          </div>

          <div className="text-md flex flex-col justify-between gap-2 text-gray-700">
            <div className="flex items-center gap-2">
              <span className="bg-brand-main-100 rounded-full px-2 py-1 text-xs font-medium text-brand-main-700">
                학교
              </span>
              <span className="font-semibold text-gray-800">{user.schoolName}</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="bg-brand-point-100 text-brand-point-700 rounded-full px-2 py-1 text-xs font-medium">
                닉네임
              </span>
              <span className="font-semibold text-gray-800">{user.nickname}</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="rounded-full bg-emerald-100 px-2 py-1 text-xs font-medium text-emerald-700">
                학년/반
              </span>
              <span className="font-semibold text-gray-800">
                {user.grade}학년 {user.className}반
              </span>
            </div>
          </div>
        </div>

        <div className="mb-6 text-center">
          <h3 className="from-brand-main-600 to-brand-point-600 bg-gradient-to-r bg-clip-text text-2xl font-bold text-gray-800 text-transparent">
            {user.name}
          </h3>
        </div>

        {/* 퀴즈 기록 */}
        <div className="border-brand-point-200 to-brand-point-50 mb-6 flex w-full flex-col items-start rounded-xl border-2 bg-gradient-to-br from-white p-4 shadow-md">
          <div className="mb-3 flex items-center gap-2">
            <span className="text-lg">📊</span>
            <h4 className="text-brand-main-600 text-lg font-bold">퀴즈 기록</h4>
          </div>
          <div className="flex max-h-40 w-full flex-col gap-2 overflow-y-auto">
            {quizRecords && quizRecords.dailySummaries.length > 0 ? (
              quizRecords.dailySummaries.map((record) => (
                <div
                  key={record.solvedAt}
                  className="flex justify-between rounded-lg bg-white/80 px-3 py-2 text-sm font-medium shadow-sm transition-colors hover:bg-white"
                >
                  <span className="text-gray-600">{record.solvedAt}</span>
                  <span className="text-brand-main-600 font-bold">{record.totalScore}점</span>
                </div>
              ))
            ) : (
              <div className="py-4 text-center text-gray-500">퀴즈 기록이 없습니다.</div>
            )}
          </div>
        </div>
      </div>

      {/* 나의 곡식창고 */}
      <div className="flex min-h-[180px] flex-col items-center justify-center rounded-2xl border-2 border-amber-200 bg-gradient-to-br from-white to-yellow-100 p-6 shadow-lg">
        <div className="mb-4 flex items-center gap-3">
          <span className="text-lg">🌾</span>
          <h2 className="bg-gradient-to-r from-amber-600 to-yellow-600 bg-clip-text text-xl font-bold text-transparent">
            나의 곡식창고
          </h2>
        </div>
        <div className="mb-2 bg-gradient-to-r from-amber-600 to-yellow-600 bg-clip-text text-4xl font-bold tracking-wider text-transparent">
          {user.ssal.toLocaleString()}{' '}
          <span className="text-2xl font-normal text-amber-700">쌀</span>
        </div>
        <div className="rounded-full bg-amber-100 px-3 py-1 text-center text-sm text-amber-700">
          누적 쌀: <span className="font-bold">{user.accumulatedSsal.toLocaleString()} 쌀</span>
        </div>
      </div>

      {/* 내가 낸 세금 */}
      <div className="flex min-h-[180px] flex-col items-center justify-center rounded-2xl border-2 border-red-200 bg-gradient-to-br from-white to-pink-100 p-6 shadow-lg">
        <div className="mb-4 flex items-center gap-3">
          <span className="text-lg">💸</span>
          <h2 className="bg-gradient-to-r from-red-600 to-pink-600 bg-clip-text text-xl font-bold text-transparent">
            내가 낸 세금
          </h2>
        </div>
        <div className="mb-2 bg-gradient-to-r from-red-600 to-pink-600 bg-clip-text text-4xl font-bold tracking-wider text-transparent">
          {user.accumulatedTax.toLocaleString()}{' '}
          <span className="text-2xl font-normal text-red-700">쌀</span>
        </div>
      </div>

      {/* 오른쪽 아래 학습일 달력 (스트릭) */}
      <div className="col-span-2 row-span-2 flex min-h-[180px] flex-col rounded-xl border-2 border-brand-main-500 bg-white p-6 shadow">
        <div className="mb-5 text-lg font-bold text-green-600">학습일 달력</div>

        {/* 월 라벨 (주별) */}
        <div className="mb-2 overflow-x-auto">
          <div className="flex text-[10px] text-gray-500">
            {monthLabels.map((m, i) => (
              <span key={i} className="mr-0.5 block w-3 text-center">
                {m}
              </span>
            ))}
          </div>
        </div>

        {/* 스트릭 그리드: 가로 스크롤 허용(벗어나지 않도록) */}
        <div className="overflow-x-auto">
          <div className="mx-auto flex">
            <div className="flex flex-col gap-0.5">
              {daysByWeekday.map((row, rIdx) => (
                <div key={rIdx} className="flex">
                  {row.map((cell, cIdx) => {
                    const level = Math.max(0, Math.min(cell.count, 4)); // 0~4
                    const isPad = !cell.inYear;
                    const color = isPad
                      ? 'bg-transparent border-transparent'
                      : `${colorScale[level]} border`;
                    const border = isPad
                      ? ''
                      : level === 0
                        ? 'border-gray-200'
                        : 'border-green-200';
                    return (
                      <div
                        key={`${rIdx}-${cIdx}`}
                        className={`mr-0.5 h-3 w-3 rounded-sm ${color} ${border}`}
                        title={isPad ? '' : `${cell.date} 학습 횟수: ${cell.count}회`}
                        aria-hidden={isPad}
                      />
                    );
                  })}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
