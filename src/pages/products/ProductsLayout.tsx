// src/pages/products/ProductsLayout.tsx
import { NavLink, Outlet, useSearchParams, useLocation } from 'react-router-dom';
import { useState, useEffect } from 'react';
import SearchBox from '../../features/products/components/SearchBox';
import type { ProductCategory } from '../../features/products/types/products.model';

export default function ProductsLayout() {
  const [params, setParams] = useSearchParams();
  const location = useLocation();
  const q = params.get('q') ?? '';

  // 검색 입력을 위한 로컬 상태
  const [searchValue, setSearchValue] = useState(q);

  // URL의 q 파라미터가 변경되면 로컬 상태 동기화
  useEffect(() => {
    setSearchValue(q);
  }, [q]);

  // 현재 경로에 따라 장터 페이지 판별
  const isItemPage = location.pathname.includes('/item');
  const showCategory = isItemPage;

  const setWith = (updater: (prev: URLSearchParams) => void) => {
    setParams((prev) => {
      const sp = new URLSearchParams(prev);
      updater(sp);
      return sp;
    });
  };

  // 검색 실행 (Enter 키나 버튼 클릭시만)
  const handleSearch = (value: string) => {
    setWith((sp) => {
      if (value.trim()) {
        sp.set('q', value.trim());
      } else {
        sp.delete('q');
      }
      // 검색 시 페이지를 1로 리셋
      sp.delete('page');
      sp.delete('cursor');
    });
  };

  // 검색 입력 변경 (타이핑 중)
  const handleInputChange = (value: string) => {
    setSearchValue(value); // 로컬 상태만 업데이트
  };

  // 카테고리 변경
  const handleCategoryChange = (c: ProductCategory) => {
    setWith((sp) => {
      if (c) {
        sp.set('category', c);
      } else {
        sp.delete('category');
      }
      // 카테고리 변경 시 페이지를 1로 리셋
      sp.delete('page');
      sp.delete('cursor');
    });
  };

  return (
    <div className="mx-auto max-w-6xl px-3 md:px-4">
      {/* 검색창 */}
      <div className="mb-4 mt-2">
        <SearchBox
          value={searchValue} // 로컬 상태 사용
          onChange={handleInputChange} // 타이핑 중에는 로컬 상태만 변경
          onSubmit={handleSearch} // 실제 검색은 Enter/버튼 클릭시만
          showCategoryFilter={showCategory}
          onCategoryChange={handleCategoryChange}
          placeholder={isItemPage ? '장터에서 검색해보세요' : '마니또에서 검색해보세요'}
          className="w-full"
        />
      </div>

      {/* 내부 탭 (라우트 전환) */}
      <div className="flex border-b">
        <NavLink
          to="/products/item"
          end
          className={({ isActive }) =>
            `flex-1 border-b-2 py-2 text-center transition ${
              isActive
                ? 'border-green-600 font-semibold text-green-600'
                : 'border-transparent text-gray-500 hover:text-green-500'
            }`
          }
        >
          장터
        </NavLink>
        <NavLink
          to="/products/manito"
          className={({ isActive }) =>
            `flex-1 border-b-2 py-2 text-center transition ${
              isActive
                ? 'border-green-600 font-semibold text-green-600'
                : 'border-transparent text-gray-500 hover:text-green-500'
            }`
          }
        >
          마니또
        </NavLink>
      </div>

      {/* 각 페이지 컨텐츠 */}
      <div className="py-6">
        <Outlet />
      </div>
    </div>
  );
}
