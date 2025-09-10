// src/features/products/hooks/useProducts.ts
import { useEffect, useState } from 'react';
import { fetchProductsByType } from '../services/products.api';
import type { Product } from '../types/products.model';
import { ProductType } from '../types/enum/product.type.enum';

export function useProducts(type: ProductType, q?: string, sort?: 'created' | 'price' | 'updated') {
  const [items, setItems] = useState<Product[]>([]);
  const [loading, setLoading] = useState(false);
  const [hasNext, setHasNext] = useState(false);

  useEffect(() => {
    let alive = true;
    (async () => {
      setLoading(true);
      try {
        const data = await fetchProductsByType(type, { q, sort });
        if (!alive) return;
        setItems(data.products ?? []);
        setHasNext(Boolean(data.cursor?.hasNext));
      } finally {
        if (alive) setLoading(false);
      }
    })();
    return () => {
      alive = false;
    };
  }, [type, q, sort]);

  return { items, loading, hasNext };
}
