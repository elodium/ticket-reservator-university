import { Link, useParams, useSearchParams } from 'react-router';
import { filmApi } from '../../api/filmApi';
import { hallApi } from '../../api/hallApi';
import { screeningApi } from '../../api/screeningApi';
import type { Screening } from '../../api/types';
import { FilmBanner } from '../../components/FilmBanner';
import { formatDay, formatPrice, formatTime, formatWeekday, TECHNOLOGY_LABELS } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { dayOf, groupByHall, screeningDays, upcomingScreenings } from '../../components/schedule';
import { useLoad } from '../../hooks/useLoad';

async function loadFilmSchedule(filmId: number) {
  const [film, halls, screenings] = await Promise.all([
    filmApi.findById(filmId),
    hallApi.findAll(),
    screeningApi.findAll({ filmId }),
  ]);
  return { film, halls, screenings: upcomingScreenings(screenings) };
}

function ScreeningTime({ screening }: { screening: Screening }) {
  return (
    <Link to={`/screenings/${screening.id}`} className="time-chip">
      <strong>{formatTime(screening.startTime)}</strong>
      <span className={`tech tech-${screening.technology.toLowerCase()}`}>{TECHNOLOGY_LABELS[screening.technology]}</span>
      <span className="time-chip-price">{formatPrice(screening.basePrice)}</span>
    </Link>
  );
}

export function FilmPage() {
  const filmId = Number(useParams().id);
  const [searchParams, setSearchParams] = useSearchParams();
  const schedule = useLoad(() => loadFilmSchedule(filmId), [filmId]);

  if (!schedule.data) {
    return schedule.loading ? <Loading /> : <Notice error={schedule.error} />;
  }

  const { film, halls, screenings } = schedule.data;
  const days = screeningDays(screenings);
  const requestedDay = searchParams.get('day');
  const selectedDay = requestedDay && days.includes(requestedDay) ? requestedDay : days[0];
  const hallSchedules = [...groupByHall(screenings.filter((screening) => dayOf(screening) === selectedDay)).entries()]
    .map(([hallId, hallScreenings]) => ({ hall: halls.find((hall) => hall.id === hallId), screenings: hallScreenings }))
    .sort((first, second) => (first.hall?.name ?? '').localeCompare(second.hall?.name ?? ''));

  return (
    <section>
      <p className="back-link"><Link to="/">← Repertuar</Link></p>
      <FilmBanner film={film} large>
        <p className="film-banner-description">{film.description}</p>
      </FilmBanner>

      <h2 className="section-title">Seanse</h2>
      {days.length === 0 ? (
        <p className="muted">Brak nadchodzących seansów tego filmu.</p>
      ) : (
        <>
          <div className="day-tabs" role="tablist" aria-label="Dzień seansu">
            {days.map((day) => (
              <button
                key={day}
                type="button"
                role="tab"
                aria-selected={day === selectedDay}
                className={day === selectedDay ? 'day-tab day-tab-active' : 'day-tab'}
                onClick={() => setSearchParams({ day }, { replace: true })}
              >
                <span className="day-tab-weekday">{formatWeekday(day)}</span>
                <span className="day-tab-date">{formatDay(day)}</span>
              </button>
            ))}
          </div>
          <div className="hall-schedules">
            {hallSchedules.map(({ hall, screenings: hallScreenings }) => (
              <article key={hall?.id} className="card hall-schedule">
                <h3>{hall?.name ?? 'Sala'}</h3>
                <div className="time-chips">
                  {hallScreenings.map((screening) => <ScreeningTime key={screening.id} screening={screening} />)}
                </div>
              </article>
            ))}
          </div>
        </>
      )}
    </section>
  );
}
