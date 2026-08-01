import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function AdminWelcome() {
  const navigate = useNavigate();
  const { logout } = useAuth();

  function handleLogout() {
    logout();
    navigate('/', { replace: true });
  }

  return (
    <main className="d-flex flex-column align-items-center justify-content-center vh-100">
      <h1>Welcome Admin</h1>
      <p>Admin Dashboard will be implemented later.</p>
      <button type="button" className="btn btn-primary" onClick={handleLogout}>Logout</button>
    </main>
  );
}
