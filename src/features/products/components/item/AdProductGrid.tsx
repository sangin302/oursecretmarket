// src/features/products/components/item/AdProductGrid.tsx
import { useNavigate } from 'react-router-dom';
import { useCallback } from 'react';
import type { AdvertisementProduct } from '../../types/products.model';
import { ProductCard } from '../ProductCard';

interface AdProductGridProps {
  products: AdvertisementProduct[];
  loading?: boolean;
}

export default function AdProductGrid({ products, loading }: AdProductGridProps) {
  const navigate = useNavigate();

  const handleProductClick = useCallback(
    (productId: number) => {
      if (typeof productId === 'number' && !isNaN(productId)) {
        navigate(`/products/item/${productId}`);
      } else {
        console.error('Invalid productId:', productId);
      }
    },
    [navigate],
  );

  if (loading) {
    return (
      <div className="mb-6">
        <div className="mb-3 flex items-center gap-2">
          <div className="flex h-5 w-5 items-center justify-center rounded-full bg-yellow-400">
            <span className="text-xs font-bold text-white">AD</span>
          </div>
          <h2 className="text-lg font-bold text-gray-800">광고 상품</h2>
        </div>
        <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
          {[...Array(4)].map((_, idx) => (
            <div key={idx} className="aspect-square animate-pulse rounded-2xl bg-gray-200" />
          ))}
        </div>
      </div>
    );
  }

  if (!products.length) {
    return null;
  }

  return (
    <div className="mb-6">
      <div className="mb-3 flex items-center gap-2">
        <div className="flex h-5 w-5 items-center justify-center rounded-full bg-yellow-400">
          <span className="text-xs font-bold text-white">AD</span>
        </div>
        <h2 className="text-lg font-bold text-gray-800">광고 상품</h2>
      </div>
      <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
        {products.slice(0, 4).map((product) => (
          <div key={product.productId} className="relative">
            <ProductCard
              name={product.name}
              price={product.price}
              images={product.thumbnailImage ? [product.thumbnailImage] : []}
              onClick={() => handleProductClick(product.productId)}
              compact={true}
            />
            <div className="absolute right-2 top-2 rounded-full bg-yellow-400 px-2 py-1 text-xs font-bold text-white">
              AD
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
