import { Navigate, useLocation } from 'react-router-dom';
import { useAuth, dashboardPath } from './AuthContext.jsx';

/** Blocks unauthenticated users, and users whose role is not in `roles`. */
export default function ProtectedRoute({ roles, children }) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <div className="center-screen">Loading…</div>;
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />;
  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/unauthorized" replace />;
  }
  return children;
}

export function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <div className="center-screen">Loading…</div>;
  return <Navigate to={user ? dashboardPath(user.role) : '/login'} replace />;
}
