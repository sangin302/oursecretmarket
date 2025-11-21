// src/shared/utils/logger.ts
type LogLevel = 'INFO' | 'WARN' | 'ERROR' | 'DEBUG';
type JsonValue = unknown;

const IS_BROWSER = typeof window !== 'undefined';
const LEVEL_STYLE: Record<LogLevel, { icon: string; css: string }> = {
  INFO: { icon: '🟢', css: 'background:#16a34a;color:#fff;padding:2px 8px;border-radius:9999px' },
  WARN: { icon: '🟠', css: 'background:#f59e0b;color:#fff;padding:2px 8px;border-radius:9999px' },
  ERROR: { icon: '🔴', css: 'background:#dc2626;color:#fff;padding:2px 8px;border-radius:9999px' },
  DEBUG: { icon: '🟣', css: 'background:#7c3aed;color:#fff;padding:2px 8px;border-radius:9999px' },
};

function ts() {
  return new Date().toISOString();
}

function print(level: LogLevel, message: string, data?: JsonValue, err?: unknown) {
  const { icon, css } = LEVEL_STYLE[level];
  const time = ts();

  // 콘솔 메서드 선택
  const fn =
    level === 'ERROR'
      ? console.error
      : level === 'WARN'
        ? console.warn
        : level === 'DEBUG'
          ? console.debug
          : console.info;

  if (IS_BROWSER) {
    // CSS 배지 + 보조 스타일
    const parts: unknown[] = [
      `%c${icon} ${level}`,
      css, // 레벨 배지
      `%c${time}`,
      'color:#64748b', // 타임스탬프
      `%c${message}`,
      'color:#0f172a;font-weight:600', // 메시지
    ];
    if (err instanceof Error) parts.push(err);
    else if (err) parts.push(err);
    if (typeof data !== 'undefined') parts.push(data);

    fn(...parts);
  } else {
    // Node/SSR 폴백(색상 미지원 환경)
    const line = `${icon} [${level}] ${time} - ${message}`;
    if (err instanceof Error) fn(line, '\n', err.stack, data ?? '');
    else fn(line, data ?? '');
  }
}

export const logger = {
  info: (message: string, data?: JsonValue) => print('INFO', message, data),
  warn: (message: string, data?: JsonValue) => print('WARN', message, data),
  error: (message: string, error?: unknown, data?: JsonValue) =>
    print('ERROR', message, data, error),
  debug: (message: string, data?: JsonValue) => print('DEBUG', message, data),
};
