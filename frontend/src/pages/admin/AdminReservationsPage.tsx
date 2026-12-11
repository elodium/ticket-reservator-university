import { useState } from 'react';
import { useLocation } from 'react-router';
import { reservationApi } from '../../api/reservationApi';
import type { Reservation, ReservationStatus } from '../../api/types';
import { STATUS_LABELS } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { ReservationTable } from '../../components/ReservationTable';
import { useAction } from '../../hooks/useAction';
import { useCatalog } from '../../hooks/useCatalog';
import { useLoad } from '../../hooks/useLoad';

const STATUSES = Object.keys(STATUS_LABELS) as ReservationStatus[];

export function AdminReservationsPage() {
  const location = useLocation();
  const paymentMessage = (location.state as { message?: string } | null)?.message;
  const reservations = useLoad(reservationApi.findAll);
  const catalog = useCatalog();
  const [status, setStatus] = useState<ReservationStatus | ''>('');
  const action = useAction();

  const cancel = async (reservation: Reservation) => {
    if (!window.confirm(`Anulować rezerwację nr ${reservation.id} klienta ${reservation.userEmail}?`)) {
      return;
    }
    await action.run(() => reservationApi.cancel(reservation.id), `Rezerwacja nr ${reservation.id} została anulowana.`);
    reservations.reload();
  };

  const visible = (reservations.data ?? []).filter((reservation) => !status || reservation.status === status);

  return (
    <section>
      <h1>Wszystkie rezerwacje</h1>
      <div className="filters">
        <label>
          Status
          <select value={status} onChange={(event) => setStatus(event.target.value as ReservationStatus | '')}>
            <option value="">Wszystkie</option>
            {STATUSES.map((item) => <option key={item} value={item}>{STATUS_LABELS[item]}</option>)}
          </select>
        </label>
      </div>
      <Notice error={action.error ?? reservations.error ?? catalog.error} success={action.success ?? paymentMessage} />
      {reservations.data && catalog.data ? (
        <ReservationTable
          reservations={visible}
          catalog={catalog.data}
          showOwner
          busy={action.busy}
          onCancel={(reservation) => void cancel(reservation)}
        />
      ) : (
        (reservations.loading || catalog.loading) && <Loading />
      )}
    </section>
  );
}
