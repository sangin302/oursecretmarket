import { GET, PUT } from '../../../shared/api/api';
import type { NotificationListResponse } from '../types/notification.model';

export async function fetchNotifications(): Promise<NotificationListResponse> {
  return GET<NotificationListResponse>('/api/notifications');
}

export async function markNotificationAsRead(notificationId: number): Promise<any> {
  const url = `/api/notifications/${notificationId}/read`;
  return PUT(url);
}

export function createNotificationEventSource(): EventSource {
  const baseUrl = import.meta.env.VITE_BACK_URL;
  const url = `${baseUrl}/api/notifications/stream`;
  // withCredentials를 사용해 쿠키 기반 인증 시도
  return new EventSource(url, { withCredentials: true });
}

// Fetch API를 사용한 SSE 대안 (Authorization 헤더 지원)
export async function createNotificationStream(
  onMessage: (data: any) => void,
  onError: (error: Error) => void,
  onOpen?: () => void,
): Promise<{ close: () => void }> {
  const baseUrl = import.meta.env.VITE_BACK_URL;
  const url = `${baseUrl}/api/notifications/stream`;
  const token = localStorage.getItem('accessToken');

  const headers: HeadersInit = {
    Accept: 'text/event-stream',
    'Cache-Control': 'no-cache',
    Connection: 'keep-alive',
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  let aborted = false;
  const abortController = new AbortController();

  try {
    const response = await fetch(url, {
      method: 'GET',
      headers,
      credentials: 'include',
      signal: abortController.signal,
    });

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }

    onOpen?.();

    const reader = response.body?.getReader();
    const decoder = new TextDecoder();

    if (!reader) {
      throw new Error('No readable stream');
    }

    const processStream = async () => {
      let buffer = '';

      try {
        while (!aborted) {
          const { done, value } = await reader.read();

          if (done) {
            // 정상적인 스트림 종료도 재연결을 위해 오류로 처리
            if (!aborted) {
              onError(new Error('서버에서 연결을 종료했습니다. 재연결을 시도합니다.'));
            }
            break;
          }

          // 버퍼에 새 데이터 추가
          buffer += decoder.decode(value, { stream: true });

          // 완전한 라인들을 처리
          const lines = buffer.split('\n');
          buffer = lines.pop() || ''; // 마지막 불완전한 라인은 버퍼에 유지

          for (const line of lines) {
            if (!line.trim()) {
              continue;
            }

            // SSE 이벤트 타입 처리 (event:connect 등)
            if (line.startsWith('event:')) {
              continue;
            }

            // SSE ID 처리 (id:notification_36 등)
            if (line.startsWith('id:')) {
              continue;
            }

            // SSE 주석 처리 (:SSE connection established 등)
            if (line.startsWith(':')) {
              continue;
            }

            if (line.startsWith('data:')) {
              const jsonData = line.startsWith('data: ')
                ? line.slice(6).trim()
                : line.slice(5).trim();

              if (!jsonData) {
                continue;
              }

              if (!jsonData.startsWith('{')) {
                continue;
              }

              try {
                const data = JSON.parse(jsonData);
                onMessage(data);
              } catch (parseError) {
                console.error('JSON 파싱 실패:', parseError);
                console.error('Failed data:', jsonData);
              }
            } else {
              console.error('Unknown SSE line format:', line);
            }
          }
        }
      } catch (error) {
        if (!aborted) {
          if (error instanceof TypeError && error.message.includes('network')) {
            // 네트워크 오류는 재연결을 위해 특별히 처리
            onError(new Error('네트워크 연결이 끊어졌습니다. 재연결을 시도합니다.'));
          } else {
            onError(error as Error);
          }
        }
      } finally {
        try {
          reader.releaseLock();
        } catch {
          // 이미 해제된 경우 무시
        }
      }
    };

    processStream();

    return {
      close: () => {
        aborted = true;
        abortController.abort();
      },
    };
  } catch (error) {
    if (error instanceof TypeError && error.message.includes('network')) {
      onError(new Error('SSE 연결에 실패했습니다. 재연결을 시도합니다.'));
    } else {
      onError(error as Error);
    }
    return {
      close: () => {
        abortController.abort();
      },
    };
  }
}
