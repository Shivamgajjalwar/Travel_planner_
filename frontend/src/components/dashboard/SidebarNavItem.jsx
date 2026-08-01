import { Link, useLocation } from 'react-router-dom';

export default function SidebarNavItem({ icon: Icon, label, path, disabled = false }) {
  const { pathname } = useLocation();
  if (disabled) {
    return <button className="sidebar-nav-item is-disabled" type="button" disabled aria-disabled="true"><Icon aria-hidden="true" /><span>{label}</span><small>Coming soon</small></button>;
  }

  const aliases = path === '/trips' ? ['/trips', '/my-trips'] : [path];
  const isActive = aliases.some((route) => pathname === route || (path === '/dashboard/create-trip' && pathname.startsWith('/dashboard/create-trip/')));
  return <Link to={path} className={`sidebar-nav-item${isActive ? ' is-active' : ''}`} aria-current={isActive ? 'page' : undefined}><Icon aria-hidden="true" /><span>{label}</span></Link>;
}
