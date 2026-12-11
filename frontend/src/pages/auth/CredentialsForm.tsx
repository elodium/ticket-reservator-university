import { useState, type FormEvent } from 'react';
import type { Credentials } from '../../api/types';
import { Notice } from '../../components/Notice';
import { useAction } from '../../hooks/useAction';

interface CredentialsFormProps {
  submitLabel: string;
  minPasswordLength?: number;
  onSubmit: (credentials: Credentials) => Promise<void>;
}

export function CredentialsForm({ submitLabel, minPasswordLength, onSubmit }: CredentialsFormProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const action = useAction();

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    void action.run(() => onSubmit({ email, password }));
  };

  return (
    <form className="form" onSubmit={handleSubmit}>
      <label>
        E-mail
        <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required autoComplete="email" />
      </label>
      <label>
        Hasło
        <input
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
          minLength={minPasswordLength}
          autoComplete={minPasswordLength ? 'new-password' : 'current-password'}
        />
      </label>
      {minPasswordLength && <p className="muted small">Co najmniej {minPasswordLength} znaków.</p>}
      <Notice error={action.error} />
      <button type="submit" disabled={action.busy}>{submitLabel}</button>
    </form>
  );
}
