// src/features/products/hooks/useCommentReplies.ts
import { useState, useCallback } from 'react';

export function useCommentReplies() {
    const [openReplyBox, setOpenReplyBox] = useState<Record<number, boolean>>({});

    const isReplyOpen = useCallback((id: number) => !!openReplyBox[id], [openReplyBox]);

    const toggleReply = useCallback((id: number) => {
        setOpenReplyBox(prev => ({ ...prev, [id]: !prev[id] }));
    }, []);

    const closeReply = useCallback((id: number) => {
        setOpenReplyBox(prev => ({ ...prev, [id]: false }));
    }, []);

    return {
        isReplyOpen,
        toggleReply,
        closeReply
    };
}