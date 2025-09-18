// src/features/auth/types/user.model.ts
export type UserSummaryApi = {
    name?: string;
    email?: string;
    nickname: string;
    grade?: number;
    ssal: number;
    class_name?: string;
    image_url?: string;
    accumulatedSsal?: number;
    quiz_streak?: number;
    school_name?: string;
    school_city?: string;
    school_students_num?: number;
    school_total_tax?: number;
};

export interface UserSummary {
    nickname: string;
    ssal: number;
}
