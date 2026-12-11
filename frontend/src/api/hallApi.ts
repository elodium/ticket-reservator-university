import { http } from './http';
import type { Hall, HallRequest } from './types';

export const hallApi = {
  findAll: () => http.get<Hall[]>('/api/halls'),
  findById: (id: number) => http.get<Hall>(`/api/halls/${id}`),
  create: (hall: HallRequest) => http.post<Hall>('/api/halls', hall),
  update: (id: number, hall: HallRequest) => http.put<Hall>(`/api/halls/${id}`, hall),
  delete: (id: number) => http.delete(`/api/halls/${id}`),
};
