import { http } from './http';
import type { AuthResponse, Credentials } from './types';

export const authApi = {
  login: (credentials: Credentials) => http.post<AuthResponse>('/api/auth/login', credentials),
  register: (credentials: Credentials) => http.post<AuthResponse>('/api/auth/register', credentials),
};
