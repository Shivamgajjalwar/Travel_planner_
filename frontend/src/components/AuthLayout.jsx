import { Link } from 'react-router-dom';
import {
  CalendarCheck,
  CheckCircle2,
  MapPinned,
  PlaneTakeoff,
  Sparkles,
} from 'lucide-react';

function AuthLayout({ title, subtitle, children, footerText, footerLinkText, footerLinkTo, showHomeButton = false }) {
  return (
    <main className="auth-page">
      <section className="brand-panel">
        <div className="decor decor-one" />
        <div className="decor decor-two" />
        <div className="decor decor-three" />

        <div className="brand-topbar">
          <div className="brand-logo">
            <div className="logo-mark">
              <MapPinned size={27} />
            </div>
            <span>Travel Planner</span>
          </div>
          <span className="brand-pill">Smart trip planning</span>
        </div>

        <div className="hero-content">
          <span className="eyebrow">Personal travel dashboard</span>
          <h1>Design your journey before you pack your bags.</h1>
          <p>
            Save destinations, organize dates, plan stays, and keep every trip detail in one polished workspace.
          </p>
        </div>

        <div className="hero-showcase">
          <div className="trip-ticket">
            <div className="ticket-header">
              <div>
                <span>Featured plan</span>
                <h3>Goa Weekend</h3>
              </div>
              <div className="ticket-icon">
                <PlaneTakeoff size={24} />
              </div>
            </div>

            <div className="route-map">
              <div>
                <strong>Nagpur</strong>
                <small>Start</small>
              </div>
              <span className="route-path" />
              <div>
                <strong>Goa</strong>
                <small>Destination</small>
              </div>
            </div>

            <div className="ticket-meta">
              <span><CalendarCheck size={17} /> 3 days</span>
              <span><Sparkles size={17} /> 5 places</span>
            </div>
          </div>

          <div className="floating-card card-one">
            <CheckCircle2 size={18} /> Hotel saved
          </div>
          <div className="floating-card card-two">
            <Sparkles size={18} /> Beach sunset plan
          </div>
        </div>
      </section>

      <section className="form-panel">
        {showHomeButton && <Link className="auth-home-link" to="/">Home</Link>}
        <div className="auth-card">
          <div className="card-heading">
            <span className="form-badge">Travel Planner</span>
            <h2>{title}</h2>
            <p>{subtitle}</p>
          </div>

          {children}

          {footerText && (
            <p className="auth-footer">
              {footerText}{' '}
              <Link to={footerLinkTo}>{footerLinkText}</Link>
            </p>
          )}
        </div>
      </section>
    </main>
  );
}

export default AuthLayout;
