// // src/features/products/hooks/useItemDetail.ts
// import { useMemo, useState } from 'react';
// import { useParams } from 'react-router-dom';
// import type { Product } from '../types/products.model';
// import productsMock from '../services/item.json';

// type RawProduct = {
//   id: number;
//   name: string;
//   text: string;
//   imageUrl: string[] | null;
//   type: 'ITEM' | 'MANITO';
//   category: string;
//   price: number;
//   isSold: boolean;
//   createdAt: string;
//   updatedAt: string;
//   deletedAt: string | null;
//   userId: number;
//   boolActive: boolean;
// };

// type MockResponse = {
//   code: string;
//   message: string;
//   status: number;
//   data: {
//     products: RawProduct[];
//     cursor: { current?: string; next?: string; hasNext: boolean };
//   };
//   timestamp: string;
// };

// const normalize = (r: RawProduct): Product => ({
//   id: String(r.id),
//   name: r.name,
//   text: r.text,
//   price: r.price,
//   imageUrl: Array.isArray(r.imageUrl) ? r.imageUrl : undefined,
//   category: r.category as Product['category'],
//   type: r.type as Product['type'],
//   createdAt: r.createdAt,
//   updatedAt: r.updatedAt,
//   userId: String(r.userId),
// });

// export type Message = {
//   id: string;
//   who: 'me' | 'other';
//   text: string;
//   at: string;
// };

// export function useItemDetail() {
//   const { productId } = useParams<{ productId: string }>();

//   // 제품 조회
//   const product = useMemo(() => {
//     const mock = productsMock as unknown as MockResponse;
//     const raw = (mock.data.products ?? []).find((p) => String(p.id) === productId);
//     return raw ? normalize(raw) : undefined;
//   }, [productId]);

//   // 이미지 뷰어
//   const images = product?.imageUrl ?? [];
//   const [activeIdx, setActiveIdx] = useState(0);
//   const activeImg = images[activeIdx];

//   // 탭 상태
//   const [tab, setTab] = useState<'product' | 'qna'>('product');

//   // QnA 메시지
//   const [messages, setMessages] = useState<Message[]>([
//     { id: 'm1', who: 'other', text: '5반에서 만나면 되나요?', at: '2025-09-10 09:11' },
//     { id: 'm2', who: 'me', text: '12시 40분까지 괜찮아요.', at: '2025-09-10 09:40' },
//   ]);
//   const [draft, setDraft] = useState('');

//   const sendMessage = () => {
//     const text = draft.trim();
//     if (!text) return;

//     setMessages((prev) => [
//       ...prev,
//       {
//         id: String(Date.now()),
//         who: 'me',
//         text,
//         at: new Date().toISOString().slice(0, 16).replace('T', ' '),
//       },
//     ]);
//     setDraft('');
//   };

//   return {
//     // 데이터
//     product,
//     images,
//     activeImg,
//     activeIdx,
//     tab,
//     messages,
//     draft,
//     // 핸들러
//     setActiveIdx,
//     setTab,
//     setDraft,
//     sendMessage,
//   };
// }
