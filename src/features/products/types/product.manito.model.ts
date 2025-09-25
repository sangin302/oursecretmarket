// 마니또 생성 요청
export interface CreateManitoRequest {
    name: string;
    text: string;
    images: Array<File | string>;
    price: number;
    adTierId?: number;
    fromDate: string; // yyyy-MM-dd
    toDate: string; // yyyy-MM-dd
}

// 마니또 생성 응답
export interface CreateManitoResponse {
    code: string;
    message: string;
    status: number;
    data: {
        manitoId: number;
        name: string;
        text: string;
        images: string[];
        type: string;
        category: string;
        price: number;
        fromDate: string;
        toDate: string;
        adTierId?: number;
        createdAt: string;
    };
    timestamp: string;
}
