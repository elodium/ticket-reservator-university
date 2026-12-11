import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import { filmApi } from '../../api/filmApi';
import { hallApi } from '../../api/hallApi';
import { reservationApi } from '../../api/reservationApi';
import { screeningApi } from '../../api/screeningApi';
import type { SeatAvailability, SeatType } from '../../api/types';
import { formatDateTime, formatPrice, formatTime, SEAT_TYPE_LABELS, seatLabel, TECHNOLOGY_LABELS } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { SeatPicker } from '../../components/SeatPicker';
import { useAction } from '../../hooks/useAction';
import { useLoad } from '../../hooks/useLoad';

async function loadScreeningDetails(id: number) {
  const [screening, seats] = await Promise.all([screeningApi.findById(id), screeningApi.findSeats(id)]);
  const [film, hall] = await Promise.all([filmApi.findById(screening.filmId), hallApi.findById(screening.hallId)]);
  return { screening, seats, film, hall };
}

function priceList(seats: SeatAvailability[]): string {
  const prices = new Map<SeatType, number>();
  seats.forEach((seat) => prices.set(seat.type, seat.price));
  return [...prices.entries()].map(([type, price]) => `${SEAT_TYPE_LABELS[type]}: ${formatPrice(price)}`).join(' · ');
}

export function ScreeningPage() {
  const screeningId = Number(useParams().id);
  const navigate = useNavigate();
  const details = useLoad(() => loadScreeningDetails(screeningId), [screeningId]);
  const [selectedIds, setSelectedIds] = useState<Set<number>>(new Set());
  const action = useAction();

  if (details.loading && !details.data) {
    return <Loading />;
  }
  if (!details.data) {
    return <Notice error={details.error} />;
  }

  const { screening, seats, film, hall } = details.data;
  const selectedSeats = seats.filter((seat) => selectedIds.has(seat.seatId));
  const total = selectedSeats.reduce((sum, seat) => sum + seat.price, 0);
  const freeCount = seats.filter((seat) => seat.available).length;

  const toggle = (seat: SeatAvailability) => {
    const next = new Set(selectedIds);
    if (next.has(seat.seatId)) {
      next.delete(seat.seatId);
    } else {
      next.add(seat.seatId);
    }
    setSelectedIds(next);
  };

  const reserve = async () => {
    let reservationId = 0;
    const created = await action.run(async () => {
      reservationId = (await reservationApi.create({ screeningId, seatIds: [...selectedIds] })).id;
    });
    if (created) {
      navigate(`/reservations/${reservationId}/payment`);
    } else {
      setSelectedIds(new Set());
      details.reload();
    }
  };

  return (
    <section>
      <p className="back-link">
        <Link to={`/films/${film.id}?day=${screening.startTime.slice(0, 10)}`}>← Wszystkie seanse filmu</Link>
      </p>
      <h1>{film.title}</h1>
      <p className="muted">
        {formatDateTime(screening.startTime)}–{formatTime(screening.endTime)} · {hall.name} · {TECHNOLOGY_LABELS[screening.technology]}
        {' '}· wolnych miejsc: {freeCount} z {seats.length}
      </p>
      <div className="screening-layout">
        <div className="card">
          <h2>Wybierz miejsca</h2>
          {seats.length === 0 ? (
            <p className="muted">Sala nie ma jeszcze miejsc.</p>
          ) : (
            <>
              <p className="muted small">{priceList(seats)}</p>
              <SeatPicker seats={seats} selectedIds={selectedIds} onToggle={toggle} />
            </>
          )}
        </div>
        <aside className="card summary">
          <h2>Podsumowanie</h2>
          {selectedSeats.length === 0 ? (
            <p className="muted">Nie wybrano miejsc.</p>
          ) : (
            <ul className="plain-list">
              {selectedSeats.map((seat) => (
                <li key={seat.seatId}>
                  <span>{seatLabel(seat)} ({SEAT_TYPE_LABELS[seat.type]})</span>
                  <span>{formatPrice(seat.price)}</span>
                </li>
              ))}
            </ul>
          )}
          <p className="total">Razem: <strong>{formatPrice(total)}</strong></p>
          <Notice error={action.error} />
          <button type="button" disabled={selectedSeats.length === 0 || action.busy} onClick={() => void reserve()}>
            Zarezerwuj
          </button>
          <p className="muted small">Rezerwację trzeba opłacić w ciągu 15 minut.</p>
        </aside>
      </div>
    </section>
  );
}
