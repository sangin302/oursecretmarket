// src/features/products/components/item-detail/ContentSection.tsx
import SegmentedTabs from '../../../../components/blocks/SegmentedTabs';
import type { ProductDetailResponse } from '../../types/products.model';

import type { Deposit } from '../../hooks/useDepositsPagination';
import ProductTab from './ProductTab';

import commentsMock from '../../services/comments-list.json';
import QnaTab from '../comments/QnaTab';
import type { RawComment } from '../../types/comment.model';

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
  } = props;

  type CommentListResponse = {
    code: string;
    message: string;
    status: number;
    data: RawComment[];
    timestamp: string;
  };

  const comments: RawComment[] = (commentsMock as CommentListResponse).data ?? [];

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
            onSubmitComment={() => {
              // TODO: POST /api/products/{id}/comments
              // body: { content, parentId }
            }}
            // 상품 탭과 높이 맞추려면 전달(앞서 안내한 productHeight)
            // minHeight={productHeight}
          />
        )}
      </div>
    </section>
  );
}
