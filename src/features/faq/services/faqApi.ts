// features/faq/services/faqApi.ts
import { POST } from '../../../shared/api/api';
import type { ChatbotApiResponse } from '../../faq/types/chat';

// 로컬 요청 바디 타입(프로젝트에 이미 있으면 그걸 import 해도 됩니다)
type ChatbotApiRequest = { question: string };

export async function askFaq(question: string): Promise<ChatbotApiResponse> {
    try {
        const payload: ChatbotApiRequest = { question };
        const res = await POST<ChatbotApiRequest, ChatbotApiResponse>(
            '/api/faq/chatbot',
            payload
        );
        console.log('FAQ API response:', res);
        return res;
    } catch (error) {
        console.error('FAQ API error:', error);
        return {
            code: 'CHATBOT_RESPONSE_FAILURE',
            message: '네트워크 오류',
            status: 500,
        };
    }
}
