import { NavLink, Outlet, useNavigate } from 'react-router';
import { useAuth } from '../auth/AuthContext';
import { PendingPaymentBanner } from './PendingPaymentBanner';

export function Layout() {
  const { session, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <>
      <header className="topbar">
        <div className="container topbar-inner">
          <NavLink to="/" className="brand">TicketReservator</NavLink>
          {session && (
            <nav className="nav">
              <NavLink to="/" end>Repertuar</NavLink>
              {isAdmin ? (
                <>
                  <NavLink to="/admin/films">Filmy</NavLink>
                  <NavLink to="/admin/halls">Sale</NavLink>
                  <NavLink to="/admin/screenings">Seanse</NavLink>
                  <NavLink to="/admin/reservations">Rezerwacje</NavLink>
                </>
              ) : (
                <NavLink to="/reservations">Moje rezerwacje</NavLink>
              )}
            </nav>
          )}
          {session && (
            <div className="user">
              <span>{session.email}</span>
              <button type="button" className="button-secondary" onClick={handleLogout}>Wyloguj</button>
            </div>
          )}
        </div>
      </header>
      <main className="container">
        {session && <PendingPaymentBanner />}
        <Outlet />
      </main>
    </>
  );
}
