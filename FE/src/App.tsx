// App.tsx
import './App.css';
import { AppNavbar } from './components/blocks/AppNavbar';
import { AppRoutes } from './routes/Routes';

function App() {
  return (
    <div className="flex min-h-[100svh] flex-col">
      {/* fixed Navbar */}
      <AppNavbar />

      {/* 페이지 콘텐츠 */}
      <main className="flex-1">
        <AppRoutes />
      </main>
    </div>
  );
}

export default App;
