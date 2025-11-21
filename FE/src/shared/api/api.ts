import axios from 'axios';
import type {
  AxiosRequestConfig,
  AxiosResponse,
  AxiosError,
  InternalAxiosRequestConfig,
} from 'axios';

// 커스텀 인터페이스로 _retry 프로퍼티 추가
interface CustomAxiosRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

// 1. Axios 인스턴스 설정
const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_BACK_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

// 2. 동시 요청 처리를 위한 변수와 큐
let isRefreshing = false;
let failedQueue: ((token: string | null) => void)[] = [];

// 3. 큐에 쌓인 요청들을 처리하는 함수
const processQueue = (token: string | null = null) => {
  failedQueue.forEach((cb) => cb(token));
  failedQueue = [];
};

// 4. Access Token 갱신 함수
async function refreshAccessToken(): Promise<string | null> {
  try {
    const response = await axiosInstance.post<{ accessToken: string }>('/api/auth/token');
    const newAccessToken = response.data.accessToken;
    localStorage.setItem('accessToken', newAccessToken);
    return newAccessToken;
  } catch (error) {
    console.error(error);
    localStorage.removeItem('accessToken');

    window.location.href = '/login';
    return null;
  }
}

// 5. 요청 인터셉터: Access Token 자동 첨부 (회원가입, 토큰발급 API 제외)
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');

    // 인증 불필요 API 경로 배열 (토큰 첨부 안 함)
    const noAuthUrls = [
      '/api/users/emails',
      '/api/users/nicknames',
      '/api/auth/sign-in',
      '/api/faq/chatbot',
    ];
    // 회원가입 POST /api/users만 토큰 제외 (정확한 매칭)
    const isSignupRequest = config.method === 'post' && config.url === '/api/users';

    const needsAuth = !noAuthUrls.some((url) => config.url === url) && !isSignupRequest;
    if (!needsAuth) {
      return config;
    }

    if (token && config.headers) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error),
);

// 6. 응답 인터셉터: 401 시 토큰 갱신 및 요청 재시도
axiosInstance.interceptors.response.use(
  (response) => response,
  async (error: AxiosError & { config?: CustomAxiosRequestConfig }) => {
    const originalRequest = error.config;

    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      !originalRequest.url?.includes('/api/auth/token') &&
      !originalRequest.url?.includes('/api/auth/sign-in') &&
      !originalRequest.url?.includes('/api/faq/chatbot')
    ) {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push((token) => {
            if (token) {
              if (originalRequest.headers) {
                originalRequest.headers['Authorization'] = `Bearer ${token}`;
              }
              resolve(axiosInstance(originalRequest));
            } else {
              reject(error);
            }
          });
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      const newToken = await refreshAccessToken();
      isRefreshing = false;
      processQueue(newToken);

      if (newToken) {
        if (originalRequest.headers) {
          originalRequest.headers['Authorization'] = `Bearer ${newToken}`;
        }
        return axiosInstance(originalRequest);
      }
    }

    return Promise.reject(error);
  },
);

// 7. HTTP 메서드 헬퍼 함수들 (제네릭)
export async function GET<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const response: AxiosResponse<T> = await axiosInstance.get(url, config);
  return response.data;
}

export async function POST<T, R = T>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig,
): Promise<R> {
  const response: AxiosResponse<R> = await axiosInstance.post(url, data, config);
  return response.data;
}

export async function PUT<T, R = T>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig,
): Promise<R> {
  const response: AxiosResponse<R> = await axiosInstance.put(url, data, config);
  return response.data;
}

export async function PATCH<T, R = T>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig,
): Promise<R> {
  const response: AxiosResponse<R> = await axiosInstance.patch(url, data, config);
  return response.data;
}

export async function DELETE<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const response: AxiosResponse<T> = await axiosInstance.delete(url, config);
  return response.data;
}

export default axiosInstance;
