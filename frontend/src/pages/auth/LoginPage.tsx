import { Link, Navigate } from 'react-router';
import { useAuth } from '../../auth/AuthContext';
import { CredentialsForm } from './CredentialsForm';

export function LoginPage() {
  const { session, login } = useAuth();
  if (session) {
    return <Navigate to="/" replace />;
  }

  return (
    <section className="card auth-card">
      <h1>Logowanie</h1>
      <CredentialsForm submitLabel="Zaloguj" onSubmit={login} />
      <p className="muted">Nie masz konta? <Link to="/register">Zarejestruj się</Link></p>
    </section>
  );
}
