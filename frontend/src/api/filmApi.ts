import { http } from './http';
import type { Film, FilmRequest } from './types';

export const filmApi = {
  findAll: () => http.get<Film[]>('/api/films'),
  findById: (id: number) => http.get<Film>(`/api/films/${id}`),
  create: (film: FilmRequest) => http.post<Film>('/api/films', film),
  update: (id: number, film: FilmRequest) => http.put<Film>(`/api/films/${id}`, film),
  delete: (id: number) => http.delete(`/api/films/${id}`),
};
