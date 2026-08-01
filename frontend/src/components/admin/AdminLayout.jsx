import AdminSidebar from './AdminSidebar.jsx';
import AdminHeader from './AdminHeader.jsx';
import './AdminLayout.css';

export default function AdminLayout({ title, eyebrow = 'Administration', children, action }) {
  return <div className="admin-layout">
    <AdminSidebar />
    <main className="admin-main">
      <AdminHeader title={title} eyebrow={eyebrow} action={action} />
      {children}
    </main>
  </div>;
}
