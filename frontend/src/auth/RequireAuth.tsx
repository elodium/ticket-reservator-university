import type { ReactNode } from 'react';
import { Navigate } from 'react-router';
import type { UserRole } from '../api/types';
import { useAuth } from './AuthContext';

interface RequireAuthProps {
  role?: UserRole;
  children: ReactNode;
}

export function RequireAuth({ role, children }: RequireAuthProps) {
  const { session } = useAuth();
  if (!session) {
    return <Navigate to="/login" replace />;
  }
  if (role && session.role !== role) {
    return <Navigate to="/" replace />;
  }
  return children;
}
