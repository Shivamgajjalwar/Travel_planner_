import { useEffect, useState } from 'react';
import { ArrowLeft, Save, UserRound } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { updateUserProfile } from '../api/user.js';
import { useAuth } from '../context/AuthContext.jsx';

function ProfilePage() {
  const navigate = useNavigate();
  const { user, refreshProfile, updateCurrentUser } = useAuth();
  const [form, setForm] = useState({ fullName: '', phone: '', address: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    refreshProfile().catch((err) => setError(err.message));
  }, [refreshProfile]);

  useEffect(() => {
    if (user) setForm({
      fullName: user.fullName || user.name || '',
      phone: user.phone || '',
      address: user.address || '',
    });
  }, [user]);

  const handleChange = (event) => setForm((current) => ({ ...current, [event.target.name]: event.target.value }));

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setMessage('');
    setError('');
    try {
      const profile = await updateUserProfile(form);
      updateCurrentUser(profile);
      setMessage('Profile updated successfully.');
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="profile-page-shell">
      <section className="profile-page-card">
        <button className="profile-back" type="button" onClick={() => navigate('/dashboard')}><ArrowLeft size={18} /> Dashboard</button>
        <div className="profile-heading"><div><UserRound size={28} /></div><span><small>Account settings</small><h1>My Profile</h1><p>Manage the details connected to your Travel Planner account.</p></span></div>
        <form className="profile-form" onSubmit={handleSubmit}>
          <label>Full name<input name="fullName" value={form.fullName} onChange={handleChange} required maxLength="100" /></label>
          <label>Email<input type="email" value={user?.email || ''} readOnly /><small>Login email cannot be changed from profile.</small></label>
          <label>Phone<input name="phone" value={form.phone} onChange={handleChange} required placeholder="+91 9876543210" /></label>
          <label className="profile-address">Address<textarea name="address" value={form.address} onChange={handleChange} required maxLength="255" rows="4" /></label>
          {error && <div className="profile-message error">{error}</div>}
          {message && <div className="profile-message success">{message}</div>}
          <button className="primary-action profile-save" type="submit" disabled={saving}><Save size={18} /> {saving ? 'Saving...' : 'Save profile'}</button>
        </form>
      </section>
    </main>
  );
}

export default ProfilePage;
