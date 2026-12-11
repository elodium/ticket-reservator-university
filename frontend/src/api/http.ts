import { currentToken } from '../auth/tokenStorage';

export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export interface DownloadedFile {
  blob: Blob;
  filename: string;
}

let unauthorizedListener: () => void = () => {};

export function onUnauthorized(listener: () => void): void {
  unauthorizedListener = listener;
}

const FALLBACK_MESSAGES: Record<number, string> = {
  400: 'Nieprawidłowe dane.',
  401: 'Sesja wygasła. Zaloguj się ponownie.',
  403: 'Brak uprawnień do tej operacji.',
  404: 'Nie znaleziono zasobu.',
  409: 'Operacja jest sprzeczna z aktualnym stanem danych.',
};

async function readErrorMessage(response: Response): Promise<string> {
  const fallback = FALLBACK_MESSAGES[response.status] ?? `Błąd serwera (${response.status}).`;
  try {
    const problem = (await response.json()) as { detail?: string };
    return problem.detail ?? fallback;
  } catch {
    return fallback;
  }
}

async function send(path: string, init: RequestInit = {}): Promise<Response> {
  const headers = new Headers(init.headers);
  const token = currentToken();
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }
  if (typeof init.body === 'string') {
    headers.set('Content-Type', 'application/json');
  }

  const response = await fetch(path, { ...init, headers });
  if (response.status === 401 && token) {
    unauthorizedListener();
  }
  if (response.status === 401 && !token) {
    throw new ApiError(401, 'Nieprawidłowy e-mail lub hasło.');
  }
  if (!response.ok) {
    throw new ApiError(response.status, await readErrorMessage(response));
  }
  return response;
}

async function json<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await send(path, init);
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T);
}

function filenameFrom(response: Response, fallback: string): string {
  const disposition = response.headers.get('Content-Disposition') ?? '';
  return /filename="?([^";]+)"?/.exec(disposition)?.[1] ?? fallback;
}

export function queryString(params: Record<string, string | number | undefined>): string {
  const query = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== '') {
      query.set(key, String(value));
    }
  });
  const text = query.toString();
  return text ? `?${text}` : '';
}

export const http = {
  get: <T>(path: string) => json<T>(path),
  post: <T>(path: string, body?: unknown) =>
    json<T>(path, { method: 'POST', body: body === undefined ? undefined : JSON.stringify(body) }),
  put: <T>(path: string, body: unknown) => json<T>(path, { method: 'PUT', body: JSON.stringify(body) }),
  delete: (path: string) => json<void>(path, { method: 'DELETE' }),
  upload: <T>(path: string, form: FormData) => json<T>(path, { method: 'POST', body: form }),
  download: async (path: string, fallbackName: string): Promise<DownloadedFile> => {
    const response = await send(path);
    return { blob: await response.blob(), filename: filenameFrom(response, fallbackName) };
  },
};
