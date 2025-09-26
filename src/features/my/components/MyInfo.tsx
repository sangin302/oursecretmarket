import { useEffect, useState } from 'react';
import type { UserSummaryResponse } from '../types/MyUserSummary';
import type { QuizRecordData } from '../types/QuizRecord';
import { fetchUserSummary, fetchQuizRecords } from '../service/api/myApi';
import { parseISO, format, getDay } from 'date-fns';

function createDaysArray(dailySummaries: { solvedAt: string }[]) {
  const yearDays = getYearDays();
  const dayMap = new Map<string, number>();
  dailySummaries.forEach(({ solvedAt }) => {
    dayMap.set(solvedAt, (dayMap.get(solvedAt) ?? 0) + 1);
  });

  return yearDays.map((date) => ({
    date,
    count: Math.min(dayMap.get(date) ?? 0, 4),
  }));
}

function getYearDays() {
  const start = new Date(new Date().getFullYear(), 0, 1);
  return Array.from({ length: 365 }, (_, i) =>
    format(new Date(start.getFullYear(), 0, 1 + i), 'yyyy-MM-dd'),
  );
}

export function MyInfo() {
  const [user, setUser] = useState<UserSummaryResponse['data'] | null>(null);
  const [quizRecords, setQuizRecords] = useState<QuizRecordData | null>(null);
  const [loading, setLoading] = useState(true);
  const [days, setDays] = useState<{ date: string; count: number }[]>([]);

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        const [userRes, quizRes] = await Promise.all([fetchUserSummary(), fetchQuizRecords()]);
        console.log('userRes:', userRes);
        console.log('quizRes:', quizRes);
        setUser(userRes.data);
        setQuizRecords(quizRes.data);

        if (quizRes.data && quizRes.data.dailySummaries.length > 0) {
          const daysArr = createDaysArray(quizRes.data.dailySummaries);
          console.log('createDaysArray returns:', daysArr);
          setDays(daysArr);
          setDays(createDaysArray(quizRes.data.dailySummaries));
        } else {
          setDays([]);
        }
      } catch (error) {
        console.error('Failed to load user or quiz data:', error);
      } finally {
        setLoading(false);
      }
    }
    loadData();
  }, []);

  const weekdays = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  const months = [
    'Jan',
    'Feb',
    'Mar',
    'Apr',
    'May',
    'Jun',
    'Jul',
    'Aug',
    'Sep',
    'Oct',
    'Nov',
    'Dec',
  ];
  const colors = ['bg-gray-100'];
  const activeColors = ['bg-green-200', 'bg-green-400', 'bg-green-600'];

  const getWeekdayIndex = (date: string): number => {
    const d = parseISO(date);
    const day = getDay(d); // 일:0, 월:1 ...
    // 월~일 인덱스 조정: 월=0 ... 일=6
    return day === 0 ? 6 : day - 1;
  };

  const daysByWeekday = weekdays.map((_, idx) =>
    days.filter((day) => getWeekdayIndex(day.date) === idx),
  );

  if (loading) return <div>Loading...</div>;

  if (!user) return <div>사용자 정보를 불러올 수 없습니다.</div>;

  return (
    <section className="mx-auto mt-20 grid w-full max-w-7xl grid-cols-3 items-start gap-8">
      {/* 왼쪽 프로필 카드 */}
      <div className="col-span-1 row-span-3 flex h-full max-h-[500px] flex-col overflow-auto rounded-xl border-2 border-green-400 bg-white p-6 shadow">
        <div className="mb-3 flex items-center gap-2 text-lg font-bold">
          <span role="img" aria-label="profile">
            ⏱️
          </span>{' '}
          내 프로필
        </div>
        <div className="mb-4 flex items-center justify-center">
          <div className="mr-6 flex h-20 w-20 items-center justify-center rounded-full border-2 border-gray-300 bg-gray-100">
            <img
              src={user.imageUrl}
              alt="avatar"
              className="h-full w-full rounded-full object-cover"
            />
          </div>

          <div className="text-md flex flex-col justify-between gap-1 text-gray-700">
            <div>
              <span className="font-bold">학교:</span> {user.schoolName}
            </div>
            <div>
              <span className="font-bold">닉네임:</span> {user.nickname}
            </div>
            <div>
              <span className="font-bold">학년/반:</span> {user.grade}학년 {user.className}반
            </div>
          </div>
        </div>
        <div className="mb-5 mt-2 text-center text-2xl font-bold">{user.name}</div>

        {/* 퀴즈 기록 */}
        <div className="mt-0 flex w-full flex-col items-start rounded-xl border-2 bg-white p-3">
          <div className="mb-2 text-lg font-bold text-gray-600">📊 퀴즈 기록</div>
          <div className="flex w-full flex-col gap-2">
            {quizRecords && quizRecords.dailySummaries.length > 0 ? (
              quizRecords.dailySummaries.map((record) => (
                <div
                  key={record.solvedAt}
                  className="text-md flex justify-between rounded py-2 font-semibold"
                >
                  <span>{record.solvedAt}</span>
                  <span>{record.totalScore}점</span>
                </div>
              ))
            ) : (
              <div>퀴즈 기록이 없습니다.</div>
            )}
          </div>
        </div>
      </div>

      {/* 나의 곡식창고 */}
      <div className="flex min-h-[160px] flex-col items-center justify-center rounded-xl border-2 border-green-400 bg-white p-6 shadow">
        <div className="mb-2 flex items-center gap-2 text-lg font-bold">
          <span role="img" aria-label="mile">
            🍚
          </span>{' '}
          나의 곡식창고
        </div>
        <div className="mb-1 text-3xl font-bold tracking-wider">
          {user.ssal.toLocaleString()} <span className="font-normal">쌀</span>
        </div>
        <div className="text-center text-sm text-gray-500">
          누적 쌀 :{' '}
          <span className="tracking-wide">{user.accumulatedSsal.toLocaleString()} 쌀</span>
        </div>
      </div>

      {/* 내가 낸 세금 */}
      <div className="flex min-h-[160px] flex-col items-center justify-center rounded-xl border-2 border-green-400 bg-white p-6 shadow">
        <div className="mb-2 flex items-center gap-2 text-lg font-bold">
          <span role="img" aria-label="mile">
            🍚
          </span>{' '}
          내가 낸 세금
        </div>
        <div className="mb-1 text-3xl font-bold tracking-wider">
          {user.accumulatedTax.toLocaleString()} <span className="font-normal">쌀</span>
        </div>
      </div>

      {/* 오른쪽 아래 학습일 스트릭 */}
      <div className="col-span-2 row-span-2 flex min-h-[180px] flex-col rounded-xl border-2 border-green-400 bg-white p-6 shadow">
        <div className="mb-5 text-lg font-bold text-green-600">학습일</div>
        <div className="mb-5 flex justify-between text-xs text-gray-500">
          {months.map((month) => (
            <span key={month} className="w-8 text-center">
              {month}
            </span>
          ))}
        </div>
        <div className="mx-auto flex">
          <div className="flex flex-col gap-0.5">
            {daysByWeekday.map((dayArr, rowIdx) => (
              <div key={rowIdx} className="flex">
                {dayArr.map((day, idx) => {
                  const colorClass =
                    day.count >= 1
                      ? activeColors[Math.floor(Math.random() * activeColors.length)]
                      : colors[0]; // 0회인 경우 회색
                  return (
                    <div
                      key={idx}
                      className={`mr-0.5 h-3 w-3 rounded border border-gray-200 ${colorClass}`}
                      title={`${day.date} 횟수: ${day.count}`}
                    />
                  );
                })}
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
