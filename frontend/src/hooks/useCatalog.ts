import { filmApi } from '../api/filmApi';
import { hallApi } from '../api/hallApi';
import { screeningApi } from '../api/screeningApi';
import type { Film, Hall, Screening } from '../api/types';
import { useLoad } from './useLoad';

export interface Catalog {
  films: Film[];
  halls: Hall[];
  screenings: Screening[];
  film: (id: number) => Film | undefined;
  hall: (id: number) => Hall | undefined;
  screening: (id: number) => Screening | undefined;
}

async function loadCatalog(): Promise<Catalog> {
  const [films, halls, screenings] = await Promise.all([
    filmApi.findAll(),
    hallApi.findAll(),
    screeningApi.findAll(),
  ]);
  return {
    films,
    halls,
    screenings,
    film: (id) => films.find((film) => film.id === id),
    hall: (id) => halls.find((hall) => hall.id === id),
    screening: (id) => screenings.find((screening) => screening.id === id),
  };
}

export function useCatalog() {
  return useLoad(loadCatalog);
}
