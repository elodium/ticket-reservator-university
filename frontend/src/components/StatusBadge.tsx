import type { ReservationStatus } from '../api/types';
import { STATUS_LABELS } from './format';

export function StatusBadge({ status }: { status: ReservationStatus }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{STATUS_LABELS[status]}</span>;
}
