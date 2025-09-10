// App.tsx
import './App.css';
import { AppNavbar } from './components/blocks/AppNavbar';
import { AppRoutes } from './routes/Routes';

function App() {
  return (
    <div className="flex min-h-[100svh] flex-col">
      {/* fixed Navbar */}
      <AppNavbar />

      {/* 페이지 콘텐츠: 고정 네비 높이만큼만 위 패딩을 줘서 컨텐츠가 가려지지 않게 */}
      <main className="flex-1" style={{ paddingTop: 'var(--navbar-h, 64px)' }}>
        <AppRoutes />
      </main>
    </div>
  );
}

export default App;
