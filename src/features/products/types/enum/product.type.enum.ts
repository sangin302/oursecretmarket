export const ProductType = {
  ITEM: 'ITEM',
  MANITO: 'MANITO',
};

export type ProductType = (typeof ProductType)[keyof typeof ProductType];
