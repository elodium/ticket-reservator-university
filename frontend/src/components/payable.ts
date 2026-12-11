import type { Reservation } from '../api/types';

export function isAwaitingPayment(reservation: Reservation, ownerEmail: string | undefined): boolean {
  return (
    reservation.status === 'PENDING' &&
    reservation.userEmail === ownerEmail &&
    new Date(reservation.paymentDeadline).getTime() > Date.now()
  );
}

export function myReservationsPath(isAdmin: boolean): string {
  return isAdmin ? '/admin/reservations' : '/reservations';
}
