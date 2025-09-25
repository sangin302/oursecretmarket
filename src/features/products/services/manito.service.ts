// src/features/products/services/manito.service.ts
import { POST } from '../../../shared/api/api';
import { uploadToS3, safeSegment, toPngFile } from '../../../shared/utils/s3';
import type { CreateManitoRequest, CreateManitoResponse } from '../types/product.manito.model';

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
      const pngFile = await toPngFile(it);
      const key = `product/manito/${nameSeg}-${ts}-${i}.png`;
      urls.push(await uploadToS3(pngFile, key));
    } else if (typeof it === 'string') {
      urls.push(it);
    } else {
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
