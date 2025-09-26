// features/faq/stores/useFaqChatStore.ts
import { create } from 'zustand';
import type { ChatMessage } from '../../faq/types/chat';

interface FaqChatState {
    isOpen: boolean;
    isLoading: boolean;
    messages: ChatMessage[];
    open: () => void;
    close: () => void;
    toggle: () => void;
    push: (m: ChatMessage) => void;
    setLoading: (b: boolean) => void;
    clear: () => void;
}

export const useFaqChatStore = create<FaqChatState>((set) => ({
    isOpen: false,
    isLoading: false,
    messages: [],
    open: () => set({ isOpen: true }),
    close: () => set({ isOpen: false }),
    toggle: () => set((s) => ({ isOpen: !s.isOpen })),
    push: (m) => set((s) => ({ messages: [...s.messages, m] })),
    setLoading: (b) => set({ isLoading: b }),
    clear: () => set({ messages: [] }),
}));
