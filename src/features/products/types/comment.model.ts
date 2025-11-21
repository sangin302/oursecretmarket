// src/features/products/types/comment.model.ts
export type RawComment = {
  commentId: number;
  content: string;
  nickname: string;
  depth: number;
  groupOrder: number;
  author: {
    userId: number;
    nickname: string;
    profileImage?: string;
    grade?: number;
    className?: string;
  };
  createdAt: string;
  updatedAt: string;
  canEdit: boolean;
  canDelete: boolean;
  parentId?: number | null;
};

// Legacy format for backward compatibility
export type LegacyRawComment = {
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
