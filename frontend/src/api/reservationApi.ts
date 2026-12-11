import { http } from './http';
import type { CreateReservationRequest, PaymentRequest, Reservation } from './types';

export const reservationApi = {
  findAll: () => http.get<Reservation[]>('/api/reservations'),
  findById: (id: number) => http.get<Reservation>(`/api/reservations/${id}`),
  create: (request: CreateReservationRequest) => http.post<Reservation>('/api/reservations', request),
  pay: (id: number, payment: PaymentRequest) => http.post<Reservation>(`/api/reservations/${id}/payment`, payment),
  cancel: (id: number) => http.post<Reservation>(`/api/reservations/${id}/cancel`),
};
