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

/** S3 키/파일명에 쓸 안전한 세그먼트 */
export function safeSegment(s: string): string {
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

export async function toPngFile(file: File): Promise<File> {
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
