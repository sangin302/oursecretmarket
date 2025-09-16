import { ProductType } from '../../features/products/types/enum/product.type.enum';
import ProductCreateForm from '../../features/products/components/common/ProductCreateForm';

export default function ManitoCreatePage() {
  return <ProductCreateForm fixedType={ProductType.MANITO} />;
}
