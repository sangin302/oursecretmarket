// src/shared/utils/s3.ts
import { S3Client, PutObjectCommand, type PutObjectCommandInput } from '@aws-sdk/client-s3';

// 환경 변수
const REGION = import.meta.env.VITE_S3_REGION;
const ACCESS_KEY_ID = import.meta.env.VITE_S3_ACCESS_KEY_ID;
const SECRET_ACCESS_KEY = import.meta.env.VITE_S3_SECRET_ACCESS_KEY;
const BUCKET_NAME = import.meta.env.VITE_S3_BUCKET_NAME;

// S3 클라이언트 생성
const s3 = new S3Client({
  region: REGION,
  credentials: {
    accessKeyId: ACCESS_KEY_ID,
    secretAccessKey: SECRET_ACCESS_KEY,
  },
});

// 업로드 함수 - File 타입 체크 추가
export const uploadToS3 = async (file: File): Promise<string> => {
  if (!(file instanceof File)) {
    throw new Error('업로드 대상이 File 객체가 아닙니다.');
  }

  const fileName = `${Date.now()}_${file.name}`;

  try {
    if (typeof file.arrayBuffer !== 'function') {
      throw new Error('File.arrayBuffer() 메소드를 사용할 수 없습니다.');
    }

    const arrayBuffer = await file.arrayBuffer();
    const body = new Uint8Array(arrayBuffer);

    const params: PutObjectCommandInput = {
      Bucket: BUCKET_NAME,
      Key: fileName,
      Body: body,
      ContentType: file.type,
      CacheControl: 'no-cache',
    };

    const command = new PutObjectCommand(params);
    await s3.send(command);

    const url = `https://${BUCKET_NAME}.s3.${REGION}.amazonaws.com/${encodeURIComponent(fileName)}`;
    return url;
  } catch (error) {
    if (error instanceof TypeError && error.message.includes('Failed to fetch')) {
      throw new Error('S3 업로드 실패: CORS 설정을 확인해주세요.');
    } else if (error instanceof Error && error.message.includes('arrayBuffer')) {
      throw new Error('파일 처리 실패: 지원하지 않는 파일 형식입니다.');
    } else {
      throw new Error(`S3 업로드 실패: ${error}`);
    }
  }
};
