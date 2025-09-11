// src/features/products/components/SearchBox.tsx
import React, { useState } from 'react';
import type { ProductCategory } from '../types/products.model';
import { DropdownSelect, type Option } from '../../../components/blocks/DropdownSelect';

type SearchBoxProps = {
  value: string;
  onChange: (value: string) => void;
  onSubmit: (value: string) => void;
  // ✅ '전체'(빈값)도 전달할 수 있도록 옵셔널 인자로 변경
  onCategoryChange?: (category?: ProductCategory) => void;
  showCategoryFilter?: boolean;
  placeholder?: string;
  className?: string;
};

// DropdownSelect 옵션 (빈 문자열 = 전체)
const categoryOptions: Option[] = [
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
  // ✅ DropdownSelect는 문자열 value를 사용
  const [selectedCategory, setSelectedCategory] = useState<string>('');

  const handleSearch = () => {
    onSubmit(value);
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') handleSearch();
  };

  const handleCategorySelect = (v: string) => {
    setSelectedCategory(v);
    // 빈 문자열이면 카테고리 해제
    if (!v) onCategoryChange?.(undefined);
    else onCategoryChange?.(v as ProductCategory);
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
          onKeyDown={handleKeyDown}
          placeholder={placeholder}
          className="w-full border-none bg-transparent text-sm text-gray-700 placeholder-gray-400 outline-none"
        />
      </div>

      {/* 카테고리 드롭다운 (DropdownSelect로 교체) */}
      {showCategoryFilter && (
        <>
          {/* <div className="h-6 w-px bg-gray-300" /> */}
          <DropdownSelect
            options={categoryOptions}
            value={selectedCategory}
            onChange={handleCategorySelect}
            className="px-2 py-1"
            menuClassName=""
          />
        </>
      )}

      {/* 구분선 */}
      {/* <div className="h-6 w-px bg-gray-300" /> */}

      {/* 검색 버튼 */}
      <button
        onClick={handleSearch}
        className="rounded-full p-3 text-green-600 transition-colors hover:bg-green-50 hover:text-green-700"
        aria-label="검색"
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
    </div>
  );
};

export default SearchBox;
