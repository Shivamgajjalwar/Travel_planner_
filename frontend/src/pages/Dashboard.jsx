import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { getMyTrips } from '../api/trips.js';
import { getBudgetByTripId } from '../api/budget.js';
import { getExpensesByTripId } from '../api/expenses.js';
import { getRecommendations } from '../api/recommendations.js';
import DashboardSidebar from '../components/dashboard/DashboardSidebar.jsx';
import {
  Bell,
  CalendarDays,
  ChevronRight,
  CreditCard,
  LogOut,
  Menu,
  PlaneTakeoff,
  Plus,
  Route,
  Search,
  ShieldCheck,
  Sparkles,
  UsersRound,
  UserRound,
  WalletCards,
} from 'lucide-react';

import {
  mockAlerts,
  mockBookingDeals,
  mockBookingModes,
  mockTimeline,
} from '../mock/dashboardMockData.js';

function Dashboard() {
  const navigate = useNavigate();
  const { user, logout, refreshProfile } = useAuth();
  const email = user?.email || '';
  const displayName = user?.name || user?.fullName || (email ? email.split('@')[0] : 'Traveler');
  const [activeBookingMode, setActiveBookingMode] = useState('flights');
  const [searchNotice, setSearchNotice] = useState('');
  const [myTrips, setMyTrips] = useState([]);
  const [selectedTripId, setSelectedTripId] = useState('');
  const [budgetSummary, setBudgetSummary] = useState(null);
  const [recentExpenses, setRecentExpenses] = useState([]);
  const [topRecommendations, setTopRecommendations] = useState([]);
  useEffect(() => {
    refreshProfile().catch(() => {});
    const loadTrips = () => getMyTrips().then((trips) => {
      const nextTrips = Array.isArray(trips) ? trips : [];
      setMyTrips(nextTrips);
      setSelectedTripId((current) => current || String(nextTrips[0]?.id || ''));
    }).catch(() => setMyTrips([]));
    loadTrips();
    window.addEventListener('travel-planner-booking-updated', loadTrips);
    window.addEventListener('travel-planner-trip-updated', loadTrips);
    return () => { window.removeEventListener('travel-planner-booking-updated', loadTrips); window.removeEventListener('travel-planner-trip-updated', loadTrips); };
  }, [refreshProfile]);

  const selectedTrip = myTrips.find((trip) => String(trip.id) === selectedTripId) || null;
  useEffect(() => {
    if (!selectedTrip) { setBudgetSummary(null); setRecentExpenses([]); setTopRecommendations([]); return; }
    Promise.allSettled([getBudgetByTripId(selectedTrip.id), getExpensesByTripId(selectedTrip.id)]).then(([budgetResult, expensesResult]) => {
      const budget = budgetResult.status === 'fulfilled' ? budgetResult.value : null;
      setBudgetSummary(budget);
      setRecentExpenses(expensesResult.status === 'fulfilled' ? expensesResult.value.slice(0, 4) : []);
      if (budget && selectedTrip.destinationName) getRecommendations({ destination: selectedTrip.destinationName, budget: Number(budget.totalBudget), interests: ['NATURE'], travelType: 'SOLO', duration: 3 })
        .then((response) => setTopRecommendations([...(response.activities || []), ...(response.touristPlaces || [])].slice(0, 3))).catch(() => setTopRecommendations([]));
      else setTopRecommendations([]);
    });
  }, [selectedTrip]);

  const dashboardTrips = myTrips.slice(0, 3);
  const metrics = [
    { label: 'Active Trips', value: String(myTrips.filter((trip) => ['PLANNED', 'CONFIRMED', 'ONGOING'].includes(trip.status)).length).padStart(2, '0'), helper: `${myTrips.length} total trips`, icon: Route },
    { label: 'Current Budget', value: selectedTrip ? `₹${Number(budgetSummary?.totalBudget || 0).toLocaleString('en-IN')}` : '—', helper: selectedTrip ? selectedTrip.tripName : 'Select a trip', icon: WalletCards },
    { label: 'Spent', value: selectedTrip ? `₹${Number(budgetSummary?.totalSpent || 0).toLocaleString('en-IN')}` : '—', helper: selectedTrip ? 'Tracked expenses' : 'Select a trip', icon: CreditCard },
    { label: 'Remaining', value: selectedTrip ? `₹${Number(budgetSummary?.remainingBudget || 0).toLocaleString('en-IN')}` : '—', helper: selectedTrip ? 'Available to spend' : 'Select a trip', icon: WalletCards },
  ];
  const nextTrip = [...myTrips].filter((trip) => trip.status !== 'CANCELLED' && new Date(trip.endDate) >= new Date()).sort((a, b) => new Date(a.startDate) - new Date(b.startDate))[0];
  const formatDate = (value) => value ? new Date(`${value}T00:00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short' }) : '';


  const selectedBookingMode = mockBookingModes.find((mode) => mode.key === activeBookingMode) || mockBookingModes[0];

  function handleLogout() {
    logout();
    navigate('/', { replace: true });
  }

  function handleBookingSearch(event) {
    event.preventDefault();
    setSearchNotice(`${selectedBookingMode.label} search UI is ready. Demo only — booking backend/API is not implemented yet.`);
  }

  return (
    <main className="app-shell">
      <DashboardSidebar tripCount={myTrips.length} />

      <section className="app-main">
        <header className="app-topbar">
          <button className="menu-button" type="button" aria-label="Open menu">
            <Menu size={20} />
          </button>

          <div>
            <span className="top-kicker">Professional Travel Workspace</span>
            <h1>Welcome back, {displayName}</h1>
          </div>

          <div className="top-actions">
            <label className="global-search">
              <Search size={18} />
              <input placeholder="Search trips, places, budgets" />
            </label>
            <button className="icon-action" type="button" aria-label="Notifications">
              <Bell size={19} />
            </button>
            <button className="user-profile-action" type="button" onClick={() => navigate('/profile')}>
              <UserRound size={18} /> {displayName}
            </button>
            <button className="logout-action" type="button" onClick={handleLogout}>
              <LogOut size={18} /> Logout
            </button>
          </div>
        </header>

        <section className="overview-hero" id="overview">
          <div className="hero-copy">
            <span className="soft-pill">All-in-one travel planning</span>
            <h2>Plan itineraries, bookings, budgets, recommendations, and alerts from one clean dashboard.</h2>
            <p>
              A polished interface for travelers to manage trip dates, destinations, activities, collaborators,
              expenses, and destination reminders without jumping between different tools.
            </p>
            <div className="hero-actions">
              <button className="secondary-action" type="button">Explore destinations</button>
            </div>
          </div>

          <article className="boarding-card">
            <div className="boarding-top">
              <span>Next journey</span>
              <PlaneTakeoff size={28} />
            </div>
            <h3>{nextTrip?.tripName || 'Create your first trip'}</h3>
            <div className="boarding-route">
              <div><strong>Travel Plan</strong><span>Trip</span></div>
              <i />
              <div><strong>{nextTrip?.destinationName || 'No destination yet'}</strong><span>Destination</span></div>
            </div>
            <div className="boarding-meta">
              <span><CalendarDays size={16} /> {nextTrip ? `${formatDate(nextTrip.startDate)} - ${formatDate(nextTrip.endDate)}` : 'Add dates'}</span>
              <span><UsersRound size={16} /> {nextTrip?.tripType || 'New trip'}</span>
            </div>
          </article>
        </section>

        <section className="metric-grid">
          {metrics.map((item) => {
            const Icon = item.icon;
            return (
              <article className="metric-card" key={item.label}>
                <div className="metric-icon"><Icon size={22} /></div>
                <span>{item.label}</span>
                <strong>{item.value}</strong>
                <p>{item.helper}</p>
              </article>
            );
          })}
        </section>

        <section className="panel-card" style={{ marginBottom: '24px' }}>
          <div className="panel-title-row">
            <div><span className="section-tag">NEW BOOKING</span><h3>Create New Trip</h3><p>Start a guided destination-to-payment booking flow.</p></div>
            <button className="link-action" type="button" onClick={() => navigate('/dashboard/create-trip')}>Start Planning <ChevronRight size={16} /></button>
          </div>
        </section>

        <section className="content-layout">
          <article className="panel-card large" id="itinerary">
            <div className="panel-title-row">
              <div>
                <span className="section-tag">Itinerary management</span>
                <h3>Trip Portfolio</h3>
              </div>
              <div className="planner-actions">
                {myTrips.length > 0 && <select value={selectedTripId} onChange={(event) => setSelectedTripId(event.target.value)} aria-label="Select trip for dashboard summaries">{myTrips.map((trip) => <option key={trip.id} value={trip.id}>{trip.tripName}</option>)}</select>}
                <button className="link-action" type="button" onClick={() => navigate('/my-trips')}>View all <ChevronRight size={16} /></button>
              </div>
            </div>

            <div className="trip-board">
              {dashboardTrips.length ? dashboardTrips.map((trip) => (
                <div className="trip-item" key={trip.id}>
                  <div>
                    <span className="status-badge">{trip.status}</span>
                    <h4>{trip.tripName}</h4>
                    <p>{trip.destinationName} · {formatDate(trip.startDate)} - {formatDate(trip.endDate)}</p>
                  </div>
                  <div className="trip-side">
                    <strong>{trip.budget == null ? 'No budget' : `₹${Number(trip.budget).toLocaleString('en-IN')}`}</strong>
                    <span>{trip.tripType}</span>
                  </div>
                </div>
              )) : <p className="planner-note">No trips yet. Create a trip to see its budget and expenses here.</p>}
            </div>
          </article>

          <article className="panel-card timeline-card">
            <div className="panel-title-row compact">
              <div>
                <span className="section-tag">Daily schedule · Demo data</span>
                <h3>Goa Timeline</h3>
              </div>
            </div>
            <div className="timeline-list">
              {mockTimeline.map((item) => (
                <div className="timeline-item" key={`${item.day}-${item.time}-${item.title}`}>
                  <div className="timeline-dot" />
                  <div>
                    <span>{item.day} · {item.time}</span>
                    <h4>{item.title}</h4>
                    <p>{item.meta}</p>
                  </div>
                </div>
              ))}
            </div>
          </article>
        </section>

        <section className="booking-search-panel" id="booking">
          <div className="booking-search-head">
            <div>
              <span className="section-tag">Search & booking · Demo UI</span>
              <h3>Book your journey</h3>
              <p>Choose flights, trains, buses, hotels, or vehicles and search routes in one professional booking area.</p>
            </div>
            <span className="booking-secure-badge"><ShieldCheck size={17} /> Trusted planning workspace</span>
          </div>

          <div className="booking-tabs">
            {mockBookingModes.map((mode) => {
              const Icon = mode.icon;
              return (
                <button
                  className={`booking-tab ${activeBookingMode === mode.key ? 'active' : ''}`}
                  type="button"
                  key={mode.key}
                  onClick={() => {
                    setActiveBookingMode(mode.key);
                    setSearchNotice('');
                  }}
                >
                  <Icon size={21} />
                  <span>{mode.label}</span>
                </button>
              );
            })}
          </div>

          <form className="booking-form" onSubmit={handleBookingSearch}>
            {activeBookingMode !== 'hotels' && (
              <div className="trip-type-row">
                <button className="trip-pill active" type="button">One way</button>
                <button className="trip-pill" type="button">Round trip</button>
                <button className="trip-pill" type="button">Multi city</button>
              </div>
            )}

            <div className="booking-fields">
              <label className="booking-field">
                <span>{activeBookingMode === 'hotels' ? 'City / Hotel / Area' : 'From'}</span>
                <input placeholder={activeBookingMode === 'hotels' ? 'Goa, Mumbai, Delhi' : 'Nagpur'} />
                <small>{activeBookingMode === 'hotels' ? 'Search destination or stay area' : 'Departure city or station'}</small>
              </label>

              {activeBookingMode !== 'hotels' && (
                <button className="swap-button" type="button" aria-label="Swap route">↔</button>
              )}

              {activeBookingMode !== 'hotels' && (
                <label className="booking-field">
                  <span>To</span>
                  <input placeholder={activeBookingMode === 'vehicles' ? 'Pickup / drop location' : 'Goa'} />
                  <small>{activeBookingMode === 'vehicles' ? 'Drop city or local destination' : 'Arrival city or station'}</small>
                </label>
              )}

              <label className="booking-field">
                <span>{activeBookingMode === 'hotels' ? 'Check-in' : 'Departure'}</span>
                <input type="date" />
                <small>Select travel date</small>
              </label>

              <label className="booking-field">
                <span>{activeBookingMode === 'hotels' ? 'Check-out' : activeBookingMode === 'vehicles' ? 'Return / Drop' : 'Return'}</span>
                <input type="date" />
                <small>{activeBookingMode === 'trains' || activeBookingMode === 'buses' ? 'Optional' : 'Add return date'}</small>
              </label>

              <label className="booking-field">
                <span>
                  {activeBookingMode === 'hotels'
                    ? 'Guests & Rooms'
                    : activeBookingMode === 'vehicles'
                      ? 'Vehicle Type'
                      : 'Travelers / Class'}
                </span>
                <select defaultValue="">
                  <option value="" disabled>Choose option</option>
                  {activeBookingMode === 'hotels' && <option>2 Adults · 1 Room</option>}
                  {activeBookingMode === 'vehicles' && <option>Hatchback · AC</option>}
                  {activeBookingMode === 'vehicles' && <option>Sedan · AC</option>}
                  {activeBookingMode === 'vehicles' && <option>SUV · AC</option>}
                  {activeBookingMode !== 'hotels' && activeBookingMode !== 'vehicles' && <option>1 Adult · Economy</option>}
                  {activeBookingMode !== 'hotels' && activeBookingMode !== 'vehicles' && <option>2 Adults · Economy</option>}
                  {activeBookingMode === 'trains' && <option>Sleeper / 3AC</option>}
                </select>
                <small>Customize passenger details</small>
              </label>
            </div>

            <div className="booking-submit-row">
              <div className="booking-note">
                <strong>{selectedBookingMode.label}</strong>
                <span>Search now, then save selected options into your trip itinerary.</span>
              </div>
              <button className="booking-search-btn" type="submit">
                <Search size={19} /> {selectedBookingMode.cta}
              </button>
            </div>

            {searchNotice && <div className="booking-notice">{searchNotice}</div>}
          </form>

          <div className="booking-deals">
            {mockBookingDeals.map((deal) => (
              <article key={deal.title}>
                <span>{deal.value}</span>
                <strong>{deal.title}</strong>
                <p>{deal.text}</p>
              </article>
            ))}
          </div>
        </section>

        <section className="content-layout two-col">
          <article className="panel-card" id="budget">
            <div className="panel-title-row compact">
              <div>
                <span className="section-tag">Budget tracker</span>
                <h3>Recent Expenses</h3>
              </div>
              <CreditCard size={20} />
            </div>
            <div className="budget-list">
              {recentExpenses.length ? recentExpenses.map((item) => (
                <div className="budget-row" key={item.id}>
                  <div>
                    <span>{item.category} · {item.title}</span>
                    <strong>₹{Number(item.amount || 0).toLocaleString('en-IN')}</strong>
                  </div>
                  <div className="budget-bar"><i style={{ width: `${Math.min(100, budgetSummary?.totalBudget ? (Number(item.amount) / Number(budgetSummary.totalBudget)) * 100 : 0)}%` }} /></div>
                </div>
              )) : <p className="planner-note">No expenses have been recorded for the current trip.</p>}
            </div>
          </article>

          <article className="panel-card" id="alerts">
            <div className="panel-title-row compact">
              <div>
                <span className="section-tag">Notifications · Demo data</span>
                <h3>Alerts & Tips</h3>
              </div>
            </div>
            <div className="alert-stack">
              {mockAlerts.map((alert) => {
                const Icon = alert.icon;
                return (
                  <div className="mini-alert" key={alert.title}>
                    <div><Icon size={18} /></div>
                    <span><strong>{alert.title}</strong>{alert.text}</span>
                  </div>
                );
              })}
            </div>
          </article>
        </section>

        <section className="recommendation-strip">
          <div>
            <span className="section-tag">Recommendations</span>
            <h3>Personalized destination ideas</h3>
            <p>Suggestions based on the current trip’s destination and budget.</p>
          </div>
          <div className="recommendation-cards">
            {topRecommendations.length ? topRecommendations.map((item) => <article key={item.id}><Sparkles size={20} /><strong>{item.name}</strong><span>{item.description || `${item.costLevel} cost option`}</span></article>) : <article><Sparkles size={20} /><strong>No recommendations yet</strong><span>Create a budget for a trip to load suggestions.</span></article>}
          </div>
        </section>
      </section>
    </main>
  );
}

export default Dashboard;
