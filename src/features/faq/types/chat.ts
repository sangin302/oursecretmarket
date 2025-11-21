// features/faq/types/chat.ts
export type ChatRole = 'user' | 'assistant';

export interface ChatMessage {
  id: string;
  role: ChatRole;
  text: string;
}

export interface ChatbotApiRequest {
  question: string;
}

export interface ChatbotApiResponse {
  code: string; // "CHATBOT_RESPONSE_SUCCESS"
  message: string;
  status: number; // 200
  data?: {
    question: string;
    answer: string;
  };
  timestamp?: string;
}
