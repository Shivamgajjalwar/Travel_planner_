import { BarChart3, BookOpen, CalendarDays, CreditCard, LayoutDashboard, LogOut, Plane, Settings, UserRound, Users } from 'lucide-react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext.jsx';

const navigation = [
  ['Dashboard', LayoutDashboard, '/admin/dashboard'], ['Users', Users, '/admin/users'],
  ['Trips', CalendarDays, '/admin/trips'], ['Bookings', BookOpen, '/admin/bookings'], ['Reports', BarChart3, '/admin/reports'], ['Settings', Settings, '/admin/settings'], ['Profile', UserRound, '/admin/settings'],
  ['Payments', CreditCard, '/admin/payments'],
];

export default function AdminSidebar() {
  const { logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const comingSoon = (label) => window.dispatchEvent(new CustomEvent('admin-notice', { detail: `${label} is coming soon.` }));
  return <aside className="admin-sidebar" aria-label="Admin navigation">
    <div className="admin-brand"><Plane size={23} /><span>Travel Planner</span><small>ADMIN PORTAL</small></div>
    <nav className="admin-nav">{navigation.map(([label, Icon, path]) => <button key={label} type="button"
      className={path && location.pathname.startsWith(path) ? 'active' : ''} onClick={() => path ? navigate(path) : comingSoon(label)}><Icon size={19} />{label}</button>)}</nav>
    <button type="button" className="admin-logout" onClick={() => { logout(); navigate('/', { replace: true }); }}><LogOut size={19} />Logout</button>
  </aside>;
}
