// src/features/news/components/CalendarSidebarAgenda.tsx
import { useEffect, useMemo, useState } from 'react';

/** ===== Helpers ===== */
const WD_KO = ['일', '월', '화', '수', '목', '금', '토'];
const MONTH_LABEL = [
  '1월',
  '2월',
  '3월',
  '4월',
  '5월',
  '6월',
  '7월',
  '8월',
  '9월',
  '10월',
  '11월',
  '12월',
];

const pad2 = (n: number) => String(n).padStart(2, '0');
const toISODate = (d: Date) => `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
const sameDay = (a?: Date | null, b?: Date | null) =>
  !!a &&
  !!b &&
  a.getFullYear() === b.getFullYear() &&
  a.getMonth() === b.getMonth() &&
  a.getDate() === b.getDate();

const addMonths = (d: Date, n: number) => {
  const r = new Date(d);
  r.setMonth(r.getMonth() + n);
  return r;
};
const startOfMonth = (d: Date) => new Date(d.getFullYear(), d.getMonth(), 1);
const endOfMonth = (d: Date) => new Date(d.getFullYear(), d.getMonth() + 1, 0);
const daysInMonth = (d: Date) => endOfMonth(d).getDate();

function rotate<T>(arr: T[], n: number) {
  const k = ((n % arr.length) + arr.length) % arr.length;
  return [...arr.slice(k), ...arr.slice(0, k)];
}

function monthMatrix(monthDate: Date, weekStartsOn: 0 | 1 = 0) {
  const start = startOfMonth(monthDate);
  const total = daysInMonth(monthDate);
  const firstDow = (start.getDay() - weekStartsOn + 7) % 7;
  const cells: (Date | null)[] = [];
  for (let i = 0; i < firstDow; i++) cells.push(null);
  for (let d = 1; d <= total; d++)
    cells.push(new Date(monthDate.getFullYear(), monthDate.getMonth(), d));
  while (cells.length % 7 !== 0) cells.push(null);
  return cells;
}

const isoToDate = (iso?: string) => (iso ? new Date(iso + 'T00:00:00') : undefined);
const isBetween = (d: Date, s?: Date, e?: Date) => !!s && !!e && d >= s && d <= e;

// 뉴스 조회 가능한 날짜 범위 상수
const MIN_NEWS_DATE = new Date('2025-09-17T00:00:00');
const MAX_NEWS_DATE = new Date(); // 오늘 날짜

const isDateSelectable = (date: Date) => {
  return date >= MIN_NEWS_DATE && date <= MAX_NEWS_DATE;
};

/** ===== Types ===== */
export type EventsByDate = Record<string, number>;
export interface PostItem {
  id: string;
  title: string;
  excerpt?: string;
  href?: string;
}
export interface CalendarSidebarAgendaProps {
  className?: string;
  initialMonth?: Date;
  /** 기존 단일 선택과 호환 유지 (미사용 가능) */
  initialSelectedDate?: Date;
  /** 날짜별 이벤트/게시글 개수 표시용 (뱃지) */
  eventsByDate?: EventsByDate;
  /** 주 시작 요일 (0=일요일, 1=월요일) */
  weekStartsOn?: 0 | 1;

  /** 추가: 제어형 범위 입력(ISO, YYYY-MM-DD) */
  startDateISO?: string;
  endDateISO?: string;
  calendarSize?: 'sm' | 'md' | 'lg';
  /** 추가: 범위 변경 콜백 */
  onRangeChange?: (startISO: string, endISO: string, start: Date, end: Date) => void;

  /** 추가: 단일 날짜 변경 콜백 (하위 호환) */
  onDateChange?: (iso: string, date: Date) => void;
}

/** ===== UI Subcomponents ===== */
function MonthHeader({
  monthDate,
  onPrev,
  onNext,
  onMonthYearChange,
  compact = false,
}: {
  monthDate: Date;
  onPrev: () => void;
  onNext: () => void;
  onMonthYearChange: (year: number, month: number) => void;
  compact?: boolean;
}) {
  const y = monthDate.getFullYear();
  const m = monthDate.getMonth();
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const currentYear = new Date().getFullYear();
  const yearOptions = Array.from({ length: 21 }, (_, i) => currentYear - 10 + i);

  // 이전/다음 달 이동 가능 여부 확인
  const prevMonth = new Date(y, m - 1, 1);
  const nextMonth = new Date(y, m + 1, 1);
  const canGoPrev = prevMonth >= new Date(MIN_NEWS_DATE.getFullYear(), MIN_NEWS_DATE.getMonth(), 1);
  const canGoNext = nextMonth <= new Date(MAX_NEWS_DATE.getFullYear(), MAX_NEWS_DATE.getMonth(), 1);

  const handleYearMonthSelect = (selectedYear: number, selectedMonth: number) => {
    // 선택하려는 월이 유효한 범위인지 확인
    const selectedDate = new Date(selectedYear, selectedMonth, 1);
    const minMonth = new Date(MIN_NEWS_DATE.getFullYear(), MIN_NEWS_DATE.getMonth(), 1);
    const maxMonth = new Date(MAX_NEWS_DATE.getFullYear(), MAX_NEWS_DATE.getMonth(), 1);

    if (selectedDate >= minMonth && selectedDate <= maxMonth) {
      onMonthYearChange(selectedYear, selectedMonth);
    }
    setIsDropdownOpen(false);
  };

  // 월별 선택 가능 여부 확인
  const isMonthSelectable = (year: number, month: number) => {
    const targetDate = new Date(year, month, 1);
    const minMonth = new Date(MIN_NEWS_DATE.getFullYear(), MIN_NEWS_DATE.getMonth(), 1);
    const maxMonth = new Date(MAX_NEWS_DATE.getFullYear(), MAX_NEWS_DATE.getMonth(), 1);
    return targetDate >= minMonth && targetDate <= maxMonth;
  };

  return (
    <div className="relative flex items-center justify-between">
      {/* Prev: SVG로 변경 */}
      <button
        onClick={canGoPrev ? onPrev : undefined}
        type="button"
        aria-label="이전 달"
        disabled={!canGoPrev}
        className={`rounded-md p-1.5 focus:outline-none focus:ring-2 focus:ring-emerald-500 ${
          canGoPrev
            ? 'text-gray-600 hover:bg-gray-100'
            : 'text-gray-300 cursor-not-allowed'
        }`}
      >
        <svg className="h-5 w-5 md:h-6 md:w-6" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path
            d="M15 19l-7-7 7-7"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </button>

      {/* 중앙: 월/년 버튼 */}
      <div className="relative">
        <button
          onClick={() => setIsDropdownOpen(!isDropdownOpen)}
          className={`${compact ? 'text-sm font-bold' : 'text-lg font-bold'} rounded-md px-3 py-1.5 text-gray-900 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-emerald-500`}
        >
          {y}년 {MONTH_LABEL[m]} ▼
        </button>

        {/* ⬇️ 더 큰 드롭다운 */}
        {isDropdownOpen && (
          <div className="absolute left-1/2 top-full z-[100] mt-2 -translate-x-1/2">
            <div className="w-[280px] max-w-[90vw] rounded-xl border bg-white/95 p-4 shadow-2xl backdrop-blur supports-[backdrop-filter]:bg-white/80">
              <div className="mb-4 text-center text-base font-semibold text-gray-800">
                년/월 선택
              </div>

              {/* 년도 */}
              <div className="mb-4">
                <label className="mb-1 block text-xs font-medium text-gray-600">년도</label>
                <select
                  value={y}
                  onChange={(e) => handleYearMonthSelect(Number(e.target.value), m)}
                  className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-emerald-500 focus:outline-none focus:ring-1 focus:ring-emerald-500"
                >
                  {yearOptions.map((year) => (
                    <option key={year} value={year}>
                      {year}년
                    </option>
                  ))}
                </select>
              </div>

              {/* 월 */}
              <div className="mb-4">
                <label className="mb-1 block text-xs font-medium text-gray-600">월</label>
                <select
                  value={m}
                  onChange={(e) => handleYearMonthSelect(y, Number(e.target.value))}
                  className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-emerald-500 focus:outline-none focus:ring-1 focus:ring-emerald-500"
                >
                  {MONTH_LABEL.map((monthLabel, index) => (
                    <option key={index} value={index}>
                      {monthLabel}
                    </option>
                  ))}
                </select>
              </div>

              {/* 빠른 선택: 4열로 확대 */}
              <div className="mb-4">
                <div className="mb-2 text-xs font-medium text-gray-600">빠른 선택</div>
                <div className="grid grid-cols-4 gap-2">
                  {MONTH_LABEL.map((monthLabel, index) => {
                    const selectable = isMonthSelectable(y, index);
                    return (
                      <button
                        key={index}
                        onClick={() => selectable && handleYearMonthSelect(y, index)}
                        disabled={!selectable}
                        className={`rounded px-2 py-1.5 text-xs transition-colors ${
                          index === m
                            ? 'bg-emerald-500 text-white'
                            : selectable
                              ? 'bg-gray-100 text-gray-700 hover:bg-emerald-100'
                              : 'bg-gray-50 text-gray-400 cursor-not-allowed'
                        }`}
                      >
                        {monthLabel}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* 오늘 / 닫기 */}
              <div className="flex justify-center gap-2">
                <button
                  onClick={() => {
                    const today = new Date();
                    handleYearMonthSelect(today.getFullYear(), today.getMonth());
                  }}
                  className="rounded bg-emerald-500 px-4 py-1.5 text-xs text-white hover:bg-emerald-600"
                >
                  오늘로
                </button>
                <button
                  onClick={() => setIsDropdownOpen(false)}
                  className="rounded bg-gray-200 px-4 py-1.5 text-xs text-gray-700 hover:bg-gray-300"
                >
                  닫기
                </button>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Next: SVG로 변경 */}
      <button
        onClick={canGoNext ? onNext : undefined}
        type="button"
        aria-label="다음 달"
        disabled={!canGoNext}
        className={`rounded-md p-1.5 focus:outline-none focus:ring-2 focus:ring-emerald-500 ${
          canGoNext
            ? 'text-gray-600 hover:bg-gray-100'
            : 'text-gray-300 cursor-not-allowed'
        }`}
      >
        <svg className="h-5 w-5 md:h-6 md:w-6" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path
            d="M9 5l7 7-7 7"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </button>

      {isDropdownOpen && (
        <div className="fixed inset-0 z-[99]" onClick={() => setIsDropdownOpen(false)} />
      )}
    </div>
  );
}

function WeekdaysHeader({ compact = false, labels }: { compact?: boolean; labels: string[] }) {
  return (
    <div
      className={
        compact
          ? 'grid grid-cols-7 gap-0.5 text-center text-[10px] text-gray-500'
          : 'grid grid-cols-7 gap-1 text-center text-xs text-gray-500'
      }
    >
      {labels.map((d) => (
        <div key={d} className="py-1">
          {d}
        </div>
      ))}
    </div>
  );
}

function DayCell({
  date,
  monthDate,
  isStart,
  isEnd,
  inRange,
  onSelect,
  size = 'md', // 'sm' | 'md' | 'lg'
  badgeNumber = 0,
}: {
  date: Date | null;
  monthDate: Date;
  isStart?: boolean;
  isEnd?: boolean;
  inRange?: boolean;
  onSelect?: (d: Date) => void;
  size?: 'sm' | 'md' | 'lg';
  badgeNumber?: number;
}) {
  if (!date) {
    return <div className={size === 'lg' ? 'h-12' : size === 'md' ? 'h-10' : 'h-8'} />;
  }

  const isOther = date.getMonth() !== monthDate.getMonth();
  const isToday = sameDay(date, new Date());
  const isSelectable = isDateSelectable(date);

  const baseBySize =
    size === 'lg' ? 'h-12 text-base' : size === 'md' ? 'h-10 text-sm' : 'h-8 text-[11px]';

  const clsRange = !isSelectable
    ? 'bg-gray-100 text-gray-300 border-gray-200 cursor-not-allowed'
    : isStart || isEnd
      ? 'bg-emerald-500 text-white border-emerald-600'
      : inRange
        ? 'bg-emerald-50 border-emerald-200'
        : isToday
          ? 'bg-emerald-50'
          : 'bg-white';

  const handleClick = () => {
    if (isSelectable) {
      onSelect?.(date);
    }
  };

  return (
    <button
      onClick={handleClick}
      disabled={!isSelectable}
      className={[
        'relative w-full rounded-md border transition',
        baseBySize,
        clsRange,
        isOther ? 'text-gray-400' : isSelectable ? 'text-gray-900' : 'text-gray-300',
        isSelectable ? 'hover:border-emerald-400' : '',
      ].join(' ')}
      title={isSelectable ? toISODate(date) : `${toISODate(date)} (선택 불가)`}
      aria-pressed={Boolean(isStart || isEnd)}
    >
      <span className="absolute left-1 top-1 font-semibold">{date.getDate()}</span>
      {badgeNumber > 0 && isSelectable && (
        <span
          className={`absolute bottom-1 left-1/2 -translate-x-1/2 rounded-full bg-emerald-500 px-1 ${size === 'lg' ? 'text-[11px]' : 'text-[10px]'} font-bold text-white`}
        >
          {badgeNumber}
        </span>
      )}
    </button>
  );
}

function MiniMonth({
  monthDate,
  start,
  end,
  onSelect,
  eventsByDate,
  weekStartsOn = 0,
  size = 'lg', // 'sm' | 'md' | 'lg'
}: {
  monthDate: Date;
  start?: Date;
  end?: Date;
  onSelect?: (d: Date) => void;
  eventsByDate?: EventsByDate;
  weekStartsOn?: 0 | 1;
  size?: 'sm' | 'md' | 'lg';
}) {
  const cells = useMemo(() => monthMatrix(monthDate, weekStartsOn), [monthDate, weekStartsOn]);
  const weekdayLabels = useMemo(() => rotate(WD_KO, weekStartsOn), [weekStartsOn]);

  return (
    <div className="space-y-1">
      <WeekdaysHeader compact labels={weekdayLabels} />
      <div className="grid grid-cols-7 gap-0.5">
        {cells.map((d, i) => {
          const iso = d ? toISODate(d) : '';
          const badge = iso && eventsByDate ? eventsByDate[iso] || 0 : 0;
          const inR = d ? isBetween(d, start, end) : false;
          const isS = d ? sameDay(d, start || null) : false;
          const isE = d ? sameDay(d, end || null) : false;
          return (
            <DayCell
              key={i}
              date={d}
              monthDate={monthDate}
              isStart={isS}
              isEnd={isE}
              inRange={inR && !isS && !isE}
              onSelect={onSelect}
              size={size}
              badgeNumber={badge}
            />
          );
        })}
      </div>
    </div>
  );
}

/** ===== Main Component ===== */
export default function CalendarSidebarAgenda({
  className,
  initialMonth = new Date(),
  initialSelectedDate = new Date(),
  eventsByDate,
  weekStartsOn = 0,
  startDateISO,
  endDateISO,
  onRangeChange,
  onDateChange,
  calendarSize = 'lg',
}: CalendarSidebarAgendaProps) {
  const [month, setMonth] = useState<Date>(initialMonth);

  // 년/월 변경 핸들러
  const handleMonthYearChange = (year: number, monthIndex: number) => {
    const newDate = new Date(year, monthIndex, 1);
    setMonth(newDate);
  };

  // 제어형 값 → 내부 Date로 동기화
  const controlledStart = isoToDate(startDateISO) || initialSelectedDate;
  const controlledEnd = isoToDate(endDateISO) || initialSelectedDate;

  const [start, setStart] = useState<Date>(controlledStart);
  const [end, setEnd] = useState<Date>(controlledEnd);

  // 외부 start/end 변경 시 내부 상태 동기화
  useEffect(() => {
    if (startDateISO && endDateISO) {
      const newStart = isoToDate(startDateISO)!;
      const newEnd = isoToDate(endDateISO)!;
      setStart(newStart);
      setEnd(newEnd);

      // 선택 상태 동기화
      if (sameDay(newStart, newEnd)) {
        setSelectionState('start_only');
      } else {
        setSelectionState('complete');
      }
    }
  }, [startDateISO, endDateISO]);

  // 내부 범위 변경 시 콜백 호출
  useEffect(() => {
    if (start && end) {
      const sISO = toISODate(start);
      const eISO = toISODate(end);
      onRangeChange?.(sISO, eISO, start, end);
      // 하위 호환: 마지막 선택일을 단일 콜백에도 전달
      onDateChange?.(eISO, end);
    }
  }, [start, end]);

  // 선택 상태 추적 (홀수/짝수 클릭 구분)
  const [selectionState, setSelectionState] = useState<'none' | 'start_only' | 'complete'>(() => {
    // 초기 상태 결정
    if (startDateISO && endDateISO) {
      if (startDateISO === endDateISO) {
        return 'start_only';
      } else {
        return 'complete';
      }
    }
    return 'none';
  });

  // 클릭 로직: 홀수번째=시작일, 짝수번째=종료일, 범위 완성 후 클릭=초기화
  const handleSelect = (d: Date) => {
    // 선택 불가능한 날짜는 무시
    if (!isDateSelectable(d)) {
      return;
    }

    if (selectionState === 'none') {
      // 첫 번째 클릭 (홀수번째) - 시작일 선택
      setStart(d);
      setEnd(d); // 시작일과 같게 설정
      setSelectionState('start_only');
    } else if (selectionState === 'start_only') {
      // 두 번째 클릭 (짝수번째) - 종료일 선택
      if (d < start!) {
        // 시작일보다 이전 날짜를 선택하면 순서 자동 조정
        setStart(d);
        setEnd(start!);
      } else {
        setEnd(d);
      }
      setSelectionState('complete');
    } else {
      // 세 번째 클릭 이상 - 초기화 후 새로운 시작일 선택
      setStart(d);
      setEnd(d);
      setSelectionState('start_only');
    }
  };

  return (
    <div
      className={['grid grid-cols-1 gap-4 lg:grid-cols-[340px_1fr]', className]
        .filter(Boolean)
        .join(' ')}
    >
      {/* Left – Mini Calendar */}
      <aside className="rounded-2xl border bg-white p-3 shadow-sm">
        <MonthHeader
          monthDate={month}
          onPrev={() => {
            const newMonth = addMonths(month, -1);
            const minMonth = new Date(MIN_NEWS_DATE.getFullYear(), MIN_NEWS_DATE.getMonth(), 1);
            if (newMonth >= minMonth) {
              setMonth(newMonth);
            }
          }}
          onNext={() => {
            const newMonth = addMonths(month, 1);
            const maxMonth = new Date(MAX_NEWS_DATE.getFullYear(), MAX_NEWS_DATE.getMonth(), 1);
            if (newMonth <= maxMonth) {
              setMonth(newMonth);
            }
          }}
          onMonthYearChange={handleMonthYearChange}
          compact
        />
        <div className="mt-2">
          <MiniMonth
            monthDate={month}
            start={start}
            end={end}
            onSelect={handleSelect}
            eventsByDate={eventsByDate}
            weekStartsOn={weekStartsOn}
            size={calendarSize}
          />
        </div>
        {/* 선택된 범위 표시 */}
        <div className="mt-3 rounded-md bg-emerald-50 px-2 py-1 text-xs text-emerald-800">
          <div className="font-semibold">
            {selectionState === 'none'
              ? '날짜를 선택해주세요'
              : selectionState === 'start_only'
                ? '종료일을 선택해주세요'
                : '선택 완료'}
          </div>
          <div>
            기간: {toISODate(start)} ~ {toISODate(end)}
          </div>
        </div>
      </aside>
    </div>
  );
}
