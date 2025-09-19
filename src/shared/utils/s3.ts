// utils/s3.ts
import { S3Client, PutObjectCommand, type PutObjectCommandInput } from '@aws-sdk/client-s3';

const REGION = import.meta.env.VITE_S3_REGION;
const ACCESS_KEY_ID = import.meta.env.VITE_S3_ACCESS_KEY_ID;
const SECRET_ACCESS_KEY = import.meta.env.VITE_S3_SECRET_ACCESS_KEY;
const BUCKET_NAME = import.meta.env.VITE_S3_BUCKET_NAME;

const s3 = new S3Client({
  region: REGION,
  credentials: {
    accessKeyId: ACCESS_KEY_ID,
    secretAccessKey: SECRET_ACCESS_KEY,
  },
});

export const uploadToS3 = async (file: File, key?: string): Promise<string> => {
  if (!(file instanceof File)) throw new Error('업로드 대상이 File 객체가 아닙니다.');
  console.log(`BUCKET_NAME : ${BUCKET_NAME}`);
  console.log(`REGION : ${REGION}`);
  const keyName = key ?? `${Date.now()}_${file.name}`;
  const arrayBuffer = await file.arrayBuffer();
  const body = new Uint8Array(arrayBuffer);

  const params: PutObjectCommandInput = {
    Bucket: BUCKET_NAME,
    Key: keyName,
    Body: body,
    ContentType: file.type,
    CacheControl: 'no-cache',
  };

  try {
    await s3.send(new PutObjectCommand(params));
    console.log(`try BUCKET_NAME : ${BUCKET_NAME}`);
    console.log(`try REGION : ${REGION}`);
    return `https://${BUCKET_NAME}.s3.${REGION}.amazonaws.com/${encodeURIComponent(keyName)}`;
  } catch (error: any) {
    console.error('S3 업로드 상세 오류:', error);
    if (error instanceof TypeError && String(error.message).includes('Failed to fetch')) {
      throw new Error('S3 업로드 실패: CORS 설정을 확인해주세요.');
    }
    throw new Error(`S3 업로드 실패: ${error?.message ?? error}`);
  }
};
