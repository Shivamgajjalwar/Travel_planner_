import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, LockKeyhole, Mail, PlaneTakeoff, ShieldCheck } from 'lucide-react';
import AuthLayout from '../components/AuthLayout.jsx';
import { loginUser } from '../api/auth.js';
import { useAuth } from '../context/AuthContext.jsx';

function LoginPage() {
  const [form, setForm] = useState({
    email: '',
    password: '',
    rememberMe: true,
  });
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [apiError, setApiError] = useState('');
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const loginRequiredMessage = location.state?.authMessage;

  function validateForm() {
    const nextErrors = {};
    const email = form.email.trim();

    if (!email) {
      nextErrors.email = 'Email address is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      nextErrors.email = 'Enter a valid email address.';
    }

    if (!form.password) {
      nextErrors.password = 'Password is required.';
    }

    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  }

  function handleChange(event) {
    const { name, value, type, checked } = event.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }));

    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }));
    }

    if (apiError) setApiError('');
    if (message) setMessage('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setApiError('');
    setMessage('');

    if (!validateForm()) return;

    try {
      setLoading(true);
      const email = form.email.trim();
      const result = await loginUser({ email, password: form.password });
      const { token, id, name, email: userEmail, role } = result;
      const user = { id, name, email: userEmail, role };

      if (!token) {
        throw new Error('Login response did not include an authentication token.');
      }

      login({
        token,
        user,
        rememberMe: form.rememberMe,
      });

      const normalizedRole = String(role || '').toUpperCase();
      const intendedLocation = location.state?.from;
      const destination = intendedLocation?.pathname
        ? intendedLocation
        : normalizedRole === 'ADMIN' ? '/admin/dashboard' : '/dashboard';
      setMessage('Login successful. Redirecting you to your requested page...');
      setTimeout(() => navigate(destination, { replace: true }), 700);
    } catch (error) {
      setApiError(error.message || 'Login failed. Please check your email and password.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout
      title="Welcome back"
      subtitle="Login to manage bookings, trips, budgets, and travel alerts from one dashboard."
      showHomeButton
      footerText="New to Travel Planner?"
      footerLinkText="Create account"
      footerLinkTo="/register"
    >
      <div className="auth-highlights">
        <span><PlaneTakeoff size={16} /> Fast booking access</span>
        <span><ShieldCheck size={16} /> Secure login</span>
      </div>

      {loginRequiredMessage && <div className="alert error">{loginRequiredMessage}</div>}

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        <label className="field-group" htmlFor="login-email">
          <span>Email Address</span>
          <div className={`input-shell ${errors.email ? 'input-error' : ''}`}>
            <Mail size={19} />
            <input
              id="login-email"
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              placeholder="matthew@example.com"
              autoComplete="email"
              disabled={loading}
            />
          </div>
          {errors.email && <small className="field-error">{errors.email}</small>}
        </label>

        <label className="field-group" htmlFor="login-password">
          <span>Password</span>
          <div className={`input-shell ${errors.password ? 'input-error' : ''}`}>
            <LockKeyhole size={19} />
            <input
              id="login-password"
              type={showPassword ? 'text' : 'password'}
              name="password"
              value={form.password}
              onChange={handleChange}
              placeholder="Enter your password"
              autoComplete="current-password"
              disabled={loading}
            />
            <button
              className="icon-btn"
              type="button"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-label={showPassword ? 'Hide password' : 'Show password'}
              disabled={loading}
            >
              {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
          {errors.password && <small className="field-error">{errors.password}</small>}
        </label>

        <div className="form-tools">
          <label className="check-line" htmlFor="rememberMe">
            <input
              id="rememberMe"
              type="checkbox"
              name="rememberMe"
              checked={form.rememberMe}
              onChange={handleChange}
              disabled={loading}
            />
            <span>Remember me</span>
          </label>

          <Link className="text-link" to="/forgot-password">
            Forgot Password?
          </Link>
        </div>

        {apiError && <div className="alert error">{apiError}</div>}
        {message && <div className="alert success">{message}</div>}

        <button className="primary-btn" type="submit" disabled={loading}>
          {loading ? 'Checking details...' : 'Login to Dashboard'}
        </button>
      </form>
    </AuthLayout>
  );
}

export default LoginPage;
