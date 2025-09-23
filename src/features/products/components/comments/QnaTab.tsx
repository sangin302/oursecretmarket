// src/features/products/components/QnaTab.tsx
import React, { useMemo, useState, useCallback } from 'react';
import type { RawComment } from '../../types/comment.model';
import { buildCommentTree } from '../../../../shared/utils/commentUtils';
import CommentInput from '../../../../components/blocks/CommentInput';
import CommentItem from './CommentItem';

interface QnaTabProps {
  comments: RawComment[];
  onSubmitComment: (content: string, parentId?: number | null) => void;
  onEditComment?: (id: number, content: string) => void;
  onDeleteComment?: (id: number) => void;
  minHeight?: number;
  loading?: boolean;
  pagination?: {
    currentOffset: number;
    currentSize: number;
    totalElements: number;
    hasNext: boolean;
  };
  onPageChange?: (page: number) => void;
  disabled?: boolean;
}

const QnaTab: React.FC<QnaTabProps> = ({
  comments,
  onSubmitComment,
  onEditComment,
  onDeleteComment,
  minHeight = 560,
  loading = false,
  pagination,
  onPageChange,
  disabled = false,
}) => {
  // 댓글 답글 상태 관리
  const [openReplyBox, setOpenReplyBox] = useState<Record<number, boolean>>({});

  const isReplyOpen = useCallback((id: number) => !!openReplyBox[id], [openReplyBox]);

  const toggleReply = useCallback((id: number) => {
    setOpenReplyBox((prev) => ({ ...prev, [id]: !prev[id] }));
  }, []);

  const tree = useMemo(() => buildCommentTree(comments || []), [comments]);

  const handleSubmitNew = (content: string) => {
    onSubmitComment(content, null);
  };

  const handleSubmitReply = (parentId: number, content: string) => {
    onSubmitComment(content, parentId);
  };

  return (
    <div className="flex h-full flex-col rounded-2xl border bg-white shadow" style={{ minHeight }}>
      {/* Comments List */}
      <div className="flex-1 overflow-y-auto p-4">
        {loading && !comments?.length && (
          <div className="space-y-3">
            {[0, 1, 2].map((i) => (
              <div key={i} className="h-16 animate-pulse rounded-xl bg-emerald-50/60" />
            ))}
          </div>
        )}

        {!loading && !comments?.length && disabled && (
          <div className="rounded-xl border border-dashed p-6 text-center text-sm text-neutral-500">
            판매가 완료된 상품입니다. 더 이상 댓글을 작성할 수 없습니다.
          </div>
        )}

        {!loading && !comments?.length && !disabled && (
          <div className="rounded-xl border border-dashed p-6 text-center text-sm text-neutral-500">
            아직 댓글이 없어요. 첫 댓글을 남겨보세요!
          </div>
        )}

        {tree.map((node) => (
          <CommentItem
            key={node.commentId}
            node={node}
            isReplyOpen={isReplyOpen}
            toggleReply={toggleReply}
            onSubmitReply={handleSubmitReply}
            onEditComment={onEditComment}
            onDeleteComment={onDeleteComment}
          />
        ))}
      </div>

      {/* Pagination */}
      {pagination && pagination.totalElements > pagination.currentSize && (
        <div className="border-t border-border px-4 py-3">
          <div className="flex items-center justify-between">
            <div className="text-sm text-neutral-500">총 {pagination.totalElements}개 댓글</div>
            <div className="flex items-center gap-2">
              <button
                onClick={() =>
                  onPageChange?.(Math.floor(pagination.currentOffset / pagination.currentSize) - 1)
                }
                disabled={pagination.currentOffset === 0 || loading}
                className="rounded-lg border px-3 py-1 text-sm hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
              >
                이전
              </button>
              <button
                onClick={() =>
                  onPageChange?.(Math.floor(pagination.currentOffset / pagination.currentSize) + 1)
                }
                disabled={!pagination.hasNext || loading}
                className="rounded-lg border px-3 py-1 text-sm hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
              >
                다음
              </button>
            </div>
          </div>
        </div>
      )}

      {/* New Comment Input */}
      {!disabled && (
        <div className="border-t border-border p-3">
          <CommentInput onSubmit={handleSubmitNew} />
        </div>
      )}

      {disabled && (
        <div className="border-t border-border p-3">
          <div className="rounded-lg bg-gray-100 p-3 text-center text-sm text-gray-500">
            판매가 완료된 상품입니다. 댓글을 작성할 수 없습니다.
          </div>
        </div>
      )}
    </div>
  );
};

export default QnaTab;
