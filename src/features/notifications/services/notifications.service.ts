import { GET, PUT } from '../../../shared/api/api';
import type { NotificationListResponse } from '../types/notification.model';

export async function fetchNotifications(): Promise<NotificationListResponse> {
  return GET<NotificationListResponse>('/api/notifications');
}

export async function markNotificationAsRead(notificationId: number): Promise<any> {
  return PUT(`/api/notifications/${notificationId}/read`);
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

  console.log('🌐 SSE 연결 정보:');
  console.log('  - URL:', url);
  console.log('  - 토큰 존재:', !!token);
  console.log('  - 토큰 길이:', token?.length || 0);

  const headers: HeadersInit = {
    Accept: 'text/event-stream',
    'Cache-Control': 'no-cache',
    Connection: 'keep-alive',
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  console.log('📋 요청 헤더:', headers);

  let aborted = false;
  const abortController = new AbortController();

  try {
    console.log('🚀 SSE 연결 요청 시작...');
    const response = await fetch(url, {
      method: 'GET',
      headers,
      credentials: 'include',
      signal: abortController.signal,
    });

    console.log('📡 SSE 응답 상태:', response.status, response.statusText);
    console.log('📋 응답 헤더:', Object.fromEntries(response.headers.entries()));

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
            console.log('SSE 스트림이 서버에 의해 종료되었습니다.');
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
            console.log('🔍 SSE Raw Line:', JSON.stringify(line)); // 모든 라인 로깅

            if (!line.trim()) {
              console.log('⚪ Empty line skipped');
              continue;
            }

            if (line.startsWith('data:')) {
              console.log('📨 SSE Data line detected:', line);

              // "data:" 또는 "data: " 모두 처리 가능하도록 수정
              const jsonData = line.startsWith('data: ')
                ? line.slice(6).trim() // "data: " 형태
                : line.slice(5).trim(); // "data:" 형태

              console.log('📝 Raw data to parse:', jsonData);

              if (!jsonData) {
                console.log('⚠️ Empty data');
                continue;
              }

              // JSON 형태인지 확인 ('{' 로 시작하는지 체크)
              if (!jsonData.startsWith('{')) {
                console.log('📄 Non-JSON message (connection status):', jsonData);
                continue; // JSON이 아닌 일반 텍스트 메시지는 무시
              }

              try {
                const data = JSON.parse(jsonData);
                console.log('✅ Parsed SSE JSON data successfully:', data);
                onMessage(data);
              } catch (parseError) {
                console.error('❌ JSON 파싱 실패:', parseError);
                console.error('❌ Failed data:', jsonData);
                // 파싱 실패해도 연결은 유지하고 계속 진행
              }
            } else if (line.startsWith('event:')) {
              // "event:" 또는 "event: " 모두 처리
              const eventType = line.startsWith('event: ')
                ? line.slice(7) // "event: " 형태
                : line.slice(6); // "event:" 형태
              console.log('🎯 SSE event type:', eventType);
            } else if (line.startsWith('retry:')) {
              // "retry:" 또는 "retry: " 모두 처리
              const retryTime = line.startsWith('retry: ')
                ? line.slice(7) // "retry: " 형태
                : line.slice(6); // "retry:" 형태
              console.log('🔄 SSE retry time:', retryTime);
            } else if (line.startsWith('id:')) {
              // "id:" 또는 "id: " 모두 처리
              const eventId = line.startsWith('id: ')
                ? line.slice(4) // "id: " 형태
                : line.slice(3); // "id:" 형태
              console.log('🆔 SSE event ID:', eventId);
            } else {
              console.log('❓ Unknown SSE line format:', line);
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
