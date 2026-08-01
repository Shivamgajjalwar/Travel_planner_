import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { KeyRound, LockKeyhole, Mail } from 'lucide-react';
import AuthLayout from '../components/AuthLayout.jsx';
import { resetPassword, sendForgotPasswordOtp, verifyOtp } from '../api/auth.js';

const OTP_EXPIRY_SECONDS = 5 * 60;

function ForgotPassword() {
  const [step, setStep] = useState(1);
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    if (step !== 2 || secondsLeft <= 0) return undefined;
    const timer = window.setInterval(() => {
      setSecondsLeft((current) => Math.max(current - 1, 0));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [step, secondsLeft]);

  function clearStatus() {
    setMessage('');
    setError('');
  }

  async function sendOtp() {
    const result = await sendForgotPasswordOtp(email.trim().toLowerCase());
    setSecondsLeft(OTP_EXPIRY_SECONDS);
    setOtp('');
    return result;
  }

  async function handleSendOtp(event) {
    event.preventDefault();
    clearStatus();
    try {
      setLoading(true);
      const result = await sendOtp();
      setMessage(typeof result === 'string' ? result : 'OTP sent successfully.');
      setStep(2);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleResendOtp() {
    clearStatus();
    try {
      setLoading(true);
      const result = await sendOtp();
      setMessage(typeof result === 'string' ? result : 'A new OTP was sent successfully.');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleVerifyOtp(event) {
    event.preventDefault();
    clearStatus();

    if (otp.length !== 6) {
      setError('Enter the 6-digit OTP sent to your email.');
      return;
    }
    if (secondsLeft <= 0) {
      setError('OTP has expired. Request a new OTP.');
      return;
    }

    try {
      setLoading(true);
      const result = await verifyOtp({ email: email.trim().toLowerCase(), otp });
      setMessage(typeof result === 'string' ? result : 'OTP verified successfully.');
      setStep(3);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleResetPassword(event) {
    event.preventDefault();
    clearStatus();

    if (newPassword.length < 8) {
      setError('New password must be at least 8 characters.');
      return;
    }
    if (newPassword !== confirmPassword) {
      setError('New password and confirm password do not match.');
      return;
    }

    try {
      setLoading(true);
      const result = await resetPassword({
        email: email.trim().toLowerCase(),
        otp,
        newPassword,
      });
      setMessage(typeof result === 'string' ? result : 'Password reset successfully. Redirecting to login...');
      window.setTimeout(() => navigate('/login', { replace: true }), 1200);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  const minutes = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const seconds = String(secondsLeft % 60).padStart(2, '0');

  return (
    <AuthLayout
      title="Recover account"
      subtitle="Reset your password and continue planning your travel journey."
      footerText="Remember your password?"
      footerLinkText="Back to login"
      footerLinkTo="/login"
    >
      <div className="steps">
        <span className={step >= 1 ? 'active' : ''}>Email</span>
        <span className={step >= 2 ? 'active' : ''}>OTP</span>
        <span className={step >= 3 ? 'active' : ''}>Reset</span>
      </div>

      {step === 1 && (
        <form className="auth-form" onSubmit={handleSendOtp}>
          <label className="field-group">
            <span>Registered Email</span>
            <div className="input-shell">
              <Mail size={19} />
              <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="Enter registered email" required />
            </div>
          </label>
          {error && <div className="alert error">{error}</div>}
          {message && <div className="alert success">{message}</div>}
          <button className="primary-btn" type="submit" disabled={loading}>{loading ? 'Sending OTP...' : 'Send OTP'}</button>
        </form>
      )}

      {step === 2 && (
        <form className="auth-form" onSubmit={handleVerifyOtp}>
          <label className="field-group">
            <span>Verification OTP</span>
            <div className="input-shell">
              <KeyRound size={19} />
              <input type="text" inputMode="numeric" value={otp} onChange={(event) => setOtp(event.target.value.replace(/\D/g, '').slice(0, 6))} placeholder="Enter 6-digit OTP" maxLength="6" required />
            </div>
          </label>
          <div className="otp-meta">OTP expires in {minutes}:{seconds}</div>
          {error && <div className="alert error">{error}</div>}
          {message && <div className="alert success">{message}</div>}
          <button className="primary-btn" type="submit" disabled={loading || secondsLeft <= 0}>{loading ? 'Verifying...' : 'Verify OTP'}</button>
          <button className="secondary-btn" type="button" onClick={handleResendOtp} disabled={loading}>{loading ? 'Please wait...' : 'Resend OTP'}</button>
          <button className="secondary-btn" type="button" onClick={() => { clearStatus(); setOtp(''); setSecondsLeft(0); setStep(1); }} disabled={loading}>Change Email</button>
        </form>
      )}

      {step === 3 && (
        <form className="auth-form" onSubmit={handleResetPassword}>
          <label className="field-group"><span>New Password</span><div className="input-shell"><LockKeyhole size={19} /><input type="password" value={newPassword} onChange={(event) => setNewPassword(event.target.value)} placeholder="Minimum 8 characters" minLength="8" required /></div></label>
          <label className="field-group"><span>Confirm New Password</span><div className="input-shell"><LockKeyhole size={19} /><input type="password" value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} placeholder="Re-enter new password" minLength="8" required /></div></label>
          {error && <div className="alert error">{error}</div>}
          {message && <div className="alert success">{message}</div>}
          <button className="primary-btn" type="submit" disabled={loading}>{loading ? 'Resetting...' : 'Reset Password'}</button>
        </form>
      )}

      <Link className="text-link center mt" to="/login">Go back to login</Link>
    </AuthLayout>
  );
}

export default ForgotPassword;
