import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

function ProtectedRoute({ children, allowedRoles }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{
      from: location,
      authMessage: '🔒 Please log in to continue. This feature is available only for registered users.',
    }} />;
  }

  const role = String(user?.role || '').toUpperCase();
  if (allowedRoles?.length && !allowedRoles.map((item) => item.toUpperCase()).includes(role)) {
    return <Navigate to={role === 'ADMIN' ? '/admin' : '/dashboard'} replace />;
  }

  return children;
}

export default ProtectedRoute;
