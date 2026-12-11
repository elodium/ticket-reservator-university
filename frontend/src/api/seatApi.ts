import { http } from './http';
import type { Seat, SeatRequest } from './types';

export const seatApi = {
  findByHall: (hallId: number) => http.get<Seat[]>(`/api/halls/${hallId}/seats`),
  create: (hallId: number, seat: SeatRequest) => http.post<Seat>(`/api/halls/${hallId}/seats`, seat),
  update: (id: number, seat: SeatRequest) => http.put<Seat>(`/api/seats/${id}`, seat),
  delete: (id: number) => http.delete(`/api/seats/${id}`),
};
