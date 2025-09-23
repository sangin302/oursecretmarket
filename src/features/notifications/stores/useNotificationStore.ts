import { create } from 'zustand';
import type { NotificationItem, NotificationType } from '../types/notification.model';
import { createNotificationStream, fetchNotifications } from '../services/notifications.service';

export type NotificationStreamStatus = 'idle' | 'connecting' | 'connected' | 'error';

type NotificationState = {
  notifications: NotificationItem[];
  unreadCount: number;
  hasNext: boolean;
  lastNotificationId?: number;
  status: NotificationStreamStatus;
  lastEventAt?: string;
  connect: () => void;
  disconnect: () => void;
  loadInitial: () => Promise<void>;
  markAsRead: (notificationId: number) => void;
  reset: () => void;
};

let eventSource: EventSource | null = null;
let streamConnection: { close: () => void } | null = null;
let reconnectTimer: ReturnType<typeof setTimeout> | null = null;
let reconnectAttempts = 0;
const MAX_RECONNECT_ATTEMPTS = 10;
const INITIAL_RECONNECT_DELAY_MS = 1000;
const MAX_RECONNECT_DELAY_MS = 30000;

function clearReconnectTimer() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
}

export const useNotificationStore = create<NotificationState>((set, get) => ({
  notifications: [],
  unreadCount: 0,
  hasNext: false,
  lastNotificationId: undefined,
  status: 'idle',
  async loadInitial() {
    try {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        set({ notifications: [], unreadCount: 0, hasNext: false, lastNotificationId: undefined });
        return;
      }

      const response = await fetchNotifications();
      console.log(`useNotificationStore loadInitial response: ${JSON.stringify(response)}`);
      const { notifications, hasNext, lastNotificationId } = response.data;

      const unreadCount = notifications.filter((item) => !item.boolRead).length;

      set({
        notifications,
        unreadCount,
        hasNext,
        lastNotificationId,
      });
    } catch (error) {
      console.error('알림 목록 조회 실패:', error);
    }
  },
  markAsRead(notificationId: number) {
    set((state) => ({
      notifications: state.notifications.map((item) =>
        item.id === notificationId
          ? { ...item, boolRead: true, readAt: new Date().toISOString() }
          : item,
      ),
      unreadCount: Math.max(0, state.unreadCount - 1),
    }));
  },
  connect() {
    const token = localStorage.getItem('accessToken');
    if (!token) {
      return;
    }
    if (eventSource || streamConnection) {
      return;
    }

    clearReconnectTimer();
    set({ status: 'connecting' });

    // Fetch 기반 스트림으로 대체
    createNotificationStream(
      (payload) => {
        if (!payload || typeof payload !== 'object') return;
        if (payload.type === 'heartbeat') {
          set({ lastEventAt: new Date().toISOString() });
          return;
        }
        if (payload.type !== 'trade_completed_notification') return;
        const raw = payload.data ?? {};
        if (!raw || typeof raw !== 'object') return;

        const newNotification: NotificationItem = {
          id: Number(raw.id ?? Date.now()),
          title: String(raw.title ?? ''),
          type: (raw.type as NotificationType) || 'TRADE',
          boolRead: false,
          publisher: {
            id: Number(raw.publisher?.id ?? 0),
            nickname: String(raw.publisher?.nickname ?? ''),
          },
          productId: raw.productId ? Number(raw.productId) : undefined,
          url: raw.url ? String(raw.url) : undefined,
          createdAt: String(raw.createdAt ?? new Date().toISOString()),
          readAt: null,
        };

        set((state) => {
          const alreadyExists = state.notifications.some((item) => item.id === newNotification.id);

          const notifications = alreadyExists
            ? state.notifications
            : [newNotification, ...state.notifications];

          return {
            notifications,
            unreadCount: alreadyExists ? state.unreadCount : state.unreadCount + 1,
            lastEventAt: newNotification.createdAt,
          };
        });
      },
      (error) => {
        console.error('알림 SSE 오류:', error);
        streamConnection = null;
        set({ status: 'error' });
        scheduleReconnect();
      },
      () => {
        set({ status: 'connected' });
        resetReconnectAttempts(); // 성공적으로 연결되면 재연결 시도 횟수 리셋
      },
    )
      .then((connection) => {
        streamConnection = connection;
      })
      .catch((error) => {
        console.error('알림 SSE 연결 생성 실패:', error);
        set({ status: 'error' });
        scheduleReconnect();
      });
  },
  disconnect() {
    clearReconnectTimer();
    if (eventSource) {
      eventSource.close();
      eventSource = null;
    }
    if (streamConnection) {
      streamConnection.close();
      streamConnection = null;
    }
    set({ status: 'idle' });
  },
  reset() {
    get().disconnect();
    set({
      notifications: [],
      unreadCount: 0,
      hasNext: false,
      lastNotificationId: undefined,
      status: 'idle',
      lastEventAt: undefined,
    });
  },
}));

function scheduleReconnect() {
  if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
    console.warn('최대 재연결 시도 횟수에 도달했습니다. 재연결을 중단합니다.');
    return;
  }

  clearReconnectTimer();

  // Exponential backoff with jitter
  const delay = Math.min(
    INITIAL_RECONNECT_DELAY_MS * Math.pow(2, reconnectAttempts),
    MAX_RECONNECT_DELAY_MS,
  );
  const jitter = Math.random() * 1000; // 0-1초 랜덤 지연
  const totalDelay = delay + jitter;

  console.log(
    `${totalDelay.toFixed(0)}ms 후 재연결 시도 (${reconnectAttempts + 1}/${MAX_RECONNECT_ATTEMPTS})`,
  );

  reconnectTimer = setTimeout(() => {
    reconnectAttempts++;
    const { connect } = useNotificationStore.getState();
    connect();
  }, totalDelay);
}

function resetReconnectAttempts() {
  reconnectAttempts = 0;
}
