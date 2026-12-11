import { Link } from 'react-router';
import type { Reservation } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import type { Catalog } from '../hooks/useCatalog';
import { formatDateTime, formatPrice, seatLabel } from './format';
import { isAwaitingPayment } from './payable';
import { StatusBadge } from './StatusBadge';

interface ReservationTableProps {
  reservations: Reservation[];
  catalog: Catalog;
  showOwner?: boolean;
  busy: boolean;
  onCancel: (reservation: Reservation) => void;
}

function isCancellable(reservation: Reservation): boolean {
  return reservation.status === 'PENDING' || reservation.status === 'CONFIRMED';
}

export function ReservationTable({ reservations, catalog, showOwner, busy, onCancel }: ReservationTableProps) {
  const { session } = useAuth();

  if (reservations.length === 0) {
    return <p className="muted">Brak rezerwacji.</p>;
  }

  return (
    <table className="table">
      <thead>
        <tr>
          <th>Nr</th>
          {showOwner && <th>Klient</th>}
          <th>Film</th>
          <th>Seans</th>
          <th>Sala</th>
          <th>Miejsca</th>
          <th>Cena</th>
          <th>Status</th>
          <th aria-label="Akcje" />
        </tr>
      </thead>
      <tbody>
        {reservations.map((reservation) => {
          const screening = catalog.screening(reservation.screeningId);
          return (
            <tr key={reservation.id}>
              <td>{reservation.id}</td>
              {showOwner && <td>{reservation.userEmail}</td>}
              <td>{screening ? catalog.film(screening.filmId)?.title : '—'}</td>
              <td>{screening ? formatDateTime(screening.startTime) : '—'}</td>
              <td>{screening ? catalog.hall(screening.hallId)?.name : '—'}</td>
              <td>{reservation.seats.map(seatLabel).join(', ')}</td>
              <td>{formatPrice(reservation.totalPrice)}</td>
              <td>
                <StatusBadge status={reservation.status} />
                {reservation.status === 'PENDING' && (
                  <div className="muted small">do {formatDateTime(reservation.paymentDeadline)}</div>
                )}
              </td>
              <td className="actions-cell">
                <div className="actions">
                  {isAwaitingPayment(reservation, session?.email) && (
                    <Link className="button" to={`/reservations/${reservation.id}/payment`}>Zapłać</Link>
                  )}
                  {isCancellable(reservation) && (
                    <button type="button" className="button-danger" disabled={busy} onClick={() => onCancel(reservation)}>
                      Anuluj
                    </button>
                  )}
                </div>
              </td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
