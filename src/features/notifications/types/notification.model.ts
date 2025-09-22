export type NotificationType = 'COMMENT' | 'MENTION' | 'TRADE';

export interface NotificationItem {
  notificationId: number;
  notificationType: NotificationType;
  title: string;
  productId?: number;
  publisherId?: number;
  receiverId?: number;
  url?: string;
  createdAt: string;
  isRead?: boolean;
  readAt?: string | null;
}

export interface NotificationListResponse {
  code: string;
  message: string;
  status: number;
  data: NotificationItem[];
  timestamp: string;
}
