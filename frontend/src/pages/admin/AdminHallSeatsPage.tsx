import { useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router';
import { hallApi } from '../../api/hallApi';
import { seatApi } from '../../api/seatApi';
import type { Seat, SeatRequest, SeatType } from '../../api/types';
import { SEAT_TYPE_LABELS } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { useAction } from '../../hooks/useAction';
import { useLoad } from '../../hooks/useLoad';

const SEAT_TYPES = Object.keys(SEAT_TYPE_LABELS) as SeatType[];
const EMPTY_SEAT: SeatRequest = { row: 1, number: 1, type: 'STANDARD' };

interface RowRequest {
  row: number;
  seatCount: number;
  type: SeatType;
}

function SeatTypeSelect({ value, onChange }: { value: SeatType; onChange: (type: SeatType) => void }) {
  return (
    <select value={value} onChange={(event) => onChange(event.target.value as SeatType)}>
      {SEAT_TYPES.map((type) => <option key={type} value={type}>{SEAT_TYPE_LABELS[type]}</option>)}
    </select>
  );
}

export function AdminHallSeatsPage() {
  const hallId = Number(useParams().id);
  const hall = useLoad(() => hallApi.findById(hallId), [hallId]);
  const seats = useLoad(() => seatApi.findByHall(hallId), [hallId]);
  const [form, setForm] = useState<SeatRequest>(EMPTY_SEAT);
  const [editedId, setEditedId] = useState<number | null>(null);
  const [rowForm, setRowForm] = useState<RowRequest>({ row: 1, seatCount: 10, type: 'STANDARD' });
  const action = useAction();

  const resetForm = () => {
    setForm(EMPTY_SEAT);
    setEditedId(null);
  };

  const edit = (seat: Seat) => {
    setForm({ row: seat.row, number: seat.number, type: seat.type });
    setEditedId(seat.id);
    action.clear();
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const saved = await action.run(
      () => (editedId ? seatApi.update(editedId, form) : seatApi.create(hallId, form)),
      editedId ? 'Miejsce zaktualizowane.' : 'Miejsce dodane.',
    );
    if (saved) {
      resetForm();
      seats.reload();
    }
  };

  const addRow = async (event: FormEvent) => {
    event.preventDefault();
    const added = await action.run(async () => {
      for (let number = 1; number <= rowForm.seatCount; number++) {
        await seatApi.create(hallId, { row: rowForm.row, number, type: rowForm.type });
      }
    }, `Dodano rząd ${rowForm.row} (${rowForm.seatCount} miejsc).`);
    if (added) {
      setRowForm({ ...rowForm, row: rowForm.row + 1 });
    }
    seats.reload();
  };

  const remove = async (seat: Seat) => {
    if (window.confirm(`Usunąć miejsce: rząd ${seat.row}, miejsce ${seat.number}?`)) {
      await action.run(() => seatApi.delete(seat.id), 'Miejsce usunięte.');
      seats.reload();
    }
  };

  return (
    <section>
      <p><Link to="/admin/halls">← Wszystkie sale</Link></p>
      <h1>Miejsca: {hall.data?.name ?? `sala nr ${hallId}`}</h1>
      <div className="two-columns">
        <form className="card form" onSubmit={(event) => void handleSubmit(event)}>
          <h2>{editedId ? `Edycja miejsca nr ${editedId}` : 'Nowe miejsce'}</h2>
          <div className="form-row">
            <label>
              Rząd
              <input type="number" min={1} value={form.row} onChange={(event) => setForm({ ...form, row: Number(event.target.value) })} required />
            </label>
            <label>
              Numer
              <input type="number" min={1} value={form.number} onChange={(event) => setForm({ ...form, number: Number(event.target.value) })} required />
            </label>
            <label>
              Typ
              <SeatTypeSelect value={form.type} onChange={(type) => setForm({ ...form, type })} />
            </label>
          </div>
          <div className="buttons">
            <button type="submit" disabled={action.busy}>{editedId ? 'Zapisz zmiany' : 'Dodaj miejsce'}</button>
            {editedId && <button type="button" className="button-secondary" onClick={resetForm}>Anuluj edycję</button>}
          </div>
        </form>
        <form className="card form" onSubmit={(event) => void addRow(event)}>
          <h2>Dodaj cały rząd</h2>
          <div className="form-row">
            <label>
              Rząd
              <input type="number" min={1} value={rowForm.row} onChange={(event) => setRowForm({ ...rowForm, row: Number(event.target.value) })} required />
            </label>
            <label>
              Liczba miejsc
              <input type="number" min={1} max={50} value={rowForm.seatCount} onChange={(event) => setRowForm({ ...rowForm, seatCount: Number(event.target.value) })} required />
            </label>
            <label>
              Typ
              <SeatTypeSelect value={rowForm.type} onChange={(type) => setRowForm({ ...rowForm, type })} />
            </label>
          </div>
          <div className="buttons">
            <button type="submit" disabled={action.busy}>Dodaj rząd</button>
          </div>
        </form>
      </div>
      <Notice error={action.error ?? hall.error ?? seats.error} success={action.success} />
      {seats.loading && !seats.data ? (
        <Loading />
      ) : seats.data?.length === 0 ? (
        <p className="muted">Sala nie ma jeszcze miejsc.</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Rząd</th>
              <th>Miejsce</th>
              <th>Typ</th>
              <th aria-label="Akcje" />
            </tr>
          </thead>
          <tbody>
            {seats.data?.map((seat) => (
              <tr key={seat.id}>
                <td>{seat.row}</td>
                <td>{seat.number}</td>
                <td>{SEAT_TYPE_LABELS[seat.type]}</td>
                <td className="actions-cell">
                  <div className="actions">
                    <button type="button" className="button-secondary" onClick={() => edit(seat)}>Edytuj</button>
                    <button type="button" className="button-danger" disabled={action.busy} onClick={() => void remove(seat)}>Usuń</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
