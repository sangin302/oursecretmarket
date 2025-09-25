import { useState } from 'react';
import type { RawComment } from '../../types/comment.model';

interface Pagination {
  page: number; // 1-based
  size: number;
  totalElements: number;
  hasNext: boolean;
}

export default function QnaTab(props: {
  comments: RawComment[];
  loading: boolean;
  pagination: Pagination;
  onPageChange: (page1Based: number) => void;
  onSubmitComment: (content: string, parentId?: number | null) => void;
  onEditComment: (commentId: number, content: string) => void;
  onDeleteComment: (commentId: number) => void;
  disabled?: boolean;
}) {
  const {
    comments,
    loading,
    pagination,
    onPageChange,
    onSubmitComment,
    onEditComment,
    onDeleteComment,
    disabled,
  } = props;

  const [newContent, setNewContent] = useState('');
  const [replyForId, setReplyForId] = useState<number | null>(null);
  const [replyContent, setReplyContent] = useState('');
  const [editForId, setEditForId] = useState<number | null>(null);
  const [editContent, setEditContent] = useState('');

  const handleSend = () => {
    if (!newContent.trim()) return;
    onSubmitComment(newContent.trim(), null);
    setNewContent('');
  };

  const handleReplySend = (parentId: number) => {
    if (!replyContent.trim()) return;
    onSubmitComment(replyContent.trim(), parentId);
    setReplyForId(null);
    setReplyContent('');
  };

  const handleEditSend = (commentId: number) => {
    if (!editContent.trim()) return;
    onEditComment(commentId, editContent.trim());
    setEditForId(null);
    setEditContent('');
  };

  const pageCount = Math.max(1, Math.ceil(pagination.totalElements / pagination.size));

  return (
    <div className="space-y-4">
      {/* 작성 폼 */}
      <div className="rounded-lg border bg-white p-3">
        <textarea
          value={newContent}
          onChange={(e) => setNewContent(e.target.value)}
          placeholder={disabled ? '이 상품에는 댓글을 작성할 수 없습니다.' : '댓글을 입력하세요'}
          className="h-24 w-full resize-y rounded border p-2 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500 disabled:opacity-50"
          disabled={disabled || loading}
          maxLength={500}
        />
        <div className="mt-2 flex justify-end">
          <button
            onClick={handleSend}
            disabled={disabled || loading || !newContent.trim()}
            className="rounded bg-emerald-600 px-3 py-1.5 text-sm font-semibold text-white disabled:opacity-50"
          >
            등록
          </button>
        </div>
      </div>

      {/* 목록 */}
      <div className="space-y-3">
        {comments.length === 0 && !loading && (
          <div className="py-8 text-center text-sm text-gray-500">등록된 댓글이 없습니다.</div>
        )}

        {comments.map((c) => {
          const isReply = (c as any).depth >= 2;
          const canEdit = (c as any).canEdit === true;
          const canDelete = (c as any).canDelete === true;

          return (
            <div
              key={(c as any).id}
              className={`rounded-lg border bg-white p-3 ${isReply ? 'ml-6' : ''}`}
            >
              <div className="flex items-start gap-3">
                {/* 아바타 */}
                <img
                  src={(c as any).author?.profileImage}
                  alt={(c as any).author?.nickname ?? 'author'}
                  className="h-8 w-8 flex-shrink-0 rounded-full object-cover"
                />
                <div className="min-w-0 flex-1">
                  <div className="flex items-center justify-between">
                    <div className="truncate text-sm font-semibold text-gray-900">
                      {(c as any).author?.nickname ?? (c as any).nickname ?? '익명'}
                    </div>
                    <div className="text-xs text-gray-400">
                      {new Date((c as any).createdAt).toLocaleString()}
                    </div>
                  </div>

                  {/* 내용 / 수정폼 */}
                  {editForId === (c as any).id ? (
                    <div className="mt-2">
                      <textarea
                        value={editContent}
                        onChange={(e) => setEditContent(e.target.value)}
                        className="w-full rounded border p-2 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
                        maxLength={500}
                      />
                      <div className="mt-2 flex gap-2">
                        <button
                          onClick={() => handleEditSend((c as any).id)}
                          className="rounded bg-emerald-600 px-3 py-1.5 text-xs font-semibold text-white"
                        >
                          저장
                        </button>
                        <button
                          onClick={() => {
                            setEditForId(null);
                            setEditContent('');
                          }}
                          className="rounded bg-gray-100 px-3 py-1.5 text-xs font-semibold text-gray-700"
                        >
                          취소
                        </button>
                      </div>
                    </div>
                  ) : (
                    <p className="mt-1 whitespace-pre-wrap text-sm text-gray-800">
                      {(c as any).content}
                    </p>
                  )}

                  {/* 액션 */}
                  <div className="mt-2 flex items-center gap-3 text-xs text-gray-500">
                    {/* 답글 */}
                    <button
                      onClick={() => {
                        if (replyForId === (c as any).id) {
                          setReplyForId(null);
                          setReplyContent('');
                        } else {
                          setReplyForId((c as any).id);
                          setReplyContent('');
                        }
                      }}
                      className="hover:text-gray-700"
                    >
                      답글
                    </button>

                    {/* 수정/삭제 권한 */}
                    {canEdit && editForId !== (c as any).id && (
                      <button
                        onClick={() => {
                          setEditForId((c as any).id);
                          setEditContent((c as any).content ?? '');
                        }}
                        className="hover:text-gray-700"
                      >
                        수정
                      </button>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => onDeleteComment((c as any).id)}
                        className="text-red-500 hover:text-red-600"
                      >
                        삭제
                      </button>
                    )}
                  </div>

                  {/* 답글 폼 */}
                  {replyForId === (c as any).id && (
                    <div className="mt-2">
                      <textarea
                        value={replyContent}
                        onChange={(e) => setReplyContent(e.target.value)}
                        placeholder="답글을 입력하세요"
                        className="w-full rounded border p-2 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
                        maxLength={500}
                      />
                      <div className="mt-2 flex gap-2">
                        <button
                          onClick={() => handleReplySend((c as any).id)}
                          className="rounded bg-emerald-600 px-3 py-1.5 text-xs font-semibold text-white"
                        >
                          등록
                        </button>
                        <button
                          onClick={() => {
                            setReplyForId(null);
                            setReplyContent('');
                          }}
                          className="rounded bg-gray-100 px-3 py-1.5 text-xs font-semibold text-gray-700"
                        >
                          취소
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* 페이지네이션 (간단형) */}
      {pagination.totalElements > 0 && (
        <div className="mt-4 flex items-center justify-between text-sm">
          <div className="text-gray-500">
            {pagination.page} / {pageCount} 페이지 (총 {pagination.totalElements}개)
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => onPageChange(Math.max(1, pagination.page - 1))}
              disabled={loading || pagination.page <= 1}
              className="rounded bg-gray-100 px-3 py-1.5 disabled:opacity-50"
            >
              이전
            </button>
            <button
              onClick={() => onPageChange(Math.min(pageCount, pagination.page + 1))}
              disabled={loading || pagination.page >= pageCount || !pagination.hasNext}
              className="rounded bg-gray-100 px-3 py-1.5 disabled:opacity-50"
            >
              다음
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
