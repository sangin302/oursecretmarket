// src/features/products/services/manito.service.ts
import { POST, GET, PUT } from '../../../shared/api/api';
import { uploadToS3, safeSegment, toPngFile } from '../../../shared/utils/s3';
import type { CreateManitoRequest, CreateManitoResponse, UpdateManitoRequest, UpdateManitoResponse } from '../types/product.manito.model';
import type { ProductDetailResponse } from '../types/products.model';

/** (File | string)[] → string[] (S3 URL) */
async function normalizeAndUploadManitoImages(
  items: Array<File | string>,
  opts: { name?: string },
): Promise<string[]> {
  console.log('🔍 normalizeAndUploadManitoImages 시작:', {
    itemsLength: items.length,
    itemsTypes: items.map((item, i) => ({
      index: i,
      type: item instanceof File ? 'File' : typeof item,
      name: item instanceof File ? item.name : item
    })),
    productName: opts.name
  });

  const urls: string[] = [];
  const nameSeg = safeSegment(String(opts.name ?? 'unnamed'));
  const ts = Date.now();

  for (let i = 0; i < items.length; i++) {
    const it = items[i];
    console.log(`🔍 처리 중 [${i}/${items.length}]:`, {
      type: it instanceof File ? 'File' : typeof it,
      value: it instanceof File ? `File(${it.name}, ${it.size}B)` : it
    });

    if (it instanceof File) {
      try {
        const pngFile = await toPngFile(it);
        const key = `product/manito/${nameSeg}-${ts}-${i}.png`;
        const uploadedUrl = await uploadToS3(pngFile, key);
        urls.push(uploadedUrl);
        console.log(`🔍 업로드 성공 [${i}]:`, uploadedUrl);
      } catch (error) {
        console.error(`🔍 업로드 실패 [${i}]:`, error);
        throw error;
      }
    } else if (typeof it === 'string') {
      urls.push(it);
      console.log(`🔍 문자열 URL 추가 [${i}]:`, it);
    } else {
      console.error(`🔍 지원하지 않는 타입 [${i}]:`, typeof it, it);
      throw new Error('지원하지 않는 이미지 입력 타입입니다.');
    }
  }

  console.log('🔍 normalizeAndUploadManitoImages 완료:', urls);
  return urls;
}

export async function createManito(
  createManitoRequest: CreateManitoRequest,
): Promise<CreateManitoResponse['data']> {
  console.log('🔍 createManito 함수 시작:', {
    requestName: createManitoRequest.name,
    imagesLength: createManitoRequest.images?.length || 0,
    imagesType: Array.isArray(createManitoRequest.images) ? 'array' : typeof createManitoRequest.images,
    images: createManitoRequest.images
  });

  // 이미지 처리
  if (Array.isArray(createManitoRequest.images)) {
    try {
      console.log('🔍 이미지 배열 처리 시작:', createManitoRequest.images.length, '개');
      const items = createManitoRequest.images as Array<File | string>;
      createManitoRequest.images = await normalizeAndUploadManitoImages(items, {
        name: createManitoRequest.name,
      });
      console.log('🔍 이미지 업로드 완료:', createManitoRequest.images);
    } catch (uploadError) {
      console.error('마니또 이미지 업로드/변환 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  } else {
    console.log('🔍 이미지가 배열이 아님:', typeof createManitoRequest.images);
  }

  // API 호출 - 마니또 전용 엔드포인트 사용
  try {
    console.log(`createManitoRequest : ${JSON.stringify(createManitoRequest)}`)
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
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'
        }`,
      );
    }
  }

  // API 호출 - 마니또 전용 엔드포인트 사용
  try {
    console.log(`🔍 마니또 수정 요청:`, {
      manitoId,
      payload: updateManitoRequest
    });
    const res = await PUT(`/api/manitos/${manitoId}`, updateManitoRequest);
    if (!res) throw new Error('마니또 수정 실패: 빈 응답');
    console.log(`🔍 마니또 수정 응답:`, res);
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
