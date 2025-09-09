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
            // bg-brand-main-400/500/700
            400: '#92D4A4',
            500: '#4CAC67',
            700: '#2E673E',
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
    },
  },
  darkMode: 'class',
  plugins: [require('flowbite/plugin')],
};
