import { create } from 'zustand';
import type { NotificationItem, NotificationType } from '../types/notification.model';
import {
  createNotificationStream,
  fetchNotifications,
  markNotificationAsRead as markNotificationAsReadAPI,
} from '../services/notifications.service';
import { useLoginInfoStore } from '../../auth/stores/useLoginInfoStore';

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
      const { notifications, hasNext, lastNotificationId } = response.data;

      // notificationId를 id로 매핑
      const mappedNotifications = notifications.map((notification) => ({
        ...notification,
        id: notification.notificationId,
      }));

      const unreadCount = mappedNotifications.filter((item) => !item.boolRead).length;

      set({
        notifications: mappedNotifications,
        unreadCount,
        hasNext,
        lastNotificationId,
      });
    } catch (error) {
      console.error('알림 목록 조회 실패:', error);
    }
  },
  async markAsRead(notificationId: number) {
    // 옵티미스틱 업데이트를 위한 원래 상태 저장
    const originalState = get();
    const targetNotification = originalState.notifications.find(
      (item) => item.id === notificationId,
    );

    if (!targetNotification) {
      console.warn(`Notification with id ${notificationId} not found`);
      return;
    }

    // 이미 읽은 알림은 처리하지 않음
    if (targetNotification.boolRead) {
      return;
    }

    // 1. 즉시 UI 업데이트 (옵티미스틱)
    set((state) => ({
      notifications: state.notifications.map((item) =>
        item.id === notificationId
          ? { ...item, boolRead: true, readAt: new Date().toISOString() }
          : item,
      ),
      unreadCount: Math.max(0, state.unreadCount - 1),
    }));

    try {
      // 2. 서버 API 호출
      await markNotificationAsReadAPI(notificationId);
    } catch (error) {
      console.error(`Failed to mark notification ${notificationId} as read:`, error);

      // 3. 실패 시 롤백
      set((state) => ({
        notifications: state.notifications.map((item) =>
          item.id === notificationId ? { ...item, boolRead: false, readAt: null } : item,
        ),
        unreadCount: originalState.unreadCount,
      }));

      console.error('알림 읽음 처리에 실패했습니다. 다시 시도해주세요.');
    }
  },
  connect() {
    const token = localStorage.getItem('accessToken');
    if (!token) {
      console.warn('SSE 연결 실패: 액세스 토큰이 없습니다');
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
        let notificationData = payload;

        if (payload.eventType === 'notification' && payload.data) {
          notificationData = payload.data;
        }

        if (!notificationData.type) {
          console.warn('Notification without type:', notificationData);
        }

        const newNotification: NotificationItem = {
          id: Number(notificationData.notificationId || notificationData.id || Date.now()),
          title: String(notificationData.title ?? '알림'),
          type: (notificationData.type as NotificationType) || 'TRADE',
          boolRead: notificationData.boolRead ?? false,
          publisher: {
            id: Number(notificationData.publisher?.userId || notificationData.publisher?.id || 0),
            nickname: String(
              notificationData.publisherNickname ||
                notificationData.publisher?.nickname ||
                '알 수 없음',
            ),
          },
          productId:
            notificationData.productId || notificationData.product?.productId
              ? Number(notificationData.productId || notificationData.product?.productId)
              : undefined,
          url: notificationData.url ? String(notificationData.url) : undefined,
          createdAt: String(notificationData.createdAt ?? new Date().toISOString()),
          readAt: notificationData.readAt || null,
        };

        // 거래 체결 알림인 경우 사용자 정보 갱신
        if (
          newNotification.type === 'TRADE' &&
          (newNotification.title.includes('거래가 체결') ||
            newNotification.title.includes('교류가 체결') ||
            newNotification.title.includes('체결') ||
            newNotification.title.includes('성사') ||
            newNotification.title.includes('완료'))
        ) {
          try {
            console.log('실시간 거래 체결 알림 수신, 사용자 정보 갱신:', newNotification.title);
            const { refreshUserInfo } = useLoginInfoStore.getState();
            refreshUserInfo();
          } catch (error) {
            console.error('거래 체결 알림 처리 중 사용자 정보 갱신 실패:', error);
          }
        }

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
        resetReconnectAttempts();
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

  reconnectTimer = setTimeout(() => {
    reconnectAttempts++;
    const { connect } = useNotificationStore.getState();
    connect();
  }, totalDelay);
}

function resetReconnectAttempts() {
  reconnectAttempts = 0;
}
