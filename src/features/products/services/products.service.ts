// src/features/products/services/products.service.ts
import { post } from '../../../shared/api/api';
import { uploadToS3 } from '../../../shared/utils/s3';
import type { CreateProductRequest, CreateProductResponse } from '../types/products.model';

export async function createProduct(
  createProductRequest: CreateProductRequest,
): Promise<CreateProductResponse> {
  // 이미지 처리 로직 개선
  if (createProductRequest.images && Array.isArray(createProductRequest.images)) {
    try {
      const uploadPromises: Promise<string>[] = [];

      // 각 아이템을 확인하고 File인 경우에만 업로드
      for (const item of createProductRequest.images) {
        if (item instanceof File) {
          console.log('파일 업로드 시작:', item.name, 'Type:', item.type, 'Size:', item.size);
          uploadPromises.push(uploadToS3(item));
        } else if (typeof item === 'string') {
          // 이미 URL인 경우 그대로 사용
          uploadPromises.push(Promise.resolve(item));
        } else {
          console.warn('지원하지 않는 이미지 타입:', typeof item, item);
        }
      }

      if (uploadPromises.length === 0) {
        createProductRequest.images = '';
      } else {
        // 모든 업로드 완료 대기
        const uploadedUrls = await Promise.all(uploadPromises);
        console.log('모든 이미지 업로드 완료:', uploadedUrls);

        // URL 배열을 콤마로 구분된 문자열로 변환
        createProductRequest.images = uploadedUrls.join(',');
      }
    } catch (uploadError) {
      console.error('이미지 업로드 프로세스 실패:', uploadError);
      throw new Error(
        `이미지 업로드에 실패했습니다: ${uploadError instanceof Error ? uploadError.message : '알 수 없는 오류'}`,
      );
    }
  }

  try {
    const res = await post('/api/products', createProductRequest);

    if (!res.ok) {
      const msg = await res.text().catch(() => '');
      throw new Error(`상품 등록 실패: ${res.status} ${msg}`);
    }

    const json = await res.json().catch(() => ({}) as any);
    return json as CreateProductResponse;
  } catch (apiError) {
    console.error('API 호출 실패:', apiError);
    throw apiError;
  }
}
