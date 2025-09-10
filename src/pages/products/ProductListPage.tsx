import { useState, useMemo } from 'react';
import products from '../../features/products/services/products.json';
// 더미 데이터
const mockResponse = products;
// 정렬은 created, price, updated
export default function ProductListPage() {
  const [tab, setTab] = useState<'장터' | '마니또'>('장터');
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('전체');

  const products = mockResponse.data.products;

  // 필터링 로직
  const filtered = useMemo(() => {
    return products.filter((p) => {
      const matchTab = tab === '장터' ? p.type === 'ITEM' : p.type === 'MANITO';
      const matchSearch =
        search === '' ||
        p.name.includes(search) ||
        p.text.includes(search) ||
        p.category.includes(search);
      const matchCategory = category === '전체' ? true : p.category === category;

      return matchTab && matchSearch && matchCategory;
    });
  }, [products, tab, search, category]);

  return (
    <div className="space-y-6 p-6">
      {/* 검색 & 필터 */}
      <div className="flex flex-col items-center gap-3 md:flex-row">
        <div className="relative w-full md:w-1/2">
          <input
            type="text"
            placeholder="검색어를 입력해주세요..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full rounded-lg border py-2 pl-10 pr-3 focus:outline-none focus:ring-2 focus:ring-green-500"
          />
          <span className="absolute left-3 top-2.5 text-gray-400">🔍</span>
        </div>
        <select
          value={category}
          onChange={(e) => setCategory(e.target.value)}
          className="rounded-lg border px-3 py-2 focus:outline-none focus:ring-2 focus:ring-green-500"
        >
          <option value="전체">전체</option>
          <option value="도서">도서</option>
          <option value="기타">기타</option>
        </select>
      </div>

      {/* 탭 */}
      <div className="flex border-b">
        {['장터', '마니또'].map((t) => (
          <button
            key={t}
            onClick={() => setTab(t as '장터' | '마니또')}
            className={`flex-1 border-b-2 py-2 text-center transition ${
              tab === t
                ? 'border-green-600 font-semibold text-green-600'
                : 'border-transparent text-gray-500 hover:text-green-500'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      {/* 리스트 */}
      {filtered.length > 0 ? (
        <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
          {filtered.map((p) => (
            <div
              key={p.id}
              className="overflow-hidden rounded-lg border bg-white transition hover:shadow-lg"
            >
              <div className="flex h-40 w-full items-center justify-center bg-gray-50">
                {p.imageUrl ? (
                  <img src={p.imageUrl[0]} alt={p.name} className="h-full object-contain" />
                ) : (
                  <span className="text-gray-400">이미지 없음</span>
                )}
              </div>
              <div className="space-y-1 p-3">
                <h3 className="truncate font-semibold">{p.name}</h3>
                <p className="truncate text-sm text-gray-500">{p.text}</p>
                <p className="font-bold text-green-600">{p.price.toLocaleString()}원</p>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="py-10 text-center text-gray-500">조건에 맞는 상품이 없습니다 😢</div>
      )}

      {/* 더 불러오기 버튼 */}
      {mockResponse.data.cursor.hasNext && (
        <div className="mt-6 flex justify-center">
          <button className="rounded-lg bg-green-500 px-6 py-2 text-white transition hover:bg-green-600">
            더 불러오기
          </button>
        </div>
      )}
    </div>
  );
}
