import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../features/auth/stores/AuthContext';
import type { UserRole } from '../types/auth.types';

interface ProtectedRouteProps {
  allowedRoles?: UserRole[];
}

export function ProtectedRoute({ allowedRoles }: ProtectedRouteProps) {
  const { isAuthenticated, role } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && role && !allowedRoles.includes(role)) {
    const destination = role === 'ADMIN' ? '/admin' : allowedRoles.includes('ADMIN') ? '/dashboard' : '/unauthorized';
    return <Navigate to={destination} replace />;
  }

  return <Outlet />;
}