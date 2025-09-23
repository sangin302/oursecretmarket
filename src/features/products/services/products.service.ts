// src/features/products/services/products.service.ts
import { GET, POST, DELETE, PUT } from '../../../shared/api/api';
import { uploadToS3, safeSegment, toPngFile } from '../../../shared/utils/s3';
import type { ProductCategory } from '../types/enum/product.category.enum';
import type { ProductType } from '../types/enum/product.type.enum';
import type {
  CreateProductRequest,
  CreateProductResponse,
  ProductsListParams,
  ProductsListResponse,
  ProductDetailResponse,
  RawProduct,
  UpdateProductRequest,
  UpdateProductResponse,
  DepositsResponse,
  CreateDepositRequest,
  SimilarProductsResponse,
  SellToDepositRequest,
  CancelDepositRequest,
  CancelDepositResponse,
  AdvertisementProductsResponse,
  CreateCommentRequest,
  CommentsListParams,
  CommentsListResponse,
} from '../types/products.model';

/** (File | string)[] → string[] (S3 URL) */
async function normalizeAndUploadImages(
  items: Array<File | string>,
  opts: { type?: ProductType | string; name?: string },
): Promise<string[]> {
  const urls: string[] = [];
  const typeSeg = String(opts.type ?? 'item').toLowerCase();
  const nameSeg = safeSegment(String(opts.name ?? 'unnamed'));
  const ts = Date.now();

  for (let i = 0; i < items.length; i++) {
    const it = items[i];
    if (it instanceof File) {
      const pngFile = await toPngFile(it);
      const key = `product/${typeSeg}/${nameSeg}-${ts}-${i}.png`;
      urls.push(await uploadToS3(pngFile, key));
    } else if (typeof it === 'string') {
      urls.push(it);
    } else {
      throw new Error('지원하지 않는 이미지 입력 타입입니다.');
    }
  }
  return urls;
}

export async function createProduct(
  createProductRequest: CreateProductRequest,
): Promise<CreateProductResponse> {
  // 이미지 처리: images 필드 처리
  if (Array.isArray(createProductRequest.images)) {
    try {
      const items = createProductRequest.images as Array<File | string>;
      createProductRequest.images = await normalizeAndUploadImages(items, {
        type: createProductRequest.type,
        name: createProductRequest.name,
      });
    } catch (uploadError) {
      console.error('이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  }

  // API 호출
  try {
    const res = await POST('/api/products', createProductRequest);
    if (!res) throw new Error('상품 등록 실패: 빈 응답');
    return res as CreateProductResponse;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

/** 목록 아이템 → Product 정규화 */
function normalizeListProduct(raw: RawProduct): RawProduct {
  return {
    productId: Number(raw.productId),
    name: raw.name,
    text: (raw as any).text ?? '',
    price: raw.price,
    imageUrl: raw.thumbnailImage ? [raw.thumbnailImage] : undefined,
    thumbnailImage: raw.thumbnailImage,
    category: raw.category as ProductCategory,
    type: raw.type as ProductType,
    createdAt: raw.createdAt,
    boolSold: (raw as any).boolSold,
    adTierId: raw.adTierId,
    // 필요 시 seller 등 추가 매핑
  } as RawProduct;
}

/** 상세 응답 data → Product 정규화 */
function normalizeProductDetailData(
  data: ProductDetailResponse['data'],
): ProductDetailResponse['data'] {
  const imageUrl = Array.isArray((data as any).images)
    ? ((data as any).images as string[])
    : Array.isArray((data as any).imageUrl)
      ? ((data as any).imageUrl as string[])
      : [];

  return {
    productId: Number(data.productId),
    name: data.name,
    text: data.text,
    price: Number(data.price),
    images: imageUrl,
    type: data.type as ProductType,
    category: (data.category ?? '') as ProductCategory,
    createdAt: data.createdAt,
    updatedAt: data.updatedAt ?? data.createdAt,
    seller: {
      userId: data.seller.userId,
      nickname: data.seller.nickname,
      grade: data.seller.grade,
      className: data.seller.className,
      profileImage: data.seller.profileImage,
    },
    boolSold: data.boolSold ?? false,
  };
}

// 목록 조회
export async function listProductsByType(
  pathType: ProductType,
  params: ProductsListParams,
): Promise<ProductsListResponse> {
  const qp: Record<string, any> = {};
  if (params.page != null) qp.page = params.page;
  if (params.size != null) qp.size = params.size;
  if (params.category) qp.category = params.category;
  if (params.sortBy) qp.sortBy = params.sortBy;
  if (params.order) qp.order = params.order;

  const res = await GET<ProductsListResponse>(`/api/products/list/${pathType}`, { params: qp });
  if (!res) throw new Error('상품 목록 조회 실패: 빈 응답');
  return res;
}

// 상세 조회
export async function getProductDetail(productId: string): Promise<ProductDetailResponse> {
  const res = await GET<ProductDetailResponse>(`/api/products/${productId}`);
  if (!res) throw new Error('상품 상세 조회 실패: 빈 응답');
  return res;
}
export const ProductsNormalizer = {
  fromList: normalizeListProduct,
  fromDetail: normalizeProductDetail,
};

// 상세 정규화 (외부 노출)
export function normalizeProductDetail(
  data: ProductDetailResponse['data'],
): ProductDetailResponse['data'] {
  return normalizeProductDetailData(data);
}

// 수정
export async function updateProduct(
  productId: string,
  updateProductRequest: UpdateProductRequest,
): Promise<UpdateProductResponse> {
  if (Array.isArray(updateProductRequest.images)) {
    try {
      const items = updateProductRequest.images as Array<File | string>;
      updateProductRequest.images = await normalizeAndUploadImages(items, {
        type: updateProductRequest.type,
        name: updateProductRequest.name,
      });
    } catch (uploadError) {
      console.error('이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  }

  try {
    const res = await PUT(`/api/products/${productId}`, updateProductRequest);
    if (!res) throw new Error('상품 수정 실패: 빈 응답');
    return res as UpdateProductResponse;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 삭제
export async function deleteProduct(productId: string): Promise<any> {
  const res = await DELETE(`/api/products/${productId}`);
  if (!res) throw new Error('상품 삭제 실패: 빈 응답');
  return res;
}

// 예치금 목록 조회
export async function getProductDeposits(
  productId: string,
  params: { page?: number; size?: number } = {},
): Promise<DepositsResponse> {
  try {
    const qp: Record<string, any> = {};
    if (params.page != null) qp.page = params.page;
    if (params.size != null) qp.size = params.size;
    const res = await GET<DepositsResponse>(`/api/products/${productId}/deposits`, { params: qp });
    if (!res) throw new Error('예치금 목록 조회 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 예치금 제출
export async function createDeposit(request: CreateDepositRequest): Promise<any> {
  try {
    const res = await POST('/api/deposits', request);
    if (!res) throw new Error('예치금 제출 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 판매하기
export async function sellToDeposit(request: SellToDepositRequest): Promise<any> {
  try {
    const res = await POST('/api/deposits/complete', request);
    if (!res) throw new Error('판매하기 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 유사 상품 조회
export async function getSimilarProducts(productId: string): Promise<SimilarProductsResponse> {
  try {
    const res = await GET<SimilarProductsResponse>(`/api/products/${productId}/similar`);
    if (!res) throw new Error('유사 상품 조회 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 예치금 취소
export async function cancelDeposit(request: CancelDepositRequest): Promise<CancelDepositResponse> {
  try {
    const res = await DELETE(`/api/deposits/${request.depositId}`);
    if (!res) throw new Error('예치금 취소 실패: 빈 응답');
    return res as CancelDepositResponse;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 광고 상품 조회
export async function getAdvertisementProducts(
  type: ProductType,
): Promise<any> {
  try {
    console.log(`getAdvertisementProducts type: ${type}`)
    const res = await GET<any>(`/api/advertisements/products/${type}`);
    console.log(`getAdvertisementProducts : ${JSON.stringify(res)}`)
    if (!res) throw new Error('광고 상품 조회 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('광고 상품 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 댓글 작성
export async function createComment(
  productId: string,
  request: CreateCommentRequest,
): Promise<any> {
  try {
    console.log(`createComment request: ${JSON.stringify(request)}`);
    const res = await POST(`/api/comments/${productId}`, request);
    console.log(`createComment : ${JSON.stringify(res)}`);
    if (!res) throw new Error('댓글 작성 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 작성 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 댓글 목록 조회
export async function getCommentsList(
  productId: string,
  params: CommentsListParams = {},
): Promise<CommentsListResponse> {
  try {
    const qp: Record<string, any> = {};
    if (params.page != null) qp.page = params.page;
    if (params.size != null) qp.size = params.size;

    const res = await GET<CommentsListResponse>(`/api/comments/${productId}`, { params: qp });
    console.log(`res : ${JSON.stringify(res)}`);
    if (!res) throw new Error('댓글 목록 조회 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 목록 조회 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 댓글 수정
export async function updateComment(commentId: number, content: string): Promise<any> {
  try {
    const res = await PUT(`/api/comments/${commentId}`, { content });
    if (!res) throw new Error('댓글 수정 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 수정 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 댓글 삭제
export async function deleteComment(commentId: number): Promise<any> {
  try {
    const res = await DELETE(`/api/comments/${commentId}`);
    if (!res) throw new Error('댓글 삭제 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 삭제 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}
