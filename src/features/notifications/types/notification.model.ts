export type NotificationType = 'COMMENT' | 'MENTION' | 'TRADE';

export interface NotificationItem {
  id: number;
  title: string;
  type: NotificationType;
  boolRead: boolean;
  publisher: {
    id: number;
    nickname: string;
  };
  productId?: number;
  url?: string;
  readAt?: string | null;
  createdAt: string;
}

export interface NotificationListResponse {
  code: string;
  message: string;
  status: number;
  data: {
    notifications: NotificationItem[];
    hasNext: boolean;
    lastNotificationId: number;
  };
  timestamp: string;
}
