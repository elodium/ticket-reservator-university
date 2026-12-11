import { useState, type FormEvent } from 'react';
import { fileApi } from '../../api/fileApi';
import { screeningApi } from '../../api/screeningApi';
import type { FileFormat, Screening, ScreeningFilter, ScreeningRequest, ScreeningTechnology } from '../../api/types';
import { saveFile } from '../../components/download';
import { formatDateTime, formatPrice, formatTime, TECHNOLOGY_LABELS, toDateTimeInput } from '../../components/format';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { useAction } from '../../hooks/useAction';
import { useCatalog } from '../../hooks/useCatalog';

const TECHNOLOGIES = Object.keys(TECHNOLOGY_LABELS) as ScreeningTechnology[];

interface ScreeningForm {
  filmId: string;
  hallId: string;
  startTime: string;
  technology: ScreeningTechnology;
  basePrice: string;
}

const EMPTY_FORM: ScreeningForm = { filmId: '', hallId: '', startTime: '', technology: 'REGULAR', basePrice: '25.00' };

function toRequest(form: ScreeningForm): ScreeningRequest {
  return {
    filmId: Number(form.filmId),
    hallId: Number(form.hallId),
    startTime: form.startTime,
    technology: form.technology,
    basePrice: Number(form.basePrice),
  };
}

function toForm(screening: Screening): ScreeningForm {
  return {
    filmId: String(screening.filmId),
    hallId: String(screening.hallId),
    startTime: toDateTimeInput(screening.startTime),
    technology: screening.technology,
    basePrice: String(screening.basePrice),
  };
}

export function AdminScreeningsPage() {
  const catalog = useCatalog();
  const [form, setForm] = useState<ScreeningForm>(EMPTY_FORM);
  const [editedId, setEditedId] = useState<number | null>(null);
  const [exportFilter, setExportFilter] = useState<ScreeningFilter>({});
  const action = useAction();

  const resetForm = () => {
    setForm(EMPTY_FORM);
    setEditedId(null);
  };

  const edit = (screening: Screening) => {
    setForm(toForm(screening));
    setEditedId(screening.id);
    action.clear();
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const request = toRequest(form);
    const saved = await action.run(
      () => (editedId ? screeningApi.update(editedId, request) : screeningApi.create(request)),
      editedId ? 'Seans zaktualizowany.' : 'Seans dodany.',
    );
    if (saved) {
      resetForm();
      catalog.reload();
    }
  };

  const remove = async (screening: Screening) => {
    if (window.confirm(`Usunąć seans nr ${screening.id}?`)) {
      await action.run(() => screeningApi.delete(screening.id), 'Seans usunięty.');
      catalog.reload();
    }
  };

  const exportScreenings = (format: FileFormat) =>
    void action.run(async () => saveFile(await fileApi.exportScreenings(format, exportFilter)));

  if (!catalog.data) {
    return catalog.loading ? <Loading /> : <Notice error={catalog.error} />;
  }

  const { films, halls, film, hall } = catalog.data;
  const screenings = [...catalog.data.screenings].sort((first, second) => second.startTime.localeCompare(first.startTime));

  return (
    <section>
      <h1>Seanse</h1>
      <div className="two-columns">
        <form className="card form" onSubmit={(event) => void handleSubmit(event)}>
          <h2>{editedId ? `Edycja seansu nr ${editedId}` : 'Nowy seans'}</h2>
          <div className="form-row">
            <label>
              Film
              <select value={form.filmId} onChange={(event) => setForm({ ...form, filmId: event.target.value })} required>
                <option value="">Wybierz film</option>
                {films.map((item) => <option key={item.id} value={item.id}>{item.title}</option>)}
              </select>
            </label>
            <label>
              Sala
              <select value={form.hallId} onChange={(event) => setForm({ ...form, hallId: event.target.value })} required>
                <option value="">Wybierz salę</option>
                {halls.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
              </select>
            </label>
          </div>
          <div className="form-row">
            <label>
              Początek
              <input type="datetime-local" value={form.startTime} onChange={(event) => setForm({ ...form, startTime: event.target.value })} required />
            </label>
            <label>
              Technologia
              <select value={form.technology} onChange={(event) => setForm({ ...form, technology: event.target.value as ScreeningTechnology })}>
                {TECHNOLOGIES.map((technology) => <option key={technology} value={technology}>{TECHNOLOGY_LABELS[technology]}</option>)}
              </select>
            </label>
            <label>
              Cena bazowa (zł)
              <input type="number" min={0} step="0.01" value={form.basePrice} onChange={(event) => setForm({ ...form, basePrice: event.target.value })} required />
            </label>
          </div>
          <div className="buttons">
            <button type="submit" disabled={action.busy}>{editedId ? 'Zapisz zmiany' : 'Dodaj seans'}</button>
            {editedId && <button type="button" className="button-secondary" onClick={resetForm}>Anuluj edycję</button>}
          </div>
        </form>
        <div className="card form">
          <h2>Eksport seansów</h2>
          <div className="form-row">
            <label>
              Film
              <select
                value={exportFilter.filmId ?? ''}
                onChange={(event) => setExportFilter({ ...exportFilter, filmId: event.target.value ? Number(event.target.value) : undefined })}
              >
                <option value="">Wszystkie filmy</option>
                {films.map((item) => <option key={item.id} value={item.id}>{item.title}</option>)}
              </select>
            </label>
            <label>
              Data
              <input
                type="date"
                value={exportFilter.date ?? ''}
                onChange={(event) => setExportFilter({ ...exportFilter, date: event.target.value || undefined })}
              />
            </label>
          </div>
          <div className="buttons">
            <button type="button" className="button-secondary" onClick={() => exportScreenings('json')}>Eksportuj JSON</button>
            <button type="button" className="button-secondary" onClick={() => exportScreenings('xml')}>Eksportuj XML</button>
          </div>
        </div>
      </div>
      <Notice error={action.error} success={action.success} />
      <table className="table">
        <thead>
          <tr>
            <th>Nr</th>
            <th>Film</th>
            <th>Sala</th>
            <th>Termin</th>
            <th>Technologia</th>
            <th>Cena bazowa</th>
            <th aria-label="Akcje" />
          </tr>
        </thead>
        <tbody>
          {screenings.map((screening) => (
            <tr key={screening.id}>
              <td>{screening.id}</td>
              <td>{film(screening.filmId)?.title}</td>
              <td>{hall(screening.hallId)?.name}</td>
              <td>{formatDateTime(screening.startTime)}–{formatTime(screening.endTime)}</td>
              <td>{TECHNOLOGY_LABELS[screening.technology]}</td>
              <td>{formatPrice(screening.basePrice)}</td>
              <td className="actions-cell">
                <div className="actions">
                  <button type="button" className="button-secondary" onClick={() => edit(screening)}>Edytuj</button>
                  <button type="button" className="button-danger" disabled={action.busy} onClick={() => void remove(screening)}>Usuń</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
