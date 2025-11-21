// src/features/products/components/common/ManitoDatePicker.tsx
import { useState, useMemo, useEffect } from 'react';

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

const isBetween = (d: Date, s?: Date, e?: Date) => !!s && !!e && d >= s && d <= e;

interface ManitoDatePickerProps {
  startDate?: string; // yyyy-MM-dd
  endDate?: string; // yyyy-MM-dd
  onRangeChange?: (startDate: string, endDate: string) => void;
  className?: string;
}

function MonthHeader({
  monthDate,
  onPrev,
  onNext,
  onMonthYearChange,
}: {
  monthDate: Date;
  onPrev: () => void;
  onNext: () => void;
  onMonthYearChange: (year: number, month: number) => void;
}) {
  const y = monthDate.getFullYear();
  const m = monthDate.getMonth();
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const currentYear = new Date().getFullYear();
  const yearOptions = Array.from({ length: 3 }, (_, i) => currentYear + i); // 올해부터 2년 후까지만

  const handleYearMonthSelect = (selectedYear: number, selectedMonth: number) => {
    onMonthYearChange(selectedYear, selectedMonth);
    setIsDropdownOpen(false);
  };

  return (
    <div className="relative mb-4 flex items-center justify-between">
      <button
        onClick={onPrev}
        type="button"
        className="rounded-md p-1.5 text-gray-600 hover:bg-gray-100"
      >
        <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none">
          <path
            d="M15 19l-7-7 7-7"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </button>

      <div className="relative">
        <button
          onClick={() => setIsDropdownOpen(!isDropdownOpen)}
          className="rounded-md px-3 py-1.5 text-lg font-bold text-gray-900 hover:bg-gray-100"
        >
          {y}년 {MONTH_LABEL[m]} ▼
        </button>

        {isDropdownOpen && (
          <div className="absolute left-1/2 top-full z-50 mt-2 -translate-x-1/2">
            <div className="w-64 rounded-xl border bg-white p-4 shadow-xl">
              <div className="mb-4 text-center text-base font-semibold text-gray-800">
                년/월 선택
              </div>

              <div className="mb-4">
                <label className="mb-1 block text-xs font-medium text-gray-600">년도</label>
                <select
                  value={y}
                  onChange={(e) => handleYearMonthSelect(Number(e.target.value), m)}
                  className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-emerald-500"
                >
                  {yearOptions.map((year) => (
                    <option key={year} value={year}>
                      {year}년
                    </option>
                  ))}
                </select>
              </div>

              <div className="mb-4">
                <label className="mb-1 block text-xs font-medium text-gray-600">월</label>
                <select
                  value={m}
                  onChange={(e) => handleYearMonthSelect(y, Number(e.target.value))}
                  className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-emerald-500"
                >
                  {MONTH_LABEL.map((monthLabel, index) => (
                    <option key={index} value={index}>
                      {monthLabel}
                    </option>
                  ))}
                </select>
              </div>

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

      <button
        onClick={onNext}
        type="button"
        className="rounded-md p-1.5 text-gray-600 hover:bg-gray-100"
      >
        <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none">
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
        <div className="fixed inset-0 z-40" onClick={() => setIsDropdownOpen(false)} />
      )}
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
  isPastDate,
  isExceedMax,
}: {
  date: Date | null;
  monthDate: Date;
  isStart?: boolean;
  isEnd?: boolean;
  inRange?: boolean;
  onSelect?: (d: Date) => void;
  isPastDate?: boolean;
  isExceedMax?: boolean;
}) {
  if (!date) {
    return <div className="h-10" />;
  }

  const isOther = date.getMonth() !== monthDate.getMonth();
  const isToday = sameDay(date, new Date());
  const isDisabled = isPastDate || isExceedMax;

  const clsRange = isDisabled
    ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
    : isStart || isEnd
      ? 'bg-emerald-500 text-white border-emerald-600'
      : inRange
        ? 'bg-emerald-50 border-emerald-200'
        : isToday
          ? 'bg-emerald-50'
          : 'bg-white hover:border-emerald-400';

  return (
    <button
      onClick={() => !isDisabled && onSelect?.(date)}
      className={[
        'relative h-10 w-full rounded-md border text-sm transition',
        clsRange,
        isOther ? 'text-gray-400' : isDisabled ? 'text-gray-400' : 'text-gray-900',
      ].join(' ')}
      title={toISODate(date)}
      disabled={isDisabled}
    >
      <span className="absolute left-1 top-1 font-semibold">{date.getDate()}</span>
    </button>
  );
}

export default function ManitoDatePicker({
  startDate,
  endDate,
  onRangeChange,
  className,
}: ManitoDatePickerProps) {
  const [month, setMonth] = useState<Date>(new Date());

  const handleMonthYearChange = (year: number, monthIndex: number) => {
    const newDate = new Date(year, monthIndex, 1);
    setMonth(newDate);
  };

  // 내부 상태로 관리
  const [start, setStart] = useState<Date | null>(
    startDate ? new Date(startDate + 'T00:00:00') : null,
  );
  const [end, setEnd] = useState<Date | null>(endDate ? new Date(endDate + 'T00:00:00') : null);

  // 외부에서 변경된 값 동기화
  useEffect(() => {
    if (startDate) {
      setStart(new Date(startDate + 'T00:00:00'));
    }
    if (endDate) {
      setEnd(new Date(endDate + 'T00:00:00'));
    }
  }, [startDate, endDate]);

  // 선택 상태 추적
  const [selectionState, setSelectionState] = useState<'none' | 'start_only' | 'complete'>('none');

  const cells = useMemo(() => monthMatrix(month, 0), [month]);
  const weekdayLabels = useMemo(() => rotate(WD_KO, 0), []);

  const today = new Date();
  today.setHours(0, 0, 0, 0);

  const handleSelect = (d: Date) => {
    if (selectionState === 'none' || selectionState === 'complete') {
      // 첫 번째 선택 또는 새로 선택 시작
      setStart(d);
      setEnd(null);
      setSelectionState('start_only');
      onRangeChange?.(toISODate(d), toISODate(d));
    } else if (selectionState === 'start_only' && start) {
      // 두 번째 선택
      const newStart = d < start ? d : start;
      const newEnd = d < start ? start : d;

      // 마니또 기간은 최대 7일 검증
      const diffDays = Math.ceil((newEnd.getTime() - newStart.getTime()) / (1000 * 60 * 60 * 24));
      if (diffDays > 7) {
        // 7일 초과 시 시작일부터 7일 후로 종료일 설정
        const maxEndDate = new Date(newStart);
        maxEndDate.setDate(maxEndDate.getDate() + 7);
        setStart(newStart);
        setEnd(maxEndDate);
        setSelectionState('complete');
        onRangeChange?.(toISODate(newStart), toISODate(maxEndDate));
        return;
      }

      setStart(newStart);
      setEnd(newEnd);
      setSelectionState('complete');
      onRangeChange?.(toISODate(newStart), toISODate(newEnd));
    }
  };

  return (
    <div
      className={['rounded-2xl border bg-white p-4 shadow-sm', className].filter(Boolean).join(' ')}
    >
      <div className="mb-4">
        <h3 className="mb-2 text-lg font-semibold text-gray-900">마니또 기간 선택</h3>
        <p className="text-sm text-gray-600">시작일과 종료일을 선택해주세요. (최대 7일)</p>
      </div>

      <MonthHeader
        monthDate={month}
        onPrev={() => setMonth(addMonths(month, -1))}
        onNext={() => setMonth(addMonths(month, 1))}
        onMonthYearChange={handleMonthYearChange}
      />

      {/* 요일 헤더 */}
      <div className="mb-2 grid grid-cols-7 gap-0.5 text-center text-xs text-gray-500">
        {weekdayLabels.map((d) => (
          <div key={d} className="py-1 font-medium">
            {d}
          </div>
        ))}
      </div>

      {/* 달력 */}
      <div className="grid grid-cols-7 gap-0.5">
        {cells.map((d, i) => {
          if (!d) return <div key={i} className="h-10" />;

          const isPastDate = d < today;
          const isExceedMax =
            start && d > start
              ? Math.ceil((d.getTime() - start.getTime()) / (1000 * 60 * 60 * 24)) > 7
              : false;

          const inR = start && end ? isBetween(d, start, end) : false;
          const isS = start ? sameDay(d, start) : false;
          const isE = end ? sameDay(d, end) : false;

          return (
            <DayCell
              key={i}
              date={d}
              monthDate={month}
              isStart={isS}
              isEnd={isE}
              inRange={inR && !isS && !isE}
              onSelect={handleSelect}
              isPastDate={isPastDate}
              isExceedMax={isExceedMax}
            />
          );
        })}
      </div>

      {/* 선택된 범위 표시 */}
      <div className="mt-4 rounded-md bg-emerald-50 px-3 py-2">
        <div className="text-sm font-semibold text-emerald-800">
          {selectionState === 'none'
            ? '시작일을 선택해주세요'
            : selectionState === 'start_only'
              ? '종료일을 선택해주세요'
              : '선택 완료'}
        </div>
        {start && end && (
          <div className="mt-1 text-xs text-emerald-700">
            기간: {toISODate(start)} ~ {toISODate(end)} (
            {Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24)) + 1}일)
          </div>
        )}
      </div>
    </div>
  );
}
