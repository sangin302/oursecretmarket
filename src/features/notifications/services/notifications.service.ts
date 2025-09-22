import { GET } from '../../../shared/api/api';
import type { NotificationListResponse } from '../types/notification.model';

export async function fetchNotifications(): Promise<NotificationListResponse> {
  return GET<NotificationListResponse>('/api/notifications');
}

export function createNotificationEventSource(): EventSource {
  const url = GET<string>('/api/notifications/streams');
  return new EventSource(url.toString(), { withCredentials: true });
}
