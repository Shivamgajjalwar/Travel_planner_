export default function AdminHeader({ title, eyebrow, action }) {
  return <header className="admin-header"><div><p>{eyebrow}</p><h1>{title}</h1></div>{action}</header>;
}
