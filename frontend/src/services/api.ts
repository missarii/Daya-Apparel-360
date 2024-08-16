import { ApiEnvelope } from '../types/erp';

const TOKEN_KEY = 'daya_erp_token';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string | null) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<ApiEnvelope<T>> {
  const token = getToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const res = await fetch(`/api/v1${path}`, { ...options, headers });
  const json = (await res.json().catch(() => ({
    success: false,
    message: `HTTP ${res.status}`,
    errorCode: 'HTTP_ERROR',
  }))) as ApiEnvelope<T>;

  if (!res.ok || !json.success) {
    throw new Error(json.errorCode ? `[${json.errorCode}] ${json.message}` : json.message || `Request failed (${res.status})`);
  }
  return json;
}
// frontend update on 2024-07-24
// frontend update on 2024-09-06
