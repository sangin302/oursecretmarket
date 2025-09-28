// src/features/products/components/common/ManitoDateDisplay.tsx
import { useMemo } from 'react';

interface ManitoDateDisplayProps {
  fromDate?: string; // yyyy-MM-dd
  toDate?: string; // yyyy-MM-dd
  className?: string;
}

const formatDate = (dateString: string) => {
  const date = new Date(dateString + 'T00:00:00');
  return date.toLocaleDateString('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'short',
  });
};

const calculateDuration = (fromDate: string, toDate: string) => {
  const start = new Date(fromDate + 'T00:00:00');
  const end = new Date(toDate + 'T00:00:00');
  const diffTime = Math.abs(end.getTime() - start.getTime());
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1; // 시작일 포함
  return diffDays;
};

const getStatusInfo = (fromDate: string, toDate: string) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const start = new Date(fromDate + 'T00:00:00');
  const end = new Date(toDate + 'T00:00:00');

  if (today < start) {
    return {
      status: 'upcoming',
      label: '시작 예정',
      color: 'text-blue-600 bg-blue-50 border-blue-200',
    };
  } else if (today >= start && today <= end) {
    return {
      status: 'active',
      label: '진행 중',
      color: 'text-emerald-600 bg-emerald-50 border-emerald-200',
    };
  } else {
    return {
      status: 'completed',
      label: '종료됨',
      color: 'text-gray-600 bg-gray-50 border-gray-200',
    };
  }
};

export default function ManitoDateDisplay({ fromDate, toDate, className }: ManitoDateDisplayProps) {
  const dateInfo = useMemo(() => {
    if (!fromDate || !toDate || fromDate === null || toDate === null) return null;

    return {
      formattedFromDate: formatDate(fromDate),
      formattedToDate: formatDate(toDate),
      duration: calculateDuration(fromDate, toDate),
      status: getStatusInfo(fromDate, toDate),
    };
  }, [fromDate, toDate]);

  if (!dateInfo) {
    return (
      <div
        className={['rounded-2xl border bg-white p-4 shadow-sm', className]
          .filter(Boolean)
          .join(' ')}
      >
        <div className="mb-4">
          <h3 className="mb-2 text-lg font-semibold text-gray-900">마니또 기간</h3>
          <div className="rounded-lg border border-yellow-200 bg-yellow-50 p-3">
            <div className="flex items-center space-x-2">
              <svg
                className="h-4 w-4 text-yellow-500"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16c-.77.833.192 2.5 1.732 2.5z"
                />
              </svg>
              <span className="text-sm font-medium text-yellow-800">
                날짜 정보가 설정되지 않았습니다
              </span>
            </div>
            <p className="mt-1 text-xs text-yellow-600">
              마니또 기간을 설정하려면 수정 버튼을 눌러 날짜를 입력해주세요.
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div
      className={['rounded-2xl border bg-white p-4 shadow-sm', className].filter(Boolean).join(' ')}
    >
      <div className="mb-4">
        <div className="mb-2 flex items-center justify-between">
          <h3 className="text-lg font-semibold text-gray-900">마니또 기간</h3>
          <div
            className={`inline-flex items-center rounded-full border px-2 py-1 text-xs font-medium ${dateInfo.status.color}`}
          >
            {dateInfo.status.label}
          </div>
        </div>
        <p className="text-sm text-gray-600">
          총 <span className="font-semibold text-emerald-600">{dateInfo.duration}일</span> 기간
        </p>
      </div>

      {/* 날짜 정보 카드 */}
      <div className="space-y-3">
        <div className="rounded-lg bg-gray-50 p-3">
          <div className="flex items-center justify-between">
            <div>
              <div className="mb-1 text-xs font-medium text-gray-500">시작일</div>
              <div className="text-sm font-semibold text-gray-900">
                {dateInfo.formattedFromDate}
              </div>
            </div>
            <div className="text-emerald-500">
              <svg className="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                />
              </svg>
            </div>
          </div>
        </div>

        <div className="flex justify-center">
          <div className="h-6 w-px bg-gray-300"></div>
        </div>

        <div className="rounded-lg bg-gray-50 p-3">
          <div className="flex items-center justify-between">
            <div>
              <div className="mb-1 text-xs font-medium text-gray-500">종료일</div>
              <div className="text-sm font-semibold text-gray-900">{dateInfo.formattedToDate}</div>
            </div>
            <div className="text-red-500">
              <svg className="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                />
              </svg>
            </div>
          </div>
        </div>
      </div>

      {/* 진행 상태에 따른 추가 정보 */}
      {dateInfo.status.status === 'active' && (
        <div className="mt-4 rounded-lg border border-emerald-200 bg-emerald-50 p-3">
          <div className="flex items-center space-x-2">
            <div className="h-2 w-2 animate-pulse rounded-full bg-emerald-500"></div>
            <span className="text-sm font-medium text-emerald-800">마니또가 진행 중입니다</span>
          </div>
        </div>
      )}

      {dateInfo.status.status === 'upcoming' && (
        <div className="mt-4 rounded-lg border border-blue-200 bg-blue-50 p-3">
          <div className="flex items-center space-x-2">
            <svg
              className="h-4 w-4 text-blue-500"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
              />
            </svg>
            <span className="text-sm font-medium text-blue-800">곧 시작됩니다</span>
          </div>
        </div>
      )}

      {dateInfo.status.status === 'completed' && (
        <div className="mt-4 rounded-lg border border-gray-200 bg-gray-50 p-3">
          <div className="flex items-center space-x-2">
            <svg
              className="h-4 w-4 text-gray-500"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
              />
            </svg>
            <span className="text-sm font-medium text-gray-600">마니또가 종료되었습니다</span>
          </div>
        </div>
      )}
    </div>
  );
}
