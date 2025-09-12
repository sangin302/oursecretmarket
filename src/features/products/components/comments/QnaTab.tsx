// src/features/products/components/QnaTab.tsx
import React, { useMemo } from 'react';
import type { RawComment } from '../item-detail/QnaTab';
import { useCommentReplies } from '../../hooks/useCommentReplies';
import { buildCommentTree } from '../../../../shared/utils/commentUtils';
import CommentInput from '../../../../components/blocks/CommentInput';
import CommentItem from './CommentInput';


interface QnaTabProps {
  comments: RawComment[];
  onSubmitComment: (content: string, parentId?: number | null) => void;
  onEditComment?: (id: number, content: string) => void;
  onDeleteComment?: (id: number) => void;
  minHeight?: number;
  loading?: boolean;
}

const QnaTab: React.FC<QnaTabProps> = ({
  comments,
  onSubmitComment,
  onEditComment,
  onDeleteComment,
  minHeight = 560,
  loading = false
}) => {
  const { isReplyOpen, toggleReply } = useCommentReplies();
  const tree = useMemo(() => buildCommentTree(comments), [comments]);

  const handleSubmitNew = (content: string) => {
    onSubmitComment(content, null);
  };

  const handleSubmitReply = (parentId: number, content: string) => {
    onSubmitComment(content, parentId);
  };

  return (
    <div
      className="flex h-full flex-col rounded-2xl border bg-white shadow"
      style={{ minHeight }}
    >
      {/* Comments List */}
      <div className="flex-1 overflow-y-auto p-4">
        {loading && !comments.length && (
          <div className="space-y-3">
            {[0, 1, 2].map((i) => (
              <div key={i} className="h-16 animate-pulse rounded-xl bg-emerald-50/60" />
            ))}
          </div>
        )}

        {!loading && !comments.length && (
          <div className="rounded-xl border border-dashed p-6 text-center text-sm text-neutral-500">
            아직 댓글이 없어요. 첫 댓글을 남겨보세요!
          </div>
        )}

        {tree.map((node) => (
          <CommentItem
            key={node.id}
            node={node}
            isReplyOpen={isReplyOpen}
            toggleReply={toggleReply}
            onSubmitReply={handleSubmitReply}
            onEditComment={onEditComment}
            onDeleteComment={onDeleteComment}
          />
        ))}
      </div>

      {/* New Comment Input */}
      <div className="border-t border-border p-3">
        <CommentInput onSubmit={handleSubmitNew} />
      </div>
    </div>
  );
};

export default QnaTab;