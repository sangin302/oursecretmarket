// src/features/quiz/pages/QuizSolvePage.tsx
import React from 'react';
import { QuizSolve } from '../../features/quiz/components/QuizSolve';

const QuizSolvePage: React.FC = () => {
  return <QuizSolve onBack={() => window.history.back()} />;
};

export default QuizSolvePage;
