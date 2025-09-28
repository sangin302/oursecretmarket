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
  CreateCommentRequest,
  CommentsListParams,
  CommentsListResponse,
  Product,
  Deposit,
  AdvertisementProduct,
  AdvertisementProductsResponse,
  DepositsApiResponse,
  DepositsPaginationState,
  DepositsPaginationResponse,
  ItemListParams,
  ItemListState,
  ManitoListParams,
  ManitoListState,
  ItemDetailState,
  ProductSortBy,
  ProductOrder,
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
        `이미지 업로드에 실패했습니다: ${
          uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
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
function normalizeListProduct(raw: RawProduct): Product {
  return {
    productId: String(raw.productId),
    name: raw.name,
    text: '',
    price: raw.price,
    images: raw.thumbnailImage ? [raw.thumbnailImage] : [],
    thumbnailImage: raw.thumbnailImage,
    category: raw.category as ProductCategory,
    type: raw.type as ProductType,
    createdAt: raw.createdAt,
    boolSold: raw.boolSold,
    fromDate: raw.fromDate,
    toDate: raw.toDate,
  };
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
    // 마니또 전용 날짜 필드 추가
    fromDate: data.fromDate,
    toDate: data.toDate,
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

// 상품 검색
export async function searchProducts(params: {
  keyword?: string;
  category?: ProductCategory | string;
  type: ProductType | string;
  page?: number;
  size?: number;
  sortBy?: ProductSortBy;
  order?: ProductOrder;
}): Promise<ProductsListResponse> {
  const qp: Record<string, any> = {};
  if (params.keyword?.trim()) qp.keyword = params.keyword.trim();
  if (params.category && params.type !== 'MANITO') qp.category = params.category; // 마니또는 카테고리 제외
  qp.type = params.type; // type은 필수
  if (params.page != null) qp.page = params.page;
  if (params.size != null) qp.size = params.size;
  if (params.sortBy) qp.sortBy = params.sortBy;
  if (params.order) qp.order = params.order;

  const res = await GET<ProductsListResponse>('/api/products/search', { params: qp });
  if (!res) throw new Error('상품 검색 실패: 빈 응답');
  return res;
}

// 상세 조회
export async function getProductDetail(productId: string): Promise<ProductDetailResponse> {
  const url = `/api/products/${productId}`;

  try {
    const res = await GET<ProductDetailResponse>(url);
    if (!res) {
      console.error('상품 상세 조회 실패: 빈 응답', { productId });
      throw new Error('상품 상세 조회 실패: 빈 응답');
    }

    return res;
  } catch (error) {
    console.error('상품 상세 조회 에러:', {
      productId,
      url,
      error: error instanceof Error ? error.message : error,
      stack: error instanceof Error ? error.stack : undefined,
    });
    throw error;
  }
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
        `이미지 업로드에 실패했습니다: ${
          uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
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
): Promise<AdvertisementProductsResponse> {
  try {
    const res = await GET<AdvertisementProductsResponse>(`/api/advertisements/products/${type}`);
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
    const res = await POST(`/api/comments/${productId}`, request);
    if (!res) throw new Error('댓글 작성 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 작성 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

// 댓글 목록 조회
export async function getCommentsList(
  productId: string | number,
  params: CommentsListParams = {},
): Promise<CommentsListResponse> {
  try {
    // productId 유효성 검증
    const numericProductId = Number(productId);
    if (isNaN(numericProductId) || numericProductId <= 0) {
      throw new Error(`유효하지 않은 상품 ID: ${productId}`);
    }

    const qp: Record<string, any> = {
      page: params.page ?? 1,
      size: params.size ?? 20,
    };

    // 페이지네이션 파라미터 검증
    if (qp.page < 1) {
      throw new Error('페이지 번호는 1 이상이어야 합니다');
    }
    if (qp.size < 1 || qp.size > 100) {
      throw new Error('페이지 크기는 1-100 사이여야 합니다');
    }
    const res = await GET<any>(`/api/comments/${numericProductId}`, { params: qp });
    if (!res) throw new Error('댓글 목록 조회 실패: 빈 응답');
    return res;
  } catch (apiError: any) {
    console.error('댓글 목록 조회 API 호출 실패:', {
      productId,
      params,
      errorData: apiError?.response?.data,
      errorMessage: apiError?.message,
      status: apiError?.response?.status,
    });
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

function normalizeDeposits(resp: DepositsApiResponse): Deposit[] {
  return (resp?.data?.items ?? []).map((it) => ({
    id: String(it.id),
    nickname: it.nickName,
    imageUrl: it.imageUrl,
    amount: it.depositAmount,
    processed: it.boolProcessed,
    createdAt: it.createdAt,
  }));
}

async function fetchDepositsPage(productId: string, cursor?: string) {
  try {
    const qs = cursor ? `?cursor=${encodeURIComponent(cursor)}` : '';
    const res = await fetch(
      `${import.meta.env.VITE_BACK_URL}/products/item/${productId}/deposits${qs}`,
    );
    if (!res.ok) throw new Error('fetch fail');
    const json = (await res.json()) as DepositsApiResponse;
    return { items: normalizeDeposits(json), nextCursor: json?.data?.pageInfo?.nextCursor };
  } catch {
    // fallback to empty response if API fails
    if (cursor) return { items: [], nextCursor: undefined };
    return { items: [], nextCursor: undefined };
  }
}

export async function loadDepositsInitialPage(productId: string) {
  const { items, nextCursor } = await fetchDepositsPage(productId);
  const state: DepositsPaginationState = {
    pages: items.length ? [items] : [[]],
    uiPage: 1,
    nextCursor,
    loading: false,
  };
  return state;
}

export async function loadDepositsNextPage(
  productId: string,
  currentState: DepositsPaginationState,
) {
  if (!currentState.nextCursor || currentState.loading) return currentState;

  const { items, nextCursor } = await fetchDepositsPage(productId, currentState.nextCursor);

  if (!items.length) {
    return {
      ...currentState,
      nextCursor: undefined,
    };
  }

  return {
    ...currentState,
    pages: [...currentState.pages, items],
    nextCursor,
  };
}

export function calculateDepositsPaginationData(
  state: DepositsPaginationState,
): DepositsPaginationResponse {
  const allLoaded = state.pages.flat();
  const loadedUiPages = Math.ceil(allLoaded.length / 3);
  const hasMoreServer = Boolean(state.nextCursor);
  const totalPages = Math.max(1, loadedUiPages);

  const pageItems = (() => {
    if (!allLoaded.length) return [];
    const start = (state.uiPage - 1) * 3;
    return allLoaded.slice(start, start + 3);
  })();

  const hasPrev = state.uiPage > 1;
  const hasNext = state.uiPage < loadedUiPages || hasMoreServer;

  return {
    pageItems,
    allLoaded,
    currentPage: state.uiPage,
    totalPages,
    hasPrev,
    hasNext,
    loading: state.loading,
  };
}

const toInt = (v: string | null, fallback: number) => {
  const n = Number(v);
  return Number.isFinite(n) && n >= 1 ? n : fallback;
};

export async function loadItemListData(params: ItemListParams): Promise<ItemListState> {
  const q = params.q?.trim() ?? '';
  const category = params.category?.trim() ?? '';
  const currentPage = toInt(String(params.page), 1);
  const itemsPerPage = 16;

  try {
    // 실제 API 호출로 대체하거나 mock 데이터 사용
    // 현재는 빈 배열로 반환
    const items: Product[] = [];
    const adCards: AdvertisementProduct[] = [];
    const count = items.length;
    const totalPages = Math.ceil(count / itemsPerPage);

    return {
      items,
      adCards,
      count,
      currentPage,
      totalPages,
      query: q,
      category,
    };
  } catch (error) {
    console.error('상품 목록 로드 실패:', error);
    return {
      items: [],
      adCards: [],
      count: 0,
      currentPage: 1,
      totalPages: 1,
      query: q,
      category,
    };
  }
}

export async function loadManitoListData(params: ManitoListParams): Promise<ManitoListState> {
  const q = params.q?.trim() ?? '';
  const currentPage = toInt(String(params.page), 1);
  const itemsPerPage = 16;

  try {
    // 실제 API 호출로 대체하거나 mock 데이터 사용
    // 현재는 빈 배열로 반환
    const items: Product[] = [];
    const adCards: AdvertisementProduct[] = [];
    const count = items.length;
    const totalPages = Math.ceil(count / itemsPerPage);

    return {
      items,
      adCards,
      count,
      currentPage,
      totalPages,
      query: q,
    };
  } catch (error) {
    console.error('마니또 목록 로드 실패:', error);
    return {
      items: [],
      adCards: [],
      count: 0,
      currentPage: 1,
      totalPages: 1,
      query: q,
    };
  }
}

export function createInitialItemDetailState(): ItemDetailState {
  return {
    product: undefined,
    images: [],
    activeIdx: 0,
    tab: 'product',
    messages: [],
    draft: '',
  };
}

export function updateItemDetailState(
  state: ItemDetailState,
  updates: Partial<ItemDetailState>,
): ItemDetailState {
  const newState = { ...state, ...updates };

  // product가 변경되면 images도 업데이트
  if (updates.product) {
    newState.images = updates.product.images ?? [];
    newState.activeIdx = 0;
  }

  return newState;
}

export function addMessageToItemDetail(state: ItemDetailState, message: any): ItemDetailState {
  return {
    ...state,
    messages: [...state.messages, message],
    draft: '',
  };
}
