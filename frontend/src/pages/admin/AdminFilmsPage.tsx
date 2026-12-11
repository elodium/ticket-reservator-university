import { useState, type FormEvent } from 'react';
import { filmApi } from '../../api/filmApi';
import type { Film, FilmRequest } from '../../api/types';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { useAction } from '../../hooks/useAction';
import { useLoad } from '../../hooks/useLoad';

const EMPTY_FILM: FilmRequest = { title: '', description: '', durationMinutes: 90, genre: '' };

export function AdminFilmsPage() {
  const films = useLoad(filmApi.findAll);
  const [form, setForm] = useState<FilmRequest>(EMPTY_FILM);
  const [editedId, setEditedId] = useState<number | null>(null);
  const action = useAction();

  const resetForm = () => {
    setForm(EMPTY_FILM);
    setEditedId(null);
  };

  const edit = (film: Film) => {
    const { id, ...request } = film;
    setForm(request);
    setEditedId(id);
    action.clear();
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const saved = await action.run(
      () => (editedId ? filmApi.update(editedId, form) : filmApi.create(form)),
      editedId ? 'Film zaktualizowany.' : 'Film dodany.',
    );
    if (saved) {
      resetForm();
      films.reload();
    }
  };

  const remove = async (film: Film) => {
    if (window.confirm(`Usunąć film „${film.title}”?`)) {
      await action.run(() => filmApi.delete(film.id), 'Film usunięty.');
      films.reload();
    }
  };

  return (
    <section>
      <h1>Filmy</h1>
      <form className="card form" onSubmit={(event) => void handleSubmit(event)}>
        <h2>{editedId ? `Edycja filmu nr ${editedId}` : 'Nowy film'}</h2>
        <div className="form-row">
          <label>
            Tytuł
            <input value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required maxLength={255} />
          </label>
          <label>
            Gatunek
            <input value={form.genre} onChange={(event) => setForm({ ...form, genre: event.target.value })} required maxLength={255} />
          </label>
          <label>
            Czas trwania (min)
            <input
              type="number"
              min={1}
              value={form.durationMinutes}
              onChange={(event) => setForm({ ...form, durationMinutes: Number(event.target.value) })}
              required
            />
          </label>
        </div>
        <label>
          Opis
          <textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} required rows={3} />
        </label>
        <div className="buttons">
          <button type="submit" disabled={action.busy}>{editedId ? 'Zapisz zmiany' : 'Dodaj film'}</button>
          {editedId && <button type="button" className="button-secondary" onClick={resetForm}>Anuluj edycję</button>}
        </div>
      </form>
      <Notice error={action.error ?? films.error} success={action.success} />
      {films.loading && !films.data ? (
        <Loading />
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Nr</th>
              <th>Tytuł</th>
              <th>Gatunek</th>
              <th>Czas</th>
              <th aria-label="Akcje" />
            </tr>
          </thead>
          <tbody>
            {films.data?.map((film) => (
              <tr key={film.id}>
                <td>{film.id}</td>
                <td>{film.title}</td>
                <td>{film.genre}</td>
                <td>{film.durationMinutes} min</td>
                <td className="actions-cell">
                  <div className="actions">
                    <button type="button" className="button-secondary" onClick={() => edit(film)}>Edytuj</button>
                    <button type="button" className="button-danger" disabled={action.busy} onClick={() => void remove(film)}>Usuń</button>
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
