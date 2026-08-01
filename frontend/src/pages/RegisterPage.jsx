import { useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, LockKeyhole, Mail, ShieldCheck, UserRound } from 'lucide-react';
import AuthLayout from '../components/AuthLayout.jsx';
import { registerUser } from '../api/auth.js';

const initialForm = {
  name: '',
  email: '',
  password: '',
  confirmPassword: '',
  agreeTerms: false,
};

function RegisterPage() {
  const [form, setForm] = useState(initialForm);
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [apiError, setApiError] = useState('');
  const navigate = useNavigate();

  const passwordScore = useMemo(() => {
    let score = 0;
    if (form.password.length >= 8) score += 1;
    if (/[A-Z]/.test(form.password)) score += 1;
    if (/[0-9]/.test(form.password)) score += 1;
    if (/[^A-Za-z0-9]/.test(form.password)) score += 1;
    return score;
  }, [form.password]);

  const passwordLabel = ['Too weak', 'Basic', 'Good', 'Strong', 'Excellent'][passwordScore];

  function validateForm() {
    const nextErrors = {};
    const name = form.name.trim();
    const email = form.email.trim();

    if (!name) {
      nextErrors.name = 'Full name is required.';
    } else if (name.length < 3) {
      nextErrors.name = 'Full name must be at least 3 characters.';
    }

    if (!email) {
      nextErrors.email = 'Email address is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      nextErrors.email = 'Enter a valid email address.';
    }

    if (!form.password) {
      nextErrors.password = 'Password is required.';
    } else if (form.password.length < 8) {
      nextErrors.password = 'Password must be at least 8 characters.';
    }

    if (!form.confirmPassword) {
      nextErrors.confirmPassword = 'Confirm your password.';
    } else if (form.password !== form.confirmPassword) {
      nextErrors.confirmPassword = 'Password and confirm password do not match.';
    }

    if (!form.agreeTerms) {
      nextErrors.agreeTerms = 'Please accept the terms before creating an account.';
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
      const result = await registerUser({
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
      });

      setMessage(typeof result === 'string' ? result : 'Account created successfully. Redirecting to login...');
      setForm(initialForm);
      setTimeout(() => navigate('/login'), 900);
    } catch (error) {
      setApiError(error.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout
      title="Create your account"
      subtitle="Join Travel Planner and start organizing flights, hotels, trains, and trip notes beautifully."
      footerText="Already have an account?"
      footerLinkText="Login"
      footerLinkTo="/login"
    >
      <div className="auth-highlights">
        <span><ShieldCheck size={16} /> Free account</span>
        <span>Plan trips faster</span>
      </div>

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        <label className="field-group" htmlFor="register-name">
          <span>Full Name</span>
          <div className={`input-shell ${errors.name ? 'input-error' : ''}`}>
            <UserRound size={19} />
            <input
              id="register-name"
              type="text"
              name="name"
              value={form.name}
              onChange={handleChange}
              placeholder="Matthew Irpachi"
              autoComplete="name"
              disabled={loading}
            />
          </div>
          {errors.name && <small className="field-error">{errors.name}</small>}
        </label>

        <label className="field-group" htmlFor="register-email">
          <span>Email Address</span>
          <div className={`input-shell ${errors.email ? 'input-error' : ''}`}>
            <Mail size={19} />
            <input
              id="register-email"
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

        <label className="field-group" htmlFor="register-password">
          <span>Password</span>
          <div className={`input-shell ${errors.password ? 'input-error' : ''}`}>
            <LockKeyhole size={19} />
            <input
              id="register-password"
              type={showPassword ? 'text' : 'password'}
              name="password"
              value={form.password}
              onChange={handleChange}
              placeholder="Minimum 8 characters"
              autoComplete="new-password"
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
          {form.password && (
            <div className="password-strength" aria-label={`Password strength ${passwordLabel}`}>
              <span className={passwordScore >= 1 ? 'active' : ''} />
              <span className={passwordScore >= 2 ? 'active' : ''} />
              <span className={passwordScore >= 3 ? 'active' : ''} />
              <span className={passwordScore >= 4 ? 'active' : ''} />
              <small>{passwordLabel}</small>
            </div>
          )}
          {errors.password && <small className="field-error">{errors.password}</small>}
        </label>

        <label className="field-group" htmlFor="register-confirm-password">
          <span>Confirm Password</span>
          <div className={`input-shell ${errors.confirmPassword ? 'input-error' : ''}`}>
            <LockKeyhole size={19} />
            <input
              id="register-confirm-password"
              type={showConfirmPassword ? 'text' : 'password'}
              name="confirmPassword"
              value={form.confirmPassword}
              onChange={handleChange}
              placeholder="Re-enter password"
              autoComplete="new-password"
              disabled={loading}
            />
            <button
              className="icon-btn"
              type="button"
              onClick={() => setShowConfirmPassword((prev) => !prev)}
              aria-label={showConfirmPassword ? 'Hide password' : 'Show password'}
              disabled={loading}
            >
              {showConfirmPassword ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
          {errors.confirmPassword && <small className="field-error">{errors.confirmPassword}</small>}
        </label>

        <label className="check-line terms-line" htmlFor="agreeTerms">
          <input
            id="agreeTerms"
            type="checkbox"
            name="agreeTerms"
            checked={form.agreeTerms}
            onChange={handleChange}
            disabled={loading}
          />
          <span>I agree to the Travel Planner terms and privacy policy.</span>
        </label>
        {errors.agreeTerms && <small className="field-error">{errors.agreeTerms}</small>}

        {apiError && <div className="alert error">{apiError}</div>}
        {message && <div className="alert success">{message}</div>}

        <button className="primary-btn" type="submit" disabled={loading}>
          {loading ? 'Creating account...' : 'Create Travel Account'}
        </button>

        <Link className="text-link center" to="/forgot-password">
          Forgot your password?
        </Link>
      </form>
    </AuthLayout>
  );
}

export default RegisterPage;
