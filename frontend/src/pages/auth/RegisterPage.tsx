import { Link, Navigate } from 'react-router';
import { useAuth } from '../../auth/AuthContext';
import { CredentialsForm } from './CredentialsForm';

const MIN_PASSWORD_LENGTH = 8;

export function RegisterPage() {
  const { session, register } = useAuth();
  if (session) {
    return <Navigate to="/" replace />;
  }

  return (
    <section className="card auth-card">
      <h1>Rejestracja</h1>
      <CredentialsForm submitLabel="Utwórz konto" minPasswordLength={MIN_PASSWORD_LENGTH} onSubmit={register} />
      <p className="muted">Masz już konto? <Link to="/login">Zaloguj się</Link></p>
    </section>
  );
}
