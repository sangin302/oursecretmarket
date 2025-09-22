import { create } from 'zustand';
import type { NotificationItem } from '../types/notification.model';
import {
  createNotificationEventSource,
  fetchNotifications,
} from '../services/notifications.service';

export type NotificationStreamStatus = 'idle' | 'connecting' | 'connected' | 'error';

type NotificationState = {
  notifications: NotificationItem[];
  unreadTradeCount: number;
  status: NotificationStreamStatus;
  lastEventAt?: string;
  connect: () => void;
  disconnect: () => void;
  loadInitial: () => Promise<void>;
  reset: () => void;
};

let eventSource: EventSource | null = null;
let reconnectTimer: ReturnType<typeof setTimeout> | null = null;
const RECONNECT_DELAY_MS = 5000;

function clearReconnectTimer() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
}

export const useNotificationStore = create<NotificationState>((set, get) => ({
  notifications: [],
  unreadTradeCount: 0,
  status: 'idle',
  async loadInitial() {
    try {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        set({ notifications: [], unreadTradeCount: 0 });
        return;
      }

      const response = await fetchNotifications();
      const items = response.data ?? [];
      const unreadTrade = items.filter((item) => {
        if (item.notificationType !== 'TRADE') return false;
        if (item.isRead === false) return true;
        if (item.isRead === undefined) {
          return item.readAt == null;
        }
        return false;
      });

      set({
        notifications: items,
        unreadTradeCount: unreadTrade.length,
      });
    } catch (error) {
      console.error('알림 목록 조회 실패:', error);
    }
  },
  connect() {
    const token = localStorage.getItem('accessToken');
    if (!token) {
      return;
    }
    if (eventSource) {
      return;
    }

    clearReconnectTimer();
    set({ status: 'connecting' });

    try {
      eventSource = createNotificationEventSource();
    } catch (error) {
      console.error('알림 SSE 연결 생성 실패:', error);
      set({ status: 'error' });
      scheduleReconnect();
      return;
    }

    eventSource.onopen = () => {
      set({ status: 'connected' });
    };

    eventSource.onmessage = (event) => {
      if (!event?.data) return;
      try {
        const payload = JSON.parse(event.data);
        if (!payload || typeof payload !== 'object') return;
        if (payload.type === 'heartbeat') {
          set({ lastEventAt: new Date().toISOString() });
          return;
        }
        if (payload.type !== 'trade_completed_notification') return;
        const raw = payload.data ?? {};
        if (!raw || typeof raw !== 'object') return;

        const newNotification: NotificationItem = {
          notificationId: Number(raw.notificationId ?? Date.now()),
          notificationType: 'TRADE',
          title: String(raw.title ?? ''),
          productId: raw.productId ? Number(raw.productId) : undefined,
          publisherId: raw.publisherId ? Number(raw.publisherId) : undefined,
          receiverId: raw.receiverId ? Number(raw.receiverId) : undefined,
          url: raw.url ? String(raw.url) : undefined,
          createdAt: String(raw.createdAt ?? new Date().toISOString()),
          isRead: false,
          readAt: null,
        };

        set((state) => {
          const alreadyExists = state.notifications.some(
            (item) => item.notificationId === newNotification.notificationId,
          );

          const notifications = alreadyExists
            ? state.notifications
            : [newNotification, ...state.notifications];

          return {
            notifications,
            unreadTradeCount: alreadyExists ? state.unreadTradeCount : state.unreadTradeCount + 1,
            lastEventAt: newNotification.createdAt,
          };
        });
      } catch (parseError) {
        console.error('알림 SSE 데이터 파싱 실패:', parseError);
      }
    };

    eventSource.onerror = (err) => {
      console.error('알림 SSE 오류:', err);
      if (eventSource) {
        eventSource.close();
        eventSource = null;
      }
      set({ status: 'error' });
      scheduleReconnect();
    };
  },
  disconnect() {
    clearReconnectTimer();
    if (eventSource) {
      eventSource.close();
      eventSource = null;
    }
    set({ status: 'idle' });
  },
  reset() {
    get().disconnect();
    set({ notifications: [], unreadTradeCount: 0, status: 'idle', lastEventAt: undefined });
  },
}));

function scheduleReconnect() {
  clearReconnectTimer();
  reconnectTimer = setTimeout(() => {
    const { connect } = useNotificationStore.getState();
    connect();
  }, RECONNECT_DELAY_MS);
}
