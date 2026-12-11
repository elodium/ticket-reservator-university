import { http, queryString } from './http';
import type { Screening, ScreeningFilter, ScreeningRequest, SeatAvailability } from './types';

export const screeningApi = {
  findAll: (filter: ScreeningFilter = {}) => http.get<Screening[]>(`/api/screenings${queryString({ ...filter })}`),
  findById: (id: number) => http.get<Screening>(`/api/screenings/${id}`),
  findSeats: (id: number) => http.get<SeatAvailability[]>(`/api/screenings/${id}/seats`),
  create: (screening: ScreeningRequest) => http.post<Screening>('/api/screenings', screening),
  update: (id: number, screening: ScreeningRequest) => http.put<Screening>(`/api/screenings/${id}`, screening),
  delete: (id: number) => http.delete(`/api/screenings/${id}`),
};
