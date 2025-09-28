// tailwind.config.cjs
module.exports = {
  content: [
    './index.html',
    './src/**/*.{ts,tsx,js,jsx}',
    'node_modules/flowbite-react/**/*.{js,jsx,ts,tsx}',
    'node_modules/flowbite/**/*.{js,jsx,ts,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          point: { 500: '#C7E8D0' }, // bg-brand-point-500
          main: {
            400: '#92D4A4', // bg-brand-main-400
            500: '#4CAC67', // bg-brand-main-500
            700: '#2E673E', // bg-brand-main-700
          },
        },
        neutral: {
          500: '#6B7280', // text-neutral-500
          900: '#1F2937', // text-neutral-900 (본문 텍스트)
        },
        warn: { 500: '#F59E0B' }, // bg-warn-500
        error: { 600: '#E60023' }, // bg-error-600
        border: '#E5E7EB', // border-border
        'bg-elev': '#F9FAFB', // bg-bg-elev
      },
      fontFamily: {
        // 선택적으로 직접 지정할 유틸
        bmjua: ['BMJUA', 'Apple SD Gothic Neo', 'Noto Sans KR', 'system-ui', 'sans-serif'],
        // 기본 sans를 BMJUA로 덮어써서 앱 전체 기본 폰트로 사용
        sans: ['BMJUA', 'Apple SD Gothic Neo', 'Noto Sans KR', 'system-ui', 'sans-serif'],
      },
    },
  },
  darkMode: 'class',
  plugins: [require('flowbite/plugin')],
};
