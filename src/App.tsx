// src/App.tsx
import './App.css';
import { AppNavbar } from './components/blocks/AppNavbar';
import { AppRoutes } from './routes/Routes';

function App() {
  return (
    <>
      <div className="grid grid-rows-[auto_1fr]" style={{ height: '100dvh' }}>
        <AppNavbar />
        <AppRoutes />
      </div>
    </>
  );
}

export default App;
