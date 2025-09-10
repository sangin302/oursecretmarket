// src/features/products/components/SearchBox.tsx
import React, { useState } from 'react';
import type { ProductCategory } from '../types/products.model';

type SearchCategory = {
  label: string;
  value: ProductCategory;
};

type SearchBoxProps = {
  value: string;
  onChange: (value: string) => void;
  onSubmit: (value: string) => void;
  onCategoryChange?: (category: ProductCategory) => void;
  showCategoryFilter?: boolean;
  placeholder?: string;
  className?: string;
};

const categories: SearchCategory[] = [
  { label: '전체', value: '' },
  { label: '학용품', value: '학용품' },
  { label: '의류', value: '의류' },
  { label: '취미', value: '취미' },
  { label: '미용', value: '미용' },
  { label: '도서', value: '도서' },
  { label: '기타', value: '기타' },
];

const SearchBox: React.FC<SearchBoxProps> = ({
  value,
  onChange,
  onSubmit,
  onCategoryChange,
  showCategoryFilter = true,
  placeholder = '검색어를 입력해주세요',
  className = '',
}) => {
  const [selectedCategory, setSelectedCategory] = useState<SearchCategory>(categories[0]);
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const handleSearch = () => {
    onSubmit(value);
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  };

  const handleCategorySelect = (category: SearchCategory) => {
    setSelectedCategory(category);
    setIsDropdownOpen(false);
    if (onCategoryChange) {
      onCategoryChange(category.value);
    }
  };

  return (
    <div
      className={`flex items-center rounded-full border border-gray-300 bg-white shadow-sm transition-shadow hover:shadow-md ${className}`}
    >
      {/* 검색 입력창 */}
      <div className="flex-1 px-4 py-3">
        <input
          type="text"
          value={value}
          onChange={(e) => onChange(e.target.value)}
          onKeyPress={handleKeyPress}
          placeholder={placeholder}
          className="w-full border-none bg-transparent text-sm text-gray-700 placeholder-gray-400 outline-none"
        />
      </div>

      {/* 카테고리 드롭다운 - 조건부 렌더링 */}
      {showCategoryFilter && (
        <>
          {/* 구분선 */}
          <div className="h-6 w-px bg-gray-300"></div>

          {/* 카테고리 드롭다운 */}
          <div className="relative">
            <button
              onClick={() => setIsDropdownOpen(!isDropdownOpen)}
              className="flex items-center gap-2 px-4 py-3 text-sm text-gray-700 transition-colors hover:text-gray-900"
            >
              <span>{selectedCategory.label}</span>
              <svg
                className={`h-4 w-4 transition-transform ${isDropdownOpen ? 'rotate-180' : ''}`}
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M19 9l-7 7-7-7"
                />
              </svg>
            </button>

            {/* 드롭다운 메뉴 */}
            {isDropdownOpen && (
              <div className="absolute right-0 top-full z-10 mt-2 w-32 rounded-lg border border-gray-200 bg-white shadow-lg">
                {categories.map((category) => (
                  <button
                    key={category.value}
                    onClick={() => handleCategorySelect(category)}
                    className={`w-full px-4 py-2 text-left text-sm transition-colors first:rounded-t-lg last:rounded-b-lg hover:bg-gray-50 ${
                      selectedCategory.value === category.value
                        ? 'bg-green-50 text-green-700'
                        : 'text-gray-700'
                    }`}
                  >
                    {category.label}
                  </button>
                ))}
              </div>
            )}
          </div>
        </>
      )}

      {/* 구분선 */}
      <div className="h-6 w-px bg-gray-300"></div>

      {/* 검색 버튼 */}
      <button
        onClick={handleSearch}
        className="rounded-full p-3 text-green-600 transition-colors hover:bg-green-50 hover:text-green-700"
      >
        <svg className="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={2}
            d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
          />
        </svg>
      </button>

      {/* 배경 클릭시 드롭다운 닫기 */}
      {isDropdownOpen && (
        <div className="fixed inset-0 z-0" onClick={() => setIsDropdownOpen(false)}></div>
      )}
    </div>
  );
};

export default SearchBox;
