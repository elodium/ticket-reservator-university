import { useLocation } from 'react-router';
import { reservationApi } from '../../api/reservationApi';
import type { Reservation } from '../../api/types';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { ReservationTable } from '../../components/ReservationTable';
import { useAction } from '../../hooks/useAction';
import { useCatalog } from '../../hooks/useCatalog';
import { useLoad } from '../../hooks/useLoad';

export function MyReservationsPage() {
  const location = useLocation();
  const reservations = useLoad(reservationApi.findAll);
  const catalog = useCatalog();
  const action = useAction();
  const paymentMessage = (location.state as { message?: string } | null)?.message;

  const cancel = async (reservation: Reservation) => {
    if (!window.confirm(`Anulować rezerwację nr ${reservation.id}?`)) {
      return;
    }
    await action.run(() => reservationApi.cancel(reservation.id), `Rezerwacja nr ${reservation.id} została anulowana.`);
    reservations.reload();
  };

  return (
    <section>
      <h1>Moje rezerwacje</h1>
      <Notice error={action.error ?? reservations.error ?? catalog.error} success={action.success ?? paymentMessage} />
      {reservations.data && catalog.data ? (
        <ReservationTable
          reservations={reservations.data}
          catalog={catalog.data}
          busy={action.busy}
          onCancel={(reservation) => void cancel(reservation)}
        />
      ) : (
        (reservations.loading || catalog.loading) && <Loading />
      )}
    </section>
  );
}
