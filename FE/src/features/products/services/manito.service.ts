// src/features/products/services/manito.service.ts
import { POST, GET, PUT } from '../../../shared/api/api';
import { uploadToS3, safeSegment, toPngFile } from '../../../shared/utils/s3';
import type {
  CreateManitoRequest,
  CreateManitoResponse,
  UpdateManitoRequest,
  UpdateManitoResponse,
} from '../types/product.manito.model';
import type { ProductDetailResponse } from '../types/products.model';

/** (File | string)[] → string[] (S3 URL) */
async function normalizeAndUploadManitoImages(
  items: Array<File | string>,
  opts: { name?: string },
): Promise<string[]> {
  const urls: string[] = [];
  const nameSeg = safeSegment(String(opts.name ?? 'unnamed'));
  const ts = Date.now();

  for (let i = 0; i < items.length; i++) {
    const it = items[i];
    if (it instanceof File) {
      try {
        const pngFile = await toPngFile(it);
        const key = `product/manito/${nameSeg}-${ts}-${i}.png`;
        const uploadedUrl = await uploadToS3(pngFile, key);
        urls.push(uploadedUrl);
      } catch (error) {
        console.error(`🔍 업로드 실패 [${i}]:`, error);
        throw error;
      }
    } else if (typeof it === 'string') {
      urls.push(it);
    } else {
      console.error(`🔍 지원하지 않는 타입 [${i}]:`, typeof it, it);
      throw new Error('지원하지 않는 이미지 입력 타입입니다.');
    }
  }

  return urls;
}

export async function createManito(
  createManitoRequest: CreateManitoRequest,
): Promise<CreateManitoResponse['data']> {
  // 이미지 처리
  if (Array.isArray(createManitoRequest.images)) {
    try {
      const items = createManitoRequest.images as Array<File | string>;
      createManitoRequest.images = await normalizeAndUploadManitoImages(items, {
        name: createManitoRequest.name,
      });
    } catch (uploadError) {
      console.error('마니또 이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${
          uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  } else {
    console.error('이미지가 배열이 아님:', typeof createManitoRequest.images);
    throw new Error('이미지가 배열이 아님');
  }

  // API 호출 - 마니또 전용 엔드포인트 사용
  try {
    const res = await POST('/api/manitos', createManitoRequest);
    if (!res) throw new Error('마니또 등록 실패: 빈 응답');
    return res as CreateManitoResponse['data'];
  } catch (apiError: any) {
    console.error('마니또 등록 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

export async function updateManito(
  manitoId: string,
  updateManitoRequest: UpdateManitoRequest,
): Promise<UpdateManitoResponse['data']> {
  // 이미지 처리
  if (Array.isArray(updateManitoRequest.images)) {
    try {
      const items = updateManitoRequest.images as Array<File | string>;
      updateManitoRequest.images = await normalizeAndUploadManitoImages(items, {
        name: updateManitoRequest.name,
      });
    } catch (uploadError) {
      console.error('마니또 이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${
          uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  }

  // API 호출 - 마니또 전용 엔드포인트 사용
  try {
    const res = await PUT(`/api/manitos/${manitoId}`, updateManitoRequest);
    if (!res) throw new Error('마니또 수정 실패: 빈 응답');
    return res as UpdateManitoResponse['data'];
  } catch (apiError: any) {
    console.error('마니또 수정 API 호출 실패:', apiError?.response?.data ?? apiError);
    throw apiError;
  }
}

export async function getManitoDetail(manitoId: string): Promise<ProductDetailResponse> {
  try {
    const res = await GET<ProductDetailResponse>(`/api/products/${manitoId}`);
    if (!res) {
      console.error('❌ 마니또 상세 조회 실패: 빈 응답', { manitoId });
      throw new Error('마니또 상세 조회 실패: 빈 응답');
    }
    return res;
  } catch (error) {
    console.error('❌ 마니또 상세 조회 에러:', {
      manitoId,
      error: error instanceof Error ? error.message : error,
    });
    throw error;
  }
}
