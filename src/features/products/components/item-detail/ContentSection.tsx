// src/features/products/components/item-detail/ContentSection.tsx
import SegmentedTabs from '../../../../components/blocks/SegmentedTabs';
import type { Product } from '../../types/products.model';
import type { Message } from '../../hooks/useItemDetail';
import type { Deposit } from '../../hooks/useDepositsPagination';
import ProductTab from './ProductTab';

import commentsMock from '../../../products/services/comments-list.json';
import QnaTab from '../comments/QnaTab';
import type { RawComment } from '../../types/comment.model';

export default function ContentSection(props: {
  product: Product;
  tab: 'product' | 'qna';
  onTabChange: (tab: 'product' | 'qna') => void;
  messages: Message[];
  draft: string;
  onDraftChange: (value: string) => void;
  onSendMessage: () => void;

  deposits: Deposit[];
  depositStats: { min: number; max: number; avg: number; count: number };
  similarProducts: Product[];
  onSellTo: (depositId: string) => void;

  currentPage: number;
  totalPages: number;
  hasPrev: boolean;
  hasNext: boolean;
  loading: boolean;
  goPrev: () => void;
  goNext: () => void;
  goTo: (pageIndex1Based: number) => void;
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
            deposits={deposits}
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
          />
        ) : (
          <QnaTab
            comments={comments}
            onSubmitComment={(content, parentId) => {
              // TODO: POST /api/products/{id}/comments
              // body: { content, parentId }
              console.log('submit', { content, parentId });
            }}
            // 상품 탭과 높이 맞추려면 전달(앞서 안내한 productHeight)
            // minHeight={productHeight}
          />
        )}
      </div>
    </section>
  );
}
