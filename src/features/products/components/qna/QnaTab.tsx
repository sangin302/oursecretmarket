import { useState } from 'react';
import { useLoginInfoStore } from '../../../auth/stores/useLoginInfoStore';
import type { RawComment } from '../../types/comment.model';
import { ConfirmModal } from '../../../../components/blocks/ConfirmModal';
import { ToastDock } from '../../../../components/blocks/ToastDock';

interface Pagination {
  currentPage: number; // 1-based
  currentSize: number;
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

  const { userInfo } = useLoginInfoStore();

  const [newContent, setNewContent] = useState('');
  const [replyForId, setReplyForId] = useState<number | null>(null);
  const [replyContent, setReplyContent] = useState('');
  const [editForId, setEditForId] = useState<number | null>(null);
  const [editContent, setEditContent] = useState('');

  // ConfirmModal 상태
  const [confirmModal, setConfirmModal] = useState<{
    open: boolean;
    commentId?: number;
    title?: string;
    message?: string;
  }>({ open: false });

  // Toast 상태
  const [toast, setToast] = useState<{
    open: boolean;
    variant: 'success' | 'error' | 'warning' | 'hint';
    message: string;
  }>({ open: false, variant: 'success', message: '' });

  const handleSend = () => {
    if (!newContent.trim()) return;
    try {
      onSubmitComment(newContent.trim(), null);
      setNewContent('');
      showToast('success', '댓글이 등록되었습니다.');
    } catch (error) {
      console.error('댓글 등록 실패:', error);
      showToast('error', '댓글 등록에 실패했습니다.');
    }
  };

  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleReplySend = async (parentId: number) => {
    if (!replyContent.trim() || isSubmitting) return;

    setIsSubmitting(true);
    try {
      await onSubmitComment(replyContent.trim(), parentId);
      setReplyForId(null);
      setReplyContent('');
      showToast('success', '답글이 등록되었습니다.');
    } catch (error) {
      console.error('답글 등록 실패:', error);
      showToast('error', '답글 등록에 실패했습니다.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleEditSend = (commentId: number) => {
    if (!editContent.trim()) return;
    try {
      onEditComment(commentId, editContent.trim());
      setEditForId(null);
      setEditContent('');
      showToast('success', '댓글이 수정되었습니다.');
    } catch (error) {
      console.error('댓글 수정 실패:', error);
      showToast('error', '댓글 수정에 실패했습니다.');
    }
  };

  const handleDeleteComment = (commentId: number) => {
    setConfirmModal({
      open: true,
      commentId,
      title: '댓글 삭제',
      message: '정말로 댓글을 삭제하시겠습니까? 삭제된 댓글은 복구할 수 없습니다.',
    });
  };

  const handleConfirmDelete = () => {
    if (confirmModal.commentId) {
      onDeleteComment(confirmModal.commentId);
      setToast({
        open: true,
        variant: 'success',
        message: '댓글이 성공적으로 삭제되었습니다.',
      });
    }
    setConfirmModal({ open: false });
  };

  const showToast = (variant: 'success' | 'error', message: string) => {
    setToast({ open: true, variant, message });
  };

  // 현재 사용자가 댓글 작성자인지 확인하는 함수
  const isCommentOwner = (comment: any) => {
    return userInfo && comment.author && userInfo.userId === comment.author.userId;
  };

  // 페이지네이션 계산 개선 (hasNext 기반)
  const safeCurrentPage = Math.max(1, pagination.currentPage || 1);
  // hasNext를 기준으로 페이지 수 계산
  const pageCount = pagination.hasNext
    ? safeCurrentPage + 1 // 다음 페이지가 있으면 현재 페이지 + 1
    : safeCurrentPage; // 다음 페이지가 없으면 현재 페이지가 마지막

  const safePage = safeCurrentPage;

  return (
    <div className="flex h-full flex-col space-y-4">
      {/* 댓글 목록 - 최대 높이 제한으로 스크롤 추가 */}
      <div className="max-h-[800px] flex-1 space-y-3 overflow-y-auto pr-2">
        {loading ? (
          <div className="py-8 text-center">
            <div className="mx-auto h-8 w-8 animate-spin rounded-full border-4 border-gray-300 border-t-emerald-500"></div>
            <div className="mt-2 text-sm text-gray-500">댓글을 불러오는 중...</div>
          </div>
        ) : comments.length === 0 ? (
          <div className="py-12 text-center">
            <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-gray-100">
              <svg
                className="h-8 w-8 text-gray-400"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={1.5}
                  d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
                />
              </svg>
            </div>
            <p className="mb-1 text-sm font-medium text-gray-900">아직 댓글이 없어요</p>
            <p className="text-sm text-gray-500">첫 번째 댓글을 남겨보세요!</p>
          </div>
        ) : (
          comments.map((comment, index) => {
            const indentLevel = Math.max(0, comment.depth - 1); // depth 1이 최상위
            const maxIndent = 6; // 최대 들여쓰기 레벨
            const actualIndent = Math.min(indentLevel, maxIndent);
            const canEdit = comment.canEdit === true || isCommentOwner(comment);
            const canDelete = comment.canDelete === true || isCommentOwner(comment);

            // 안전한 키 생성 (commentId가 유효하지 않으면 index 사용)
            const safeCommentId = comment.commentId != null ? Number(comment.commentId) : null;
            const uniqueKey =
              safeCommentId !== null ? `comment-${safeCommentId}` : `comment-index-${index}`;

            // 그룹별 색상 테마 정의 (brand-point를 기본으로)
            const colorThemes = [
              {
                bg: 'bg-brand-point-50',
                border: 'border-brand-point-200',
                hover: 'hover:border-brand-point-300 hover:bg-brand-point-100',
                accent: 'bg-brand-point-500',
                replyBg: 'bg-brand-point-100',
                replyText: 'text-brand-point-700',
              },
              {
                bg: 'bg-brand-main-50',
                border: 'border-brand-main-200',
                hover: 'hover:border-brand-main-300 hover:bg-brand-main-100',
                accent: 'bg-brand-main-500',
                replyBg: 'bg-brand-main-100',
                replyText: 'text-brand-main-700',
              },
              {
                bg: 'bg-blue-50',
                border: 'border-blue-200',
                hover: 'hover:border-blue-300 hover:bg-blue-100',
                accent: 'bg-blue-500',
                replyBg: 'bg-blue-100',
                replyText: 'text-blue-700',
              },
              {
                bg: 'bg-emerald-50',
                border: 'border-emerald-200',
                hover: 'hover:border-emerald-300 hover:bg-emerald-100',
                accent: 'bg-emerald-500',
                replyBg: 'bg-emerald-100',
                replyText: 'text-emerald-700',
              },
              {
                bg: 'bg-purple-50',
                border: 'border-purple-200',
                hover: 'hover:border-purple-300 hover:bg-purple-100',
                accent: 'bg-purple-500',
                replyBg: 'bg-purple-100',
                replyText: 'text-purple-700',
              },
            ];

            // groupOrder에 따라 색상 테마 선택 (순환)
            const themeIndex = comment.groupOrder % colorThemes.length;
            const theme = colorThemes[themeIndex];

            return (
              <div
                key={uniqueKey}
                className="group relative transition-colors duration-200"
                style={{ marginLeft: `${actualIndent * 1.5}rem` }}
              >
                {/* 세로 연결선 (depth > 1일 때) */}
                {actualIndent > 0 && (
                  <div
                    className={`absolute bottom-0 left-0 top-0 w-1 ${theme.accent} opacity-30`}
                    style={{ left: `${-actualIndent * 1.5 + 0.75}rem` }}
                  />
                )}
                <div
                  className={`rounded-xl p-4 shadow-sm transition-all duration-200 ${theme.bg} ${theme.hover} ${
                    comment.depth === 1
                      ? `border-2 ${theme.border}`
                      : `border ${theme.border} opacity-90`
                  }`}
                >
                  {/* 댓글 헤더 */}
                  <div className="flex items-start justify-between">
                    <div className="flex items-center gap-3">
                      <div className="relative">
                        <img
                          src={comment.author?.profileImage || 'https://via.placeholder.com/32'}
                          alt={comment.author?.nickname ?? 'author'}
                          className="h-10 w-10 rounded-full object-cover ring-2 ring-gray-100"
                        />
                        {actualIndent > 0 && (
                          <div className={`absolute -left-6 top-5 h-px w-4 ${theme.accent}`}></div>
                        )}
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-semibold text-gray-900">
                            {comment.author?.nickname ?? comment.nickname ?? '익명'}
                          </span>
                          {actualIndent > 0 && (
                            <span
                              className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${theme.replyBg} ${theme.replyText}`}
                            >
                              답글
                            </span>
                          )}
                        </div>
                        <div className="mt-0.5 flex items-center gap-1">
                          <time className="text-xs text-gray-500">
                            {new Date(comment.createdAt).toLocaleString('ko-KR', {
                              year: 'numeric',
                              month: 'short',
                              day: 'numeric',
                              hour: '2-digit',
                              minute: '2-digit',
                            })}
                          </time>
                          {comment.createdAt !== comment.updatedAt && (
                            <span className="text-xs text-gray-400">(수정됨)</span>
                          )}
                        </div>
                      </div>
                    </div>

                    {/* 액션 버튼들 */}
                    <div className="flex items-center gap-1 transition-opacity">
                      <button
                        onClick={() => {
                          const currentCommentId = comment.commentId;

                          // ID 유효성 검사
                          if (currentCommentId == null || currentCommentId === undefined) {
                            showToast('error', '댓글 ID가 없습니다.');
                            return;
                          }

                          if (replyForId === currentCommentId) {
                            setReplyForId(null);
                            setReplyContent('');
                          } else {
                            setReplyForId(currentCommentId);
                            setReplyContent('');
                          }
                        }}
                        className="rounded-lg p-1.5 text-gray-400 transition-colors hover:bg-emerald-50 hover:text-emerald-600"
                        title="답글"
                      >
                        <svg
                          className="h-5 w-5 transform transition-transform duration-200 group-hover:translate-x-0.5 group-hover:translate-y-0.5"
                          viewBox="0 0 24 24"
                          fill="none"
                          stroke="currentColor"
                          aria-hidden="true"
                        >
                          {/* ㄴ자 몸통: 세로 → 가로 */}
                          <path
                            d="M6 4 V18 H20"
                            strokeWidth={2}
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          />
                          {/* 화살촉: → 방향 (끝점 20,18 기준) */}
                          <path
                            d="M20 18 L16.5 15.5 M20 18 L16.5 20.5"
                            strokeWidth={2}
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          />
                        </svg>
                      </button>

                      {canEdit && isCommentOwner(comment) && editForId !== comment.commentId && (
                        <button
                          onClick={() => {
                            const commentId = comment.commentId;

                            if (commentId == null || commentId === undefined) {
                              showToast('error', '댓글 ID가 없습니다.');
                              return;
                            }
                            setEditForId(commentId);
                            setEditContent(comment.content ?? '');
                          }}
                          className="rounded-lg p-1.5 text-gray-400 transition-colors hover:bg-blue-50 hover:text-blue-600"
                          title="수정"
                        >
                          <svg
                            className="h-4 w-4"
                            fill="none"
                            viewBox="0 0 24 24"
                            stroke="currentColor"
                          >
                            <path
                              strokeLinecap="round"
                              strokeLinejoin="round"
                              strokeWidth={1.5}
                              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
                            />
                          </svg>
                        </button>
                      )}

                      {canDelete && isCommentOwner(comment) && (
                        <button
                          onClick={() => {
                            const commentId = comment.commentId;

                            if (commentId == null || commentId === undefined) {
                              showToast('error', '댓글 ID가 없습니다.');
                              return;
                            }
                            handleDeleteComment(commentId);
                          }}
                          className="rounded-lg p-1.5 text-gray-400 transition-colors hover:bg-red-50 hover:text-red-600"
                          title="삭제"
                        >
                          <svg
                            className="h-4 w-4"
                            fill="none"
                            viewBox="0 0 24 24"
                            stroke="currentColor"
                          >
                            <path
                              strokeLinecap="round"
                              strokeLinejoin="round"
                              strokeWidth={1.5}
                              d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                            />
                          </svg>
                        </button>
                      )}
                    </div>
                  </div>

                  {/* 댓글 내용 / 수정폼 */}
                  <div className="mt-3">
                    {editForId === comment.commentId ? (
                      <div className="space-y-3">
                        <div className="space-y-2">
                          <div className="flex items-center justify-between">
                            <label className="text-sm font-medium text-gray-700">댓글 수정</label>
                            <span
                              className={`text-xs ${
                                editContent.length > 255
                                  ? 'text-red-500'
                                  : editContent.length > 230
                                    ? 'text-orange-600'
                                    : 'text-gray-500'
                              }`}
                            >
                              {editContent.length}/255
                            </span>
                          </div>
                          <textarea
                            value={editContent}
                            onChange={(e) => setEditContent(e.target.value)}
                            className={`min-h-[100px] w-full resize-y rounded-lg border p-3 placeholder:text-gray-400 focus:outline-none focus:ring-2 ${
                              editContent.length > 255
                                ? 'border-red-300 focus:border-red-500 focus:ring-red-500'
                                : 'border-gray-300 focus:border-emerald-500 focus:ring-emerald-500'
                            }`}
                            maxLength={255}
                            placeholder="댓글을 수정하세요..."
                          />
                          {editContent.length > 255 && (
                            <div className="mt-1 text-xs text-red-600">
                              댓글은 255자 이하로 입력해주세요.
                            </div>
                          )}
                        </div>

                        <div className="flex justify-end gap-2">
                          <button
                            onClick={() => {
                              setEditForId(null);
                              setEditContent('');
                            }}
                            className="rounded-lg border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50"
                          >
                            취소
                          </button>
                          <button
                            onClick={() => handleEditSend(comment.commentId)}
                            disabled={!editContent.trim() || editContent.length > 255}
                            className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
                          >
                            저장
                          </button>
                        </div>
                      </div>
                    ) : (
                      <p className="whitespace-pre-wrap leading-relaxed text-gray-800">
                        {comment.content}
                      </p>
                    )}
                  </div>

                  {/* 답글 폼 - 디버깅용 간소화 */}
                  {replyForId !== null && replyForId === comment.commentId && (
                    <div className="mt-4 border-t border-gray-100 pt-4">
                      <div className="space-y-3">
                        <div className="space-y-2">
                          <div className="flex items-center justify-between">
                            <label className="text-sm font-medium text-gray-700">
                              {comment.author?.nickname ?? '익명'}님에게 답글
                            </label>
                            <span
                              className={`text-xs ${
                                replyContent.length > 255
                                  ? 'text-red-500'
                                  : replyContent.length > 230
                                    ? 'text-orange-600'
                                    : 'text-gray-500'
                              }`}
                            >
                              {replyContent.length}/255
                            </span>
                          </div>
                          <textarea
                            value={replyContent}
                            onChange={(e) => setReplyContent(e.target.value)}
                            placeholder={`${comment.author?.nickname ?? '익명'}님에게 답글을 입력하세요...`}
                            className={`min-h-[80px] w-full resize-y rounded-lg border p-3 placeholder:text-gray-400 focus:outline-none focus:ring-2 ${
                              replyContent.length > 255
                                ? 'border-red-300 focus:border-red-500 focus:ring-red-500'
                                : 'border-gray-300 focus:border-emerald-500 focus:ring-emerald-500'
                            }`}
                            maxLength={255}
                          />
                          {replyContent.length > 255 && (
                            <div className="mt-1 text-xs text-red-600">
                              답글은 255자 이하로 입력해주세요.
                            </div>
                          )}
                        </div>
                        <div className="flex justify-end gap-2 pt-1">
                          <button
                            onClick={() => {
                              setReplyForId(null);
                              setReplyContent('');
                            }}
                            className="rounded-lg border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50"
                          >
                            취소
                          </button>
                          <button
                            onClick={() => handleReplySend(comment.commentId)}
                            disabled={
                              !replyContent.trim() || isSubmitting || replyContent.length > 255
                            }
                            className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
                          >
                            답글 등록
                          </button>
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              </div>
            );
          })
        )}
      </div>

      {/* 페이지네이션 */}
      {pagination.totalElements > 0 && (
        <div className="-mx-4 flex items-center justify-between rounded-b-xl border-t border-gray-100 bg-gray-50 px-4 py-4">
          <div className="flex items-center text-sm text-gray-600">
            <span className="font-medium text-gray-900">{pagination.totalElements}개</span>의 댓글
            <span className="mx-2">•</span>
            <span>
              {safePage} / {pageCount} 페이지
            </span>
          </div>
          <div className="flex items-center gap-1">
            <button
              onClick={() => onPageChange(Math.max(1, safePage - 1))}
              disabled={loading || safePage <= 1}
              className="rounded-lg p-2 text-gray-400 transition-colors hover:bg-white hover:text-gray-600 disabled:cursor-not-allowed disabled:opacity-50"
              title="이전 페이지"
            >
              <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={1.5}
                  d="M15 19l-7-7 7-7"
                />
              </svg>
            </button>
            <div className="flex items-center gap-1 px-2">
              {(() => {
                // 표시할 페이지 번호들 계산
                const maxDisplayPages = 5;
                const actualPageCount = Math.max(1, pageCount);

                // 총 페이지가 maxDisplayPages 이하면 모든 페이지 표시
                if (actualPageCount <= maxDisplayPages) {
                  return Array.from({ length: actualPageCount }, (_, i) => {
                    const pageNum = i + 1;
                    const isActive = pageNum === safePage;
                    return (
                      <button
                        key={pageNum}
                        onClick={() => onPageChange(pageNum)}
                        disabled={loading}
                        className={`h-8 w-8 rounded-lg text-sm font-medium transition-colors ${
                          isActive
                            ? 'bg-emerald-600 text-white'
                            : 'text-gray-600 hover:bg-white hover:text-emerald-600'
                        }`}
                      >
                        {pageNum}
                      </button>
                    );
                  });
                }

                // 총 페이지가 많을 때는 현재 페이지 주변 표시 (미래 확장용)
                return Array.from(
                  { length: Math.min(maxDisplayPages, actualPageCount) },
                  (_, i) => {
                    const pageNum = i + 1;
                    const isActive = pageNum === safePage;
                    return (
                      <button
                        key={pageNum}
                        onClick={() => onPageChange(pageNum)}
                        disabled={loading}
                        className={`h-8 w-8 rounded-lg text-sm font-medium transition-colors ${
                          isActive
                            ? 'bg-emerald-600 text-white'
                            : 'text-gray-600 hover:bg-white hover:text-emerald-600'
                        }`}
                      >
                        {pageNum}
                      </button>
                    );
                  },
                );
              })()}
            </div>
            <button
              onClick={() => onPageChange(Math.min(pageCount, safePage + 1))}
              disabled={loading || safePage >= pageCount || !pagination.hasNext}
              className="rounded-lg p-2 text-gray-400 transition-colors hover:bg-white hover:text-gray-600 disabled:cursor-not-allowed disabled:opacity-50"
              title="다음 페이지"
            >
              <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={1.5}
                  d="M9 5l7 7-7 7"
                />
              </svg>
            </button>
          </div>
        </div>
      )}

      {/* 댓글 작성 폼 - 맨 아래로 이동 */}
      <div className="mt-8 border-t border-gray-200 pt-6">
        <div className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm">
          <div className="flex items-start gap-3">
            <div className="flex-shrink-0">
              <div className="flex h-10 w-10 items-center justify-center rounded-full bg-brand-main-500">
                <img src={userInfo?.imageUrl} alt="User" className="h-8 w-8 rounded-full" />
              </div>
            </div>
            <div className="flex-1 space-y-2">
              <div className="flex items-center justify-between">
                <label className="text-sm font-medium text-gray-700">댓글 작성</label>
                <span
                  className={`text-xs ${
                    newContent.length > 255
                      ? 'text-red-500'
                      : newContent.length > 230
                        ? 'text-orange-600'
                        : 'text-gray-500'
                  }`}
                >
                  {newContent.length}/255
                </span>
              </div>
              <textarea
                value={newContent}
                onChange={(e) => setNewContent(e.target.value)}
                placeholder={
                  disabled
                    ? '이 상품에는 댓글을 작성할 수 없습니다.'
                    : '궁금한 점이 있다면 댓글로 문의해보세요!'
                }
                className={`min-h-[100px] w-full resize-none rounded-lg border p-3 placeholder:text-gray-400 focus:outline-none focus:ring-2 disabled:cursor-not-allowed disabled:bg-gray-50 disabled:text-gray-500 ${
                  newContent.length > 255
                    ? 'border-red-300 focus:border-red-500 focus:ring-red-500'
                    : 'border-gray-200 focus:border-emerald-500 focus:ring-emerald-500'
                }`}
                disabled={disabled || loading}
                maxLength={255}
              />
              {newContent.length > 255 && (
                <div className="mt-1 text-xs text-red-600">댓글은 255자 이하로 입력해주세요.</div>
              )}
              <div className="mt-4 flex items-center justify-between">
                <div className="flex gap-2">
                  <button
                    onClick={handleSend}
                    disabled={disabled || loading || !newContent.trim() || newContent.length > 255}
                    className="flex items-center gap-2 rounded-lg bg-brand-main-500 px-6 py-2 text-sm font-medium text-white transition-colors hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    {loading ? (
                      <>
                        <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent"></div>
                        등록 중...
                      </>
                    ) : (
                      <>
                        <svg
                          className="h-4 w-4"
                          fill="none"
                          viewBox="0 0 24 24"
                          stroke="currentColor"
                        >
                          <path
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            strokeWidth={1.5}
                            d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8"
                          />
                        </svg>
                        댓글 등록
                      </>
                    )}
                  </button>
                  {newContent.trim() && (
                    <button
                      onClick={() => setNewContent('')}
                      className="rounded-lg bg-gray-100 px-3 py-2 text-sm font-medium text-gray-600 transition-colors hover:bg-gray-200"
                    >
                      취소
                    </button>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* ConfirmModal */}
      <ConfirmModal
        open={confirmModal.open}
        title={confirmModal.title}
        heading="댓글을 삭제하시겠습니까?"
        description={confirmModal.message}
        variant="danger"
        confirmText="삭제"
        cancelText="취소"
        onConfirm={handleConfirmDelete}
        onCancel={() => setConfirmModal({ open: false })}
      />

      {/* Toast */}
      <ToastDock
        open={toast.open}
        variant={toast.variant}
        message={toast.message}
        autoCloseMs={3000}
        onClose={() => setToast({ ...toast, open: false })}
      />
    </div>
  );
}
