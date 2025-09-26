// features/faq/services/faqUtils.ts
import RAW_CANNED from './canned-faq.json';

export function normalizeQ(q: string): string {
  return (q ?? '')
    .trim()
    .replace(/\s+/g, ' ')
    .replace(/[!?~.。、,…]/g, '')
    .toLowerCase();
}

// JSON을 정규화 키로 매핑
const CANNED_QA_MAP: Record<string, string> = (() => {
  const map: Record<string, string> = {};
  Object.entries(RAW_CANNED).forEach(([k, v]) => {
    map[normalizeQ(k)] = String(v);
  });
  return map;
})();

export function getCannedAnswer(question: string): string | undefined {
  return CANNED_QA_MAP[normalizeQ(question)];
}

export function getExampleQuestions(limit = 6): string[] {
  const keys = Object.keys(RAW_CANNED);
  return keys.slice(0, limit);
}
