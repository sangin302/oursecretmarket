// src/features/products/components/ProductsLayout.tsx
import { NavLink, Outlet } from 'react-router-dom';
import { useProductsLayout } from '../hooks/useProductsLayout';
import SearchBox from './SearchBox';

export function ProductsLayoutFeature() {
  const {
    searchValue,
    isItemPage,
    showCategory,
    handleSearch,
    handleInputChange,
    handleCategoryChange,
  } = useProductsLayout();

  return (
    <div className="mx-auto max-w-6xl px-3 pt-[var(--navbar-h,64px)] md:px-4">
      {/* 검색창 */}
      <div className="mb-4 mt-2">
        <SearchBox
          value={searchValue}
          onChange={handleInputChange}
          onSubmit={handleSearch}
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
