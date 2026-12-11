import { useState, type FormEvent } from 'react';
import { Link } from 'react-router';
import { fileApi } from '../../api/fileApi';
import { hallApi } from '../../api/hallApi';
import type { FileFormat, Hall } from '../../api/types';
import { saveFile } from '../../components/download';
import { Loading } from '../../components/Loading';
import { Notice } from '../../components/Notice';
import { useAction } from '../../hooks/useAction';
import { useLoad } from '../../hooks/useLoad';

export function AdminHallsPage() {
  const halls = useLoad(hallApi.findAll);
  const [name, setName] = useState('');
  const [editedId, setEditedId] = useState<number | null>(null);
  const [importFile, setImportFile] = useState<File | null>(null);
  const action = useAction();

  const resetForm = () => {
    setName('');
    setEditedId(null);
  };

  const edit = (hall: Hall) => {
    setName(hall.name);
    setEditedId(hall.id);
    action.clear();
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const saved = await action.run(
      () => (editedId ? hallApi.update(editedId, { name }) : hallApi.create({ name })),
      editedId ? 'Sala zaktualizowana.' : 'Sala dodana.',
    );
    if (saved) {
      resetForm();
      halls.reload();
    }
  };

  const remove = async (hall: Hall) => {
    if (window.confirm(`Usunąć salę „${hall.name}” razem z jej miejscami?`)) {
      await action.run(() => hallApi.delete(hall.id), 'Sala usunięta.');
      halls.reload();
    }
  };

  const importHalls = async (event: FormEvent) => {
    event.preventDefault();
    if (!importFile) {
      return;
    }
    const imported = await action.run(
      () => fileApi.importHalls(importFile),
      (result) => `Zaimportowano sal: ${result.hallsCreated}, miejsc: ${result.seatsCreated}.`,
    );
    if (imported) {
      halls.reload();
    }
  };

  const exportHalls = (format: FileFormat) =>
    void action.run(async () => saveFile(await fileApi.exportHalls(format)));

  return (
    <section>
      <h1>Sale</h1>
      <div className="two-columns">
        <form className="card form" onSubmit={(event) => void handleSubmit(event)}>
          <h2>{editedId ? `Edycja sali nr ${editedId}` : 'Nowa sala'}</h2>
          <label>
            Nazwa
            <input value={name} onChange={(event) => setName(event.target.value)} required maxLength={255} />
          </label>
          <div className="buttons">
            <button type="submit" disabled={action.busy}>{editedId ? 'Zapisz zmiany' : 'Dodaj salę'}</button>
            {editedId && <button type="button" className="button-secondary" onClick={resetForm}>Anuluj edycję</button>}
          </div>
        </form>
        <div className="card form">
          <h2>Import i eksport</h2>
          <form className="inline-form" onSubmit={(event) => void importHalls(event)}>
            <input type="file" accept=".json,.xml" onChange={(event) => setImportFile(event.target.files?.[0] ?? null)} />
            <button type="submit" disabled={!importFile || action.busy}>Importuj sale</button>
          </form>
          <div className="buttons">
            <button type="button" className="button-secondary" onClick={() => exportHalls('json')}>Eksportuj JSON</button>
            <button type="button" className="button-secondary" onClick={() => exportHalls('xml')}>Eksportuj XML</button>
          </div>
        </div>
      </div>
      <Notice error={action.error ?? halls.error} success={action.success} />
      {halls.loading && !halls.data ? (
        <Loading />
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Nr</th>
              <th>Nazwa</th>
              <th aria-label="Akcje" />
            </tr>
          </thead>
          <tbody>
            {halls.data?.map((hall) => (
              <tr key={hall.id}>
                <td>{hall.id}</td>
                <td>{hall.name}</td>
                <td className="actions-cell">
                  <div className="actions">
                    <Link className="button" to={`/admin/halls/${hall.id}/seats`}>Miejsca</Link>
                    <button type="button" className="button-secondary" onClick={() => edit(hall)}>Edytuj</button>
                    <button type="button" className="button-danger" disabled={action.busy} onClick={() => void remove(hall)}>Usuń</button>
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
