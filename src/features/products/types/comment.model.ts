// src/features/products/types/comment.model.ts
export type RawComment = {
    id: number;
    parentId: number | null;
    depth: number;
    groupOrder: number;
    content: string;
    author: {
        id: number;
        nickname: string;
        grade?: number;
        className?: string;
    };
    createdAt: string;
    updatedAt: string;
};

export type CommentNode = RawComment & { children: CommentNode[] };