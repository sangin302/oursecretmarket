// utils/s3.ts
import {
    S3Client,
    PutObjectCommand,
} from '@aws-sdk/client-s3';
import type { PutObjectCommandInput } from '@aws-sdk/client-s3';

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

// 업로드 함수
export const uploadToS3 = async (file: File): Promise<string> => {
    const fileName = `${Date.now()}_${file.name}`;
    const arrayBuffer = await file.arrayBuffer();
    const body = new Uint8Array(arrayBuffer);

    const params: PutObjectCommandInput = {
        Bucket: BUCKET_NAME,
        Key: fileName,
        Body: body,
        ContentType: file.type,
    };

    try {
        await s3.send(new PutObjectCommand(params));
        return `https://${BUCKET_NAME}.s3.${REGION}.amazonaws.com/${encodeURIComponent(fileName)}`;
    } catch (error) {
        console.error('S3 업로드 오류:', error);
        throw error;
    }
};
