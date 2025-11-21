// src/pages/products/ItemCreatePage.tsx
import { ProductType } from '../../features/products/types/enum/product.type.enum';
import ProductCreateForm from '../../features/products/components/common/ProductCreateForm';

export default function ItemCreatePage() {
  return <ProductCreateForm fixedType={ProductType.ITEM} />;
}
