// src/features/products/components/CommentItem.tsx
import React, { useState } from 'react';
import clsx from 'clsx';
import type { CommentNode } from '../../types/comment.model';
import Avatar from '../../../../components/atoms/Avatar';
import IconButton from '../../../../components/atoms/IconButton';
import ActionButton from '../../../../components/atoms/ActionButton';
import CommentEditor from '../../../../components/blocks/CommentEditor';
import CommentInput from '../../../../components/blocks/CommentInput';

interface CommentItemProps {
  node: CommentNode;
  depth?: number;
  isReplyOpen: (id: number) => boolean;
  toggleReply: (id: number) => void;
  onSubmitReply: (parentId: number, content: string) => void;
  onEditComment?: (id: number, content: string) => void;
  onDeleteComment?: (id: number) => void;
}

const CommentItem: React.FC<CommentItemProps> = ({
  node,
  depth = 0,
  isReplyOpen,
  toggleReply,
  onSubmitReply,
  onEditComment,
  onDeleteComment,
}) => {
  const [editing, setEditing] = useState(false);
  const isReply = depth > 0;
  const replyOpen = isReplyOpen(node.commentId);

  const handleEdit = (content: string) => {
    onEditComment?.(node.commentId, content);
    setEditing(false);
  };

  const handleCancelEdit = () => {
    setEditing(false);
  };

  const handleSubmitReply = (content: string) => {
    onSubmitReply(node.commentId, content);
    toggleReply(node.commentId);
  };

  return (
    <div className={clsx(isReply && 'ml-4 border-l-2 border-emerald-100 pl-4')}>
      <div className="mb-2 rounded-xl border bg-white p-3 shadow-sm">
        {/* Header */}
        <div className="mb-1 flex items-start justify-between gap-3">
          <div className="flex min-w-0 items-center gap-2">
            <Avatar nickname={node.author.nickname} />
            <div className="min-w-0">
              <div className="truncate text-sm font-semibold text-neutral-900">
                {node.author.nickname}{' '}
                <span className="ml-1 text-xs text-neutral-500">
                  {node.author.grade ? `${node.author.grade}학년` : ''}
                  {node.author.className ? ` ${node.author.className}` : ''}
                </span>
              </div>
              <div className="text-[11px] text-neutral-400">
                {new Date(node.createdAt).toLocaleString('ko-KR')}
              </div>
            </div>
          </div>

          {/* Actions */}
          <div className="flex shrink-0 items-center gap-1.5">
            {node.canEdit && (
              <IconButton
                onClick={() => setEditing(!editing)}
                variant="edit"
                aria-label="수정하기"
                title="수정하기"
              >
                <EditIcon />
              </IconButton>
            )}

            {node.canDelete && (
              <IconButton
                onClick={() => onDeleteComment?.(node.commentId)}
                variant="delete"
                aria-label="삭제하기"
                title="삭제하기"
              >
                <DeleteIcon />
              </IconButton>
            )}

            <ActionButton onClick={() => toggleReply(node.commentId)}>
              {replyOpen ? '취소' : '답글'}
            </ActionButton>
          </div>
        </div>

        {/* Content */}
        {editing ? (
          <CommentEditor
            initialContent={node.content}
            onSave={handleEdit}
            onCancel={handleCancelEdit}
          />
        ) : (
          <div className="whitespace-pre-wrap break-words text-sm text-neutral-800">
            {node.content}
          </div>
        )}

        {/* Reply Input */}
        {replyOpen && (
          <div className="mt-3 placeholder:text-gray-400">
            <CommentInput onSubmit={handleSubmitReply} placeholder="답글을 입력하세요" size="sm" />
          </div>
        )}
      </div>

      {/* Children */}
      {node.children.map((child) => (
        <CommentItem
          key={child.commentId}
          node={child}
          depth={depth + 1}
          isReplyOpen={isReplyOpen}
          toggleReply={toggleReply}
          onSubmitReply={onSubmitReply}
          onEditComment={onEditComment}
          onDeleteComment={onDeleteComment}
        />
      ))}
    </div>
  );
};

// Icons
const EditIcon = () => (
  <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={2}>
    <path d="M12 20h9" />
    <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z" />
  </svg>
);

const DeleteIcon = () => (
  <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={2}>
    <path d="M3 6h18" />
    <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
    <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
    <path d="M10 11v6M14 11v6" />
  </svg>
);

export default CommentItem;
