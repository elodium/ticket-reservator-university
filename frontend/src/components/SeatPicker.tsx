import type { SeatAvailability } from '../api/types';
import { formatPrice, SEAT_TYPE_LABELS } from './format';

interface SeatPickerProps {
  seats: SeatAvailability[];
  selectedIds: Set<number>;
  onToggle: (seat: SeatAvailability) => void;
}

function groupByRow(seats: SeatAvailability[]): [number, SeatAvailability[]][] {
  const rows = new Map<number, SeatAvailability[]>();
  seats.forEach((seat) => rows.set(seat.row, [...(rows.get(seat.row) ?? []), seat]));
  return [...rows.entries()]
    .sort(([first], [second]) => first - second)
    .map(([row, rowSeats]) => [row, rowSeats.sort((first, second) => first.number - second.number)]);
}

function seatClassName(seat: SeatAvailability, selected: boolean): string {
  const classes = ['seat', `seat-${seat.type.toLowerCase()}`];
  if (!seat.available) {
    classes.push('seat-taken');
  } else if (selected) {
    classes.push('seat-selected');
  }
  return classes.join(' ');
}

function seatDescription(seat: SeatAvailability): string {
  const state = seat.available ? formatPrice(seat.price) : 'zajęte';
  return `Rząd ${seat.row}, miejsce ${seat.number}, ${SEAT_TYPE_LABELS[seat.type].toLowerCase()} – ${state}`;
}

export function SeatPicker({ seats, selectedIds, onToggle }: SeatPickerProps) {
  const hasCoupleSeats = seats.some((seat) => seat.type === 'COUPLE');

  return (
    <div className="seat-picker">
      <div className="screen" aria-hidden="true">Ekran</div>
      <div className="seat-rows">
        {groupByRow(seats).map(([row, rowSeats]) => (
          <div key={row} className="seat-row" role="group" aria-label={`Rząd ${row}`}>
            <span className="row-label">{row}</span>
            <div className="row-seats">
              {rowSeats.map((seat) => {
                const selected = selectedIds.has(seat.seatId);
                return (
                  <button
                    key={seat.seatId}
                    type="button"
                    className={seatClassName(seat, selected)}
                    disabled={!seat.available}
                    aria-pressed={selected}
                    aria-label={seatDescription(seat)}
                    title={seatDescription(seat)}
                    onClick={() => onToggle(seat)}
                  >
                    {seat.number}
                  </button>
                );
              })}
            </div>
            <span className="row-label">{row}</span>
          </div>
        ))}
      </div>
      <ul className="seat-legend">
        <li><span className="seat seat-standard seat-sample" />Wolne</li>
        {hasCoupleSeats && <li><span className="seat seat-couple seat-sample" />Dla par</li>}
        <li><span className="seat seat-selected seat-sample" />Wybrane</li>
        <li><span className="seat seat-taken seat-sample" />Zajęte</li>
      </ul>
    </div>
  );
}
