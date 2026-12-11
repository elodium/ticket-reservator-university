import { BrowserRouter, Navigate, Route, Routes } from 'react-router';
import { AuthProvider } from './auth/AuthContext';
import { RequireAuth } from './auth/RequireAuth';
import { Layout } from './components/Layout';
import { AdminFilmsPage } from './pages/admin/AdminFilmsPage';
import { AdminHallSeatsPage } from './pages/admin/AdminHallSeatsPage';
import { AdminHallsPage } from './pages/admin/AdminHallsPage';
import { AdminReservationsPage } from './pages/admin/AdminReservationsPage';
import { AdminScreeningsPage } from './pages/admin/AdminScreeningsPage';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { FilmPage } from './pages/client/FilmPage';
import { MyReservationsPage } from './pages/client/MyReservationsPage';
import { PaymentPage } from './pages/client/PaymentPage';
import { RepertoirePage } from './pages/client/RepertoirePage';
import { ScreeningPage } from './pages/client/ScreeningPage';

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<Layout />}>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/" element={<RequireAuth><RepertoirePage /></RequireAuth>} />
            <Route path="/films/:id" element={<RequireAuth><FilmPage /></RequireAuth>} />
            <Route path="/screenings/:id" element={<RequireAuth><ScreeningPage /></RequireAuth>} />
            <Route path="/reservations" element={<RequireAuth role="CLIENT"><MyReservationsPage /></RequireAuth>} />
            <Route path="/reservations/:id/payment" element={<RequireAuth><PaymentPage /></RequireAuth>} />
            <Route path="/admin/films" element={<RequireAuth role="ADMIN"><AdminFilmsPage /></RequireAuth>} />
            <Route path="/admin/halls" element={<RequireAuth role="ADMIN"><AdminHallsPage /></RequireAuth>} />
            <Route path="/admin/halls/:id/seats" element={<RequireAuth role="ADMIN"><AdminHallSeatsPage /></RequireAuth>} />
            <Route path="/admin/screenings" element={<RequireAuth role="ADMIN"><AdminScreeningsPage /></RequireAuth>} />
            <Route path="/admin/reservations" element={<RequireAuth role="ADMIN"><AdminReservationsPage /></RequireAuth>} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
