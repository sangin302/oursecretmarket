import { create } from 'zustand';
import type { NotificationItem, NotificationType } from '../types/notification.model';
import { createNotificationStream, fetchNotifications, markNotificationAsRead as markNotificationAsReadAPI } from '../services/notifications.service';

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
  async markAsRead(notificationId: number) {
    // 옵티미스틱 업데이트를 위한 원래 상태 저장
    const originalState = get();
    const targetNotification = originalState.notifications.find(item => item.id === notificationId);

    if (!targetNotification) {
      console.warn(`Notification with id ${notificationId} not found`);
      return;
    }

    // 이미 읽은 알림은 처리하지 않음
    if (targetNotification.boolRead) {
      console.log(`Notification ${notificationId} is already read`);
      return;
    }

    // 1. 즉시 UI 업데이트 (옵티미스틱)
    console.log(`📖 Marking notification ${notificationId} as read (optimistic)`);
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
      console.log(`🌐 Sending mark as read request to server for notification ${notificationId}`);
      await markNotificationAsReadAPI(notificationId);
      console.log(`✅ Successfully marked notification ${notificationId} as read on server`);
    } catch (error) {
      console.error(`❌ Failed to mark notification ${notificationId} as read:`, error);

      // 3. 실패 시 롤백
      console.log(`🔄 Rolling back notification ${notificationId} read status`);
      set((state) => ({
        notifications: state.notifications.map((item) =>
          item.id === notificationId
            ? { ...item, boolRead: false, readAt: null }
            : item,
        ),
        unreadCount: originalState.unreadCount,
      }));

      // TODO: 에러 토스트 메시지 표시 (토스트 시스템이 있다면)
      console.error('알림 읽음 처리에 실패했습니다. 다시 시도해주세요.');
    }
  },
  connect() {
    console.log('🔄 SSE 연결 시도 시작');

    const token = localStorage.getItem('accessToken');
    if (!token) {
      console.warn('❌ SSE 연결 실패: 액세스 토큰이 없습니다');
      return;
    }

    console.log('✅ 액세스 토큰 확인됨');

    if (eventSource || streamConnection) {
      console.log('⚠️ SSE 연결 이미 존재함, 연결 시도 건너뜀');
      return;
    }

    clearReconnectTimer();
    console.log('🔄 연결 상태 변경: idle → connecting');
    set({ status: 'connecting' });

    // Fetch 기반 스트림으로 대체
    createNotificationStream(
      (payload) => {
        // 디버깅을 위한 로그
        console.log('📨 SSE Payload received:', payload);

        if (!payload || typeof payload !== 'object') return;
        if (payload.type === 'heartbeat') {
          set({ lastEventAt: new Date().toISOString() });
          return;
        }

        // 기존 코드 - 특정 타입만 처리하던 문제
        // if (payload.type !== 'trade_completed_notification') return;
        // const raw = payload.data ?? {};
        // if (!raw || typeof raw !== 'object') return;

        // 서버 응답 구조에 맞춘 데이터 추출
        // 서버 응답: {eventType: "notification", data: {notificationId, ...}}
        let notificationData = payload;

        if (payload.eventType === 'notification' && payload.data) {
          // 서버의 실제 알림 데이터는 payload.data 안에 있음
          notificationData = payload.data;
          console.log('🎯 Server notification event detected, extracting data:', notificationData);
        } else if (payload.data && typeof payload.data === 'object') {
          // 기존 로직도 유지 (다른 형태의 응답 지원)
          notificationData = payload.data;
        }

        // type 필드 확인 (서버의 enum: COMMENT, TRADE, MENTION, SYSTEM)
        if (!notificationData.type) {
          console.warn('⚠️ Notification without type:', notificationData);
        }

        const newNotification: NotificationItem = {
          // 서버 응답 구조에 맞춰 필드 매핑 수정
          id: Number(notificationData.notificationId || notificationData.id || Date.now()),
          title: String(notificationData.title ?? '알림'),
          type: (notificationData.type as NotificationType) || 'TRADE',
          boolRead: notificationData.boolRead ?? false,
          publisher: {
            // 서버에서는 publisherNickname으로 직접 전송되기도 함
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

        console.log('🔄 Field mapping details:', {
          originalId: notificationData.notificationId || notificationData.id,
          mappedId: newNotification.id,
          originalPublisherNickname: notificationData.publisherNickname,
          originalPublisher: notificationData.publisher,
          mappedPublisher: newNotification.publisher,
          originalProductId: notificationData.productId || notificationData.product?.productId,
          mappedProductId: newNotification.productId,
          originalUrl: notificationData.url,
          mappedUrl: newNotification.url,
        });

        console.log('✅ Processing notification:', newNotification);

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
        console.log('🎉 SSE 연결 성공! connecting → connected');
        set({ status: 'connected' });
        resetReconnectAttempts(); // 성공적으로 연결되면 재연결 시도 횟수 리셋
      },
    )
      .then((connection) => {
        console.log('✅ SSE 스트림 연결 객체 생성 완료');
        streamConnection = connection;
      })
      .catch((error) => {
        console.error('❌ 알림 SSE 연결 생성 실패:', error);
        console.log('🔄 연결 상태 변경: connecting → error');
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
