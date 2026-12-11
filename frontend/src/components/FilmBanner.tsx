import type { ReactNode } from 'react';
import type { Film } from '../api/types';

interface FilmBannerProps {
  film: Film;
  large?: boolean;
  children?: ReactNode;
}

export function FilmBanner({ film, large, children }: FilmBannerProps) {
  return (
    <div className={large ? 'film-banner film-banner-large' : 'film-banner'}>
      <h2 className="film-banner-title">{film.title}</h2>
      <p className="film-banner-meta">{film.genre} · {film.durationMinutes} min</p>
      {children}
    </div>
  );
}
