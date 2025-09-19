// src/features/products/services/products.service.ts
import { GET, POST } from '../../../shared/api/api';
import { uploadToS3 } from '../../../shared/utils/s3';
import type { ProductCategory } from '../types/enum/product.category.enum';
import type { ProductType } from '../types/enum/product.type.enum';
import type {
  CreateProductRequest,
  CreateProductResponse,
  Product,
  ProductsListParams,
  ProductsListResponse,
  ProductDetailResponse,
  RawProduct,
} from '../types/products.model';

/** S3 키/파일명에 쓸 안전한 세그먼트 */
function safeSegment(s: string) {
  return (
    (s || '')
      .trim()
      // eslint-disable-next-line no-control-regex
      .replace(/[/\\?#%\u0000-\u001F%]+/g, '-') // 위험 문자 제거
      .replace(/\s+/g, '-') // 공백 → 하이픈
      .replace(/-+/g, '-') // 하이픈 중복 축소
      .replace(/^-|-$/g, '')
  ); // 양끝 하이픈 제거
}

async function toPngFile(file: File): Promise<File> {
  if (!(file instanceof File)) {
    throw new Error('파일 타입이 유효하지 않습니다.');
  }
  if (!file.type.startsWith('image/')) {
    throw new Error(`이미지 파일만 업로드할 수 있습니다. (현재: ${file.type || 'unknown'})`);
  }
  if (file.type === 'image/png') return file;

  const blobUrl = URL.createObjectURL(file);
  try {
    let width = 0;
    let height = 0;
    let draw: (ctx: CanvasRenderingContext2D) => void;

    if ('createImageBitmap' in window) {
      const bmp = await createImageBitmap(file);
      width = bmp.width;
      height = bmp.height;
      draw = (ctx) => ctx.drawImage(bmp, 0, 0);
    } else {
      const img = await new Promise<HTMLImageElement>((resolve, reject) => {
        const i = new Image();
        i.onload = () => resolve(i);
        i.onerror = reject;
        i.src = blobUrl;
      });
      width = img.width;
      height = img.height;
      draw = (ctx) => ctx.drawImage(img, 0, 0);
    }

    const canvas = document.createElement('canvas');
    canvas.width = width;
    canvas.height = height;
    const ctx = canvas.getContext('2d');
    if (!ctx) throw new Error('캔버스 컨텍스트 생성 실패');

    draw(ctx);

    const pngBlob: Blob = await new Promise((resolve, reject) => {
      canvas.toBlob((b) => (b ? resolve(b) : reject(new Error('PNG 변환 실패'))), 'image/png');
    });

    const base = file.name.replace(/\.[^.]+$/, ''); // 확장자 제거
    const pngFile = new File([pngBlob], `${base}.png`, { type: 'image/png' });
    return pngFile;
  } finally {
    URL.revokeObjectURL(blobUrl);
  }
}

export async function createProduct(
  createProductRequest: CreateProductRequest,
): Promise<CreateProductResponse> {
  // ── 이미지 처리 (File → PNG 변환 → S3 업로드)
  if (createProductRequest.images && Array.isArray(createProductRequest.images)) {
    try {
      const uploadPromises: Promise<string>[] = [];
      const typeSeg = String(createProductRequest.type || 'item').toLowerCase();
      const nameSeg = safeSegment(String(createProductRequest.name || 'unnamed'));

      for (const item of createProductRequest.images) {
        if (item instanceof File) {
          const pngFile = await toPngFile(item);
          const key = `product/${typeSeg}/${nameSeg}.png`;
          uploadPromises.push(uploadToS3(pngFile, key));
        } else if (typeof item === 'string') {
          uploadPromises.push(Promise.resolve(item));
        } else {
          throw new Error('지원하지 않는 이미지 입력 타입입니다.');
        }
      }

      createProductRequest.images =
        uploadPromises.length > 0 ? await Promise.all(uploadPromises) : [];
    } catch (uploadError) {
      console.error('이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'}`,
      );
    }
  }

  // ── API 호출
  try {
    const res = await POST('/api/products', createProductRequest);
    if (!res) {
      throw new Error('상품 등록 실패: 빈 응답');
    }
    return res as CreateProductResponse;
  } catch (apiError: any) {
    console.error('API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}
function normalize(r: RawProduct): Product {
  return {
    id: String(r.productId),
    name: r.name,
    text: '', // API 응답에 없으므로 빈 문자열
    price: r.price,
    imageUrl: r.thumbnailImage ? [r.thumbnailImage] : undefined,
    category: r.category as ProductCategory,
    type: r.type as ProductType,
    createdAt: r.createdAt,
    updatedAt: r.createdAt, // API 응답에 updatedAt이 없으므로 createdAt 사용
    userId: '', // API 응답에 userId가 없으므로 빈 문자열
    boolSold: r.boolSold,
  };
}

// 상품 목록 조회 함수
export async function listProductsByType(
  pathType: ProductType,
  params: ProductsListParams,
): Promise<ProductsListResponse> {
  const qp: Record<string, any> = {};
  if (params.page) qp.page = params.page;
  if (params.size) qp.size = params.size;
  if (params.category) qp.category = params.category;
  if (params.sortBy) qp.sortBy = params.sortBy;
  if (params.order) qp.order = params.order;
  const res = await GET<ProductsListResponse>(`/api/products/list/${pathType}`, { params: qp });
  if (!res) throw new Error('상품 목록 조회 실패: 빈 응답');
  return res;
}

// 상품 상세 조회 함수
export async function getProductDetail(productId: string): Promise<ProductDetailResponse> {
  const res = await GET<ProductDetailResponse>(`/api/products/${productId}`);
  if (!res) throw new Error('상품 상세 조회 실패: 빈 응답');
  return res;
}

// 상품 상세 데이터 정규화 함수
export function normalizeProductDetail(data: ProductDetailResponse['data']): Product {
  return {
    id: String(data.id),
    name: data.name,
    text: data.text,
    price: data.price,
    imageUrl: Array.isArray(data.imageUrl) ? data.imageUrl : undefined,
    category: data.category as ProductCategory,
    type: data.type as ProductType,
    createdAt: data.createdAt,
    updatedAt: data.updatedAt,
    userId: String(data.userId),
    boolSold: data.boolSold,
  };
}

export const ProductsNormalizer = { normalize };
