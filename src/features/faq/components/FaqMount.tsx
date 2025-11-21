// src/features/faq/components/FaqMount.tsx
import { useLocation } from 'react-router-dom';
import FaqFloatingWidget from './FaqFloatingWidget';

const HIDE_PREFIXES = ['/login', '/signup', '/oauth/redirect']; // 로그인/회원가입 등에서는 숨김

export default function FaqMount() {
  const { pathname } = useLocation();
  const shouldHide = HIDE_PREFIXES.some((p) => pathname.startsWith(p));
  if (shouldHide) return null;
  return <FaqFloatingWidget />; // 한 번만 마운트, 라우팅과 무관
}
