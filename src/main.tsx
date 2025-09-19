// src/main.tsx
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import './index.css';
import App from './App';

// Environment Variables Check
console.log('=== Environment Variables Check ===');
console.log('VITE_BACK_URL:', import.meta.env.VITE_BACK_URL);
console.log('VITE_S3_REGION:', import.meta.env.VITE_S3_REGION);
console.log('VITE_S3_BUCKET_NAME:', import.meta.env.VITE_S3_BUCKET_NAME);
console.log('VITE_S3_ACCESS_KEY_ID:', import.meta.env.VITE_S3_ACCESS_KEY_ID ? '✅ SET' : '❌ MISSING');
console.log('VITE_S3_SECRET_ACCESS_KEY:', import.meta.env.VITE_S3_SECRET_ACCESS_KEY ? '✅ SET' : '❌ MISSING');

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
