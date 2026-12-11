import { Link, useLocation } from 'react-router';
import { reservationApi } from '../api/reservationApi';
import { useAuth } from '../auth/AuthContext';
import { useLoad } from '../hooks/useLoad';
import { formatPrice, formatTime } from './format';
import { isAwaitingPayment } from './payable';

export function PendingPaymentBanner() {
  const { session } = useAuth();
  const { pathname } = useLocation();
  const reservations = useLoad(reservationApi.findAll, [pathname]);

  if (pathname.endsWith('/payment')) {
    return null;
  }

  const awaiting = (reservations.data ?? []).filter((reservation) => isAwaitingPayment(reservation, session?.email));

  return awaiting.map((reservation) => (
    <div key={reservation.id} className="payment-banner" role="status">
      <span>
        Rezerwacja nr {reservation.id} ({formatPrice(reservation.totalPrice)}) czeka na płatność
        do <strong>{formatTime(reservation.paymentDeadline)}</strong>.
      </span>
      <Link className="button" to={`/reservations/${reservation.id}/payment`}>Zapłać teraz</Link>
    </div>
  ));
}
