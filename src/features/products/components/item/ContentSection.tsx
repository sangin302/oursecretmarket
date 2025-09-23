// src/features/products/components/item-detail/ContentSection.tsx
import { useState, useEffect, useCallback } from 'react';
import SegmentedTabs from '../../../../components/blocks/SegmentedTabs';
import type { ProductDetailResponse } from '../../types/products.model';

import type { Deposit } from '../../hooks/useDepositsPagination';
import ProductTab from './ProductTab';

import QnaTab from '../comments/QnaTab';
import type { RawComment } from '../../types/comment.model';
import {
  createComment,
  getCommentsList,
  updateComment,
  deleteComment,
} from '../../services/products.service';
import type { CreateCommentRequest, CommentsListParams } from '../../types/products.model';
import { handleApiError } from '../../utils/errorHandler';

export default function ContentSection(props: {
  product: ProductDetailResponse['data'];
  tab: 'product' | 'qna';
  onTabChange: (tab: 'product' | 'qna') => void;
  messages: string[];
  draft: string;
  onDraftChange: (value: string) => void;
  onSendMessage: () => void;

  deposits?: Deposit[] | null;
  depositStats: { min: number; max: number; avg: number; count: number };
  similarProducts: ProductDetailResponse['data'][];
  onSellTo: (depositId: string) => void;

  currentPage: number;
  totalPages: number;
  hasPrev: boolean;
  hasNext: boolean;
  loading: boolean;
  goPrev: () => void;
  goNext: () => void;
  goTo: (pageIndex1Based: number) => void;

  isOwner?: boolean;
  onEdit?: () => void;
  onDelete?: () => void;
  onSubmitDeposit?: (price: string) => void;
  onCancelDeposit?: (depositId: string) => void;
  currentUserId?: string;
  onShowToast?: (payload: {
    variant?: 'success' | 'error' | 'warning';
    title: string;
    message: string;
  }) => void;
}) {
  const {
    product,
    tab,
    onTabChange,
    deposits,
    depositStats,
    similarProducts,
    onSellTo,
    currentPage,
    totalPages,
    hasPrev,
    hasNext,
    loading,
    goPrev,
    goNext,
    goTo,
    isOwner,
    onEdit,
    onDelete,
    onSubmitDeposit,
    onCancelDeposit,
    currentUserId,
    onShowToast,
  } = props;

  // Comments state
  const [comments, setComments] = useState<RawComment[]>([]);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentsDisabled, setCommentsDisabled] = useState(false);
  const [commentsPagination, setCommentsPagination] = useState({
    currentOffset: 0,
    currentSize: 20,
    totalElements: 0,
    hasNext: false,
  });

  // Fetch comments
  const fetchComments = useCallback(
    async (page: number = 0) => {
      if (!product?.productId || commentsDisabled) return;

      setCommentsLoading(true);
      try {
        const params: CommentsListParams = {
          page,
          size: 20,
        };

        const response = await getCommentsList(String(product.productId), params);
        setComments(response.data.comments || []);
        setCommentsPagination(
          response.data.pagination || {
            currentOffset: 0,
            currentSize: 20,
            totalElements: 0,
            hasNext: false,
          },
        );
      } catch (error: any) {
        const errorResponse = error?.response?.data;

        // 댓글을 작성할 수 없는 상품인 경우 (판매 완료 등)
        if (errorResponse?.code === 'COMMENT_NOT_MODIFIABLE') {
          setCommentsDisabled(true);
          setComments([]);
          console.warn('댓글을 작성할 수 없는 상품입니다:', errorResponse.message);
          return;
        }

        console.error('댓글 목록 조회 실패:', error);
        const { title, message } = handleApiError(
          error,
          '댓글 조회 실패',
          '댓글을 불러오는 중 오류가 발생했습니다.',
        );
        onShowToast?.({
          variant: 'error',
          title,
          message,
        });
      } finally {
        setCommentsLoading(false);
      }
    },
    [product?.productId, onShowToast, commentsDisabled],
  );

  // Reset comments disabled state when product changes
  useEffect(() => {
    setCommentsDisabled(false);
    setComments([]);
  }, [product?.productId]);

  // Load comments when product changes or tab switches to QnA
  useEffect(() => {
    if (tab === 'qna' && product?.productId) {
      fetchComments(0);
    }
  }, [tab, product?.productId, fetchComments]);

  const handleSubmitComment = async (content: string, parentId?: number | null) => {
    if (!content.trim()) {
      onShowToast?.({
        variant: 'warning',
        title: '입력 오류',
        message: '댓글 내용을 입력해주세요.',
      });
      return;
    }

    if (content.length > 500) {
      onShowToast?.({
        variant: 'warning',
        title: '입력 오류',
        message: '댓글은 500자 이하로 입력해주세요.',
      });
      return;
    }

    try {
      const request: CreateCommentRequest = {
        content: content.trim(),
        parentId: parentId || null,
      };

      await createComment(String(product.productId), request);

      onShowToast?.({
        variant: 'success',
        title: '댓글 작성 완료',
        message: '댓글이 성공적으로 작성되었습니다.',
      });

      // 댓글 목록 새로고침 (첫 페이지로)
      await fetchComments(0);
    } catch (error: any) {
      const { title, message } = handleApiError(
        error,
        '댓글 작성 실패',
        '댓글 작성 중 오류가 발생했습니다. 다시 시도해주세요.',
      );
      onShowToast?.({
        variant: 'error',
        title,
        message,
      });
    }
  };

  const handlePageChange = useCallback(
    (page: number) => {
      fetchComments(page);
    },
    [fetchComments],
  );

  const handleEditComment = async (commentId: number, content: string) => {
    if (!content.trim()) {
      onShowToast?.({
        variant: 'warning',
        title: '입력 오류',
        message: '댓글 내용을 입력해주세요.',
      });
      return;
    }

    if (content.length > 500) {
      onShowToast?.({
        variant: 'warning',
        title: '입력 오류',
        message: '댓글은 500자 이하로 입력해주세요.',
      });
      return;
    }

    try {
      await updateComment(commentId, content.trim());

      onShowToast?.({
        variant: 'success',
        title: '댓글 수정 완료',
        message: '댓글이 성공적으로 수정되었습니다.',
      });

      // 댓글 목록 새로고침 (현재 페이지 유지)
      await fetchComments(
        Math.floor(commentsPagination.currentOffset / commentsPagination.currentSize),
      );
    } catch (error: any) {
      const { title, message } = handleApiError(
        error,
        '댓글 수정 실패',
        '댓글 수정 중 오류가 발생했습니다. 다시 시도해주세요.',
      );
      onShowToast?.({
        variant: 'error',
        title,
        message,
      });
    }
  };

  const handleDeleteComment = async (commentId: number) => {
    try {
      await deleteComment(commentId);

      onShowToast?.({
        variant: 'success',
        title: '댓글 삭제 완료',
        message: '댓글이 성공적으로 삭제되었습니다.',
      });

      // 댓글 목록 새로고침 (현재 페이지 유지)
      await fetchComments(
        Math.floor(commentsPagination.currentOffset / commentsPagination.currentSize),
      );
    } catch (error: any) {
      const { title, message } = handleApiError(
        error,
        '댓글 삭제 실패',
        '댓글 삭제 중 오류가 발생했습니다. 다시 시도해주세요.',
      );
      onShowToast?.({
        variant: 'error',
        title,
        message,
      });
    }
  };

  return (
    <section className="h-full">
      <div className="flex h-full flex-col">
        <SegmentedTabs
          value={tab}
          onChange={onTabChange}
          options={[
            { value: 'product', label: '상품' },
            { value: 'qna', label: '질문하기' },
          ]}
          size="md"
          fullWidth
          className="mb-4"
        />

        {tab === 'product' ? (
          <ProductTab
            product={product}
            deposits={deposits ?? []}
            depositStats={depositStats}
            similarProducts={similarProducts}
            onSellTo={onSellTo}
            currentPage={currentPage}
            totalPages={totalPages}
            hasPrev={hasPrev}
            hasNext={hasNext}
            loading={loading}
            goPrev={goPrev}
            goNext={goNext}
            goTo={goTo}
            isOwner={isOwner}
            onEdit={onEdit}
            onDelete={onDelete}
            onSubmitDeposit={onSubmitDeposit}
            onCancelDeposit={onCancelDeposit}
            currentUserId={currentUserId}
          />
        ) : (
          <QnaTab
            comments={comments}
            onSubmitComment={handleSubmitComment}
            onEditComment={handleEditComment}
            onDeleteComment={handleDeleteComment}
            loading={commentsLoading}
            pagination={commentsPagination}
            onPageChange={handlePageChange}
            disabled={commentsDisabled}
          />
        )}
      </div>
    </section>
  );
}
