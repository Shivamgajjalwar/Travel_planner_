import React from 'react';
import { Link, NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext.jsx';
import 'bootstrap/dist/css/bootstrap.min.css';
import {
  Plane,
  TrainFront,
  BusFront,
  Car,
  Lightbulb,
} from 'lucide-react';
import logo from '../../assets/travel.jpg';

const primaryLinks = [
  { to: '/flights', label: 'Flights', icon: Plane },
  { to: '/trains', label: 'Trains', icon: TrainFront },
  { to: '/buses', label: 'Buses', icon: BusFront },
  { to: '/cabs', label: 'Cabs', icon: Car },
  { to: '/recommendations', label: 'Recommendations', icon: Lightbulb },
];

function Navbar() {
  const { isAuthenticated } = useAuth();
  return (
    <>
      <style>
        {`
        .travel-navbar {
          background: rgba(255, 255, 255, 0.96);
          position: fixed;
          top: 0;
          left: 0;
          right: 0;
          width: 100%;
          z-index: 1000;
          box-shadow: 0 10px 30px rgba(15, 23, 42, 0.10);
          backdrop-filter: blur(14px);
          border-bottom: 1px solid #e8eef7;
        }

        .travel-navbar .container-fluid {
          padding: 8px 18px !important;
          gap: 14px;
        }

        .travel-logo {
          height: 54px;
          width: 98px;
          object-fit: cover;
          border-radius: 14px;
          box-shadow: 0 8px 18px rgba(15, 23, 42, 0.12);
        }

        .travel-nav-scroll {
          display: flex;
          align-items: center;
          gap: 6px;
          overflow-x: auto;
          scrollbar-width: thin;
          padding: 4px 4px 6px;
        }

        .travel-nav-link {
          color: #475569 !important;
          font-weight: 700;
          transition: all 0.25s ease;
          padding: 8px 10px !important;
          border-radius: 16px;
          min-width: 76px;
          white-space: nowrap;
          text-align: center;
          border: 1px solid transparent;
        }

        .travel-nav-link svg {
          margin-bottom: 3px;
        }

        .travel-nav-link:hover {
          color: #2563eb !important;
          background: #eff6ff;
          border-color: #dbeafe;
          transform: translateY(-2px);
        }

        .travel-nav-link.active {
          color: #1d4ed8 !important;
          background: linear-gradient(135deg, #eff6ff, #dbeafe);
          border-color: #bfdbfe;
          box-shadow: 0 8px 18px rgba(37, 99, 235, 0.15);
        }

        .login-pill {
          border-radius: 999px;
          padding: 10px 18px !important;
          background: linear-gradient(135deg, #2563eb, #0ea5e9);
          color: white !important;
          font-weight: 800;
          box-shadow: 0 10px 20px rgba(37, 99, 235, 0.22);
        }

        .login-pill:hover {
          color: white !important;
          transform: translateY(-2px);
        }

        @media (max-width: 991px) {
          .travel-navbar .container-fluid {
            align-items: stretch;
          }

          .travel-nav-scroll {
            width: 100%;
            padding-top: 10px;
          }

          .login-pill {
            display: inline-flex;
            justify-content: center;
            margin: 8px 0;
          }
        }
        `}
      </style>

      <nav className="navbar navbar-expand-lg navbar-light travel-navbar">
        <div className="container-fluid">
          <Link className="navbar-brand d-flex align-items-center" to="/">
            <img src={logo} alt="Travel Planner Logo" className="travel-logo" />
          </Link>

          <button
            className="navbar-toggler"
            type="button"
            data-bs-toggle="collapse"
            data-bs-target="#navbarNav"
            aria-controls="navbarNav"
            aria-expanded="false"
            aria-label="Toggle navigation"
          >
            <span className="navbar-toggler-icon"></span>
          </button>

          <div className="collapse navbar-collapse" id="navbarNav">
            <div className="travel-nav-scroll mx-auto">
              {primaryLinks.map(({ to, label, icon: Icon }) => (
                <NavLink
                  key={to}
                  to={to === '/my-trips' && !isAuthenticated ? '/login' : to}
                  className={({ isActive }) =>
                    `travel-nav-link nav-link d-flex flex-column align-items-center ${isActive ? 'active' : ''}`
                  }
                >
                  <Icon size={18} />
                  <span>{label}</span>
                </NavLink>
              ))}
            </div>

            <div className="navbar-nav ms-lg-3">
              {isAuthenticated ? (
                <NavLink className="nav-link login-pill" to="/dashboard">Go to Dashboard</NavLink>
              ) : (
                <><NavLink className="nav-link me-2" to="/register">Register</NavLink><NavLink className="nav-link login-pill" to="/login">Login</NavLink></>
              )}
            </div>
          </div>
        </div>
      </nav>
    </>
  );
}

export default Navbar;
