import { useState } from 'react';
import { Link } from 'react-router';
import { filmApi } from '../../api/filmApi';
import { screeningApi } from '../../api/screeningApi';
import type { Film, Screening } from '../../api/types';
import { FilmBanner } from '../../components/FilmBanner';
import { formatDateTime } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { upcomingScreenings } from '../../components/schedule';
import { useLoad } from '../../hooks/useLoad';

function screeningSummary(screenings: Screening[]): string {
  if (screenings.length === 0) {
    return 'Brak nadchodzących seansów';
  }
  return `Najbliższy: ${formatDateTime(screenings[0].startTime)} · seansów: ${screenings.length}`;
}

export function RepertoirePage() {
  const [date, setDate] = useState('');
  const films = useLoad(filmApi.findAll);
  const screenings = useLoad(() => screeningApi.findAll({ date: date || undefined }), [date]);

  const upcoming = upcomingScreenings(screenings.data ?? []);
  const screeningsOf = (film: Film) => upcoming.filter((screening) => screening.filmId === film.id);
  const visibleFilms = (films.data ?? [])
    .filter((film) => !date || screeningsOf(film).length > 0)
    .sort((first, second) => screeningsOf(second).length - screeningsOf(first).length);

  return (
    <section>
      <div className="page-header">
        <h1>Repertuar</h1>
        <div className="filters">
          <label>
            Dzień
            <input type="date" value={date} onChange={(event) => setDate(event.target.value)} />
          </label>
          {date && <button type="button" className="button-secondary" onClick={() => setDate('')}>Wszystkie dni</button>}
        </div>
      </div>
      <Notice error={films.error ?? screenings.error} />
      {films.loading && !films.data && <Loading />}
      {films.data && visibleFilms.length === 0 && <p className="muted">Brak seansów w wybranym dniu.</p>}
      <div className="film-grid">
        {visibleFilms.map((film) => (
          <article key={film.id} className="film-card">
            <FilmBanner film={film} />
            <div className="film-card-footer">
              <span>{screeningSummary(screeningsOf(film))}</span>
              <Link className="button" to={date ? `/films/${film.id}?day=${date}` : `/films/${film.id}`}>
                Wybierz seans
              </Link>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
