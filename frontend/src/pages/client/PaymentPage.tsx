import { useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import { reservationApi } from '../../api/reservationApi';
import { useAuth } from '../../auth/AuthContext';
import type { PaymentRequest } from '../../api/types';
import { formatDateTime, formatPrice, seatLabel } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { myReservationsPath } from '../../components/payable';
import { StatusBadge } from '../../components/StatusBadge';
import { useAction } from '../../hooks/useAction';
import { useLoad } from '../../hooks/useLoad';

const EMPTY_PAYMENT: PaymentRequest = { cardHolder: '', cardNumber: '', expiryDate: '', cvv: '' };

export function PaymentPage() {
  const reservationId = Number(useParams().id);
  const navigate = useNavigate();
  const { isAdmin } = useAuth();
  const reservation = useLoad(() => reservationApi.findById(reservationId), [reservationId]);
  const [payment, setPayment] = useState<PaymentRequest>(EMPTY_PAYMENT);
  const action = useAction();

  if (reservation.loading && !reservation.data) {
    return <Loading />;
  }
  if (!reservation.data) {
    return <Notice error={reservation.error} />;
  }

  const { status, totalPrice, paymentDeadline, seats } = reservation.data;

  const update = (field: keyof PaymentRequest) => (value: string) => setPayment({ ...payment, [field]: value });

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const paid = await action.run(() => reservationApi.pay(reservationId, payment));
    if (paid) {
      navigate(myReservationsPath(isAdmin), { state: { message: `Rezerwacja nr ${reservationId} została opłacona.` } });
    } else {
      reservation.reload();
    }
  };

  return (
    <section className="card narrow">
      <h1>Płatność za rezerwację nr {reservationId}</h1>
      <p>Miejsca: {seats.map(seatLabel).join(', ')}</p>
      <p className="total">Do zapłaty: <strong>{formatPrice(totalPrice)}</strong></p>
      <p>Status: <StatusBadge status={status} /></p>
      {status !== 'PENDING' ? (
        <p><Link to={myReservationsPath(isAdmin)}>Wróć do rezerwacji</Link></p>
      ) : (
        <form className="form" onSubmit={(event) => void handleSubmit(event)}>
          <p className="muted small">Termin płatności: {formatDateTime(paymentDeadline)}. Płatność jest symulowana.</p>
          <label>
            Imię i nazwisko na karcie
            <input value={payment.cardHolder} onChange={(event) => update('cardHolder')(event.target.value)} required autoComplete="cc-name" />
          </label>
          <label>
            Numer karty (16 cyfr)
            <input
              value={payment.cardNumber}
              onChange={(event) => update('cardNumber')(event.target.value.replace(/\D/g, ''))}
              required
              pattern="\d{16}"
              maxLength={16}
              inputMode="numeric"
              autoComplete="cc-number"
            />
          </label>
          <div className="form-row">
            <label>
              Ważna do (MM/RR)
              <input
                value={payment.expiryDate}
                onChange={(event) => update('expiryDate')(event.target.value)}
                required
                pattern="(0[1-9]|1[0-2])/\d{2}"
                placeholder="MM/RR"
                maxLength={5}
                autoComplete="cc-exp"
              />
            </label>
            <label>
              CVV
              <input
                value={payment.cvv}
                onChange={(event) => update('cvv')(event.target.value.replace(/\D/g, ''))}
                required
                pattern="\d{3}"
                maxLength={3}
                inputMode="numeric"
                autoComplete="cc-csc"
              />
            </label>
          </div>
          <Notice error={action.error} />
          <button type="submit" disabled={action.busy}>Zapłać {formatPrice(totalPrice)}</button>
        </form>
      )}
    </section>
  );
}
