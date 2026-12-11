import { ApiError } from '../api/http';
import type { ReservationStatus, ScreeningTechnology, SeatType } from '../api/types';

const priceFormat = new Intl.NumberFormat('pl-PL', { style: 'currency', currency: 'PLN' });
const dateTimeFormat = new Intl.DateTimeFormat('pl-PL', { dateStyle: 'medium', timeStyle: 'short' });
const timeFormat = new Intl.DateTimeFormat('pl-PL', { timeStyle: 'short' });
const weekdayFormat = new Intl.DateTimeFormat('pl-PL', { weekday: 'short' });
const dayFormat = new Intl.DateTimeFormat('pl-PL', { day: 'numeric', month: 'short' });

export function formatPrice(value: number): string {
  return priceFormat.format(value);
}

export function formatDateTime(value: string): string {
  return dateTimeFormat.format(new Date(value));
}

export function formatTime(value: string): string {
  return timeFormat.format(new Date(value));
}

export function formatWeekday(day: string): string {
  return weekdayFormat.format(new Date(`${day}T00:00:00`));
}

export function formatDay(day: string): string {
  return dayFormat.format(new Date(`${day}T00:00:00`));
}

export function toDateTimeInput(value: string): string {
  return value.slice(0, 16);
}

export function todayIso(): string {
  const now = new Date();
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
  return now.toISOString().slice(0, 10);
}

export function errorMessage(reason: unknown): string {
  if (reason instanceof ApiError) {
    return reason.message;
  }
  return 'Nie udało się połączyć z serwerem.';
}

export const SEAT_TYPE_LABELS: Record<SeatType, string> = {
  STANDARD: 'Standardowe',
  COUPLE: 'Dla par',
};

export const TECHNOLOGY_LABELS: Record<ScreeningTechnology, string> = {
  REGULAR: '2D',
  THREE_D: '3D',
  IMAX: 'IMAX',
};

export const STATUS_LABELS: Record<ReservationStatus, string> = {
  PENDING: 'Oczekuje na płatność',
  CONFIRMED: 'Opłacona',
  CANCELLED: 'Anulowana',
  EXPIRED: 'Wygasła',
};

export function seatLabel(seat: { row: number; number: number }): string {
  return `R${seat.row} M${seat.number}`;
}
