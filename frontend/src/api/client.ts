export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  total: number;
}

type RequestMethod = "GET" | "POST" | "PUT" | "DELETE";

interface RequestOptions {
  path: string;
  method?: RequestMethod;
  query?: Record<string, string | number | boolean | undefined | null>;
  data?: UniApp.RequestOptions["data"];
}

const isBrowserRuntime = typeof window !== "undefined" && typeof document !== "undefined";
const defaultBaseUrl = isBrowserRuntime ? "/api" : "http://localhost:8080/api";

const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || defaultBaseUrl).replace(/\/$/, "");

function buildUrl(path: string, query?: RequestOptions["query"]) {
  const normalizedPath = path.startsWith("/") ? path : `/${path}`;
  const params = new URLSearchParams();

  Object.entries(query || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      params.append(key, String(value));
    }
  });

  const queryString = params.toString();
  return `${apiBaseUrl}${normalizedPath}${queryString ? `?${queryString}` : ""}`;
}

export function request<T>(options: RequestOptions): Promise<T> {
  return new Promise((resolve, reject) => {
    uni.request({
      url: buildUrl(options.path, options.query),
      method: options.method || "GET",
      data: options.data,
      timeout: 10000,
      header: {
        "Content-Type": "application/json",
      },
      success: (response) => {
        const payload = response.data as ApiResponse<T> | undefined;
        const okStatus = response.statusCode >= 200 && response.statusCode < 300;

        if (okStatus && payload?.code === 0) {
          resolve(payload.data);
          return;
        }

        reject(new Error(payload?.message || `请求失败：${response.statusCode}`));
      },
      fail: (error) => {
        reject(new Error(error.errMsg || "网络请求失败"));
      },
    });
  });
}
