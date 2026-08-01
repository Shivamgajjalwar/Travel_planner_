import { useCallback, useEffect, useMemo, useState } from 'react';
import ApiErrorAlert from '../components/ApiErrorAlert.jsx';
import { getMyTrips } from '../api/trips.js';
import { getRecommendations } from '../api/recommendations.js';
import '../styles/PlannerModules.css';

const INTERESTS = ['NATURE', 'ADVENTURE', 'CULTURE', 'LUXURY', 'FAMILY', 'RELAXATION', 'SHOPPING', 'NIGHTLIFE', 'FOOD'];
const TRAVEL_TYPES = ['SOLO', 'COUPLE', 'FAMILY', 'FRIENDS', 'BUSINESS'];
const title = (value) => String(value || '').replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

export default function RecommendationsPage() {
  const [form, setForm] = useState({ destination: '', budget: '25000', interest: 'NATURE', travelType: 'SOLO', duration: '3' });
  const [data, setData] = useState(null); const [loading, setLoading] = useState(false); const [error, setError] = useState(null);
  useEffect(() => { getMyTrips().then((trips) => { const trip = trips[0]; if (trip) setForm((current) => ({ ...current, destination: trip.destinationName || current.destination, budget: String(trip.budget || current.budget) })); }).catch(() => {}); }, []);
  const items = useMemo(() => !data ? [] : [['Activities', data.activities], ['Restaurants', data.restaurants], ['Tourist places', data.touristPlaces], ['Hotels', data.hotels]].flatMap(([category, values]) => (values || []).map((item) => ({ ...item, category }))), [data]);
  const load = useCallback(async (event) => {
    event?.preventDefault();
    const budget = Number(form.budget); const duration = Number(form.duration);
    if (!form.destination.trim() || !(budget > 0) || !(duration > 0)) { setError({ message: 'Enter a destination, a positive budget, and trip duration.' }); return; }
    setLoading(true); setError(null);
    try { setData(await getRecommendations({ destination: form.destination.trim(), budget, interests: [form.interest], travelType: form.travelType, duration })); }
    catch (requestError) { setError(requestError); setData(null); }
    finally { setLoading(false); }
  }, [form]);
  return <main className="planner-page"><header className="planner-header"><div><p>Personalized trip ideas</p><h1>Recommendations</h1><p>Recommendations are generated from your destination, budget, travel type, and interests.</p></div></header>
    <form className="planner-form recommendation-controls" onSubmit={load}>
      <label>Destination<input value={form.destination} onChange={(e) => setForm({ ...form, destination: e.target.value })} placeholder="Goa" required /></label><label>Budget<input type="number" min="1" value={form.budget} onChange={(e) => setForm({ ...form, budget: e.target.value })} required /></label>
      <label>Travel type<select value={form.travelType} onChange={(e) => setForm({ ...form, travelType: e.target.value })}>{TRAVEL_TYPES.map((value) => <option key={value} value={value}>{title(value)}</option>)}</select></label>
      <label>Interest<select value={form.interest} onChange={(e) => setForm({ ...form, interest: e.target.value })}>{INTERESTS.map((value) => <option key={value} value={value}>{title(value)}</option>)}</select></label>
      <label>Days<input type="number" min="1" value={form.duration} onChange={(e) => setForm({ ...form, duration: e.target.value })} required /></label><button className="planner-button" disabled={loading}>{loading ? 'Loading…' : 'Get Recommendations'}</button>
    </form>
    {error && <><ApiErrorAlert error={error} className="planner-error" /><button className="planner-button secondary" onClick={() => void load()}>Retry</button></>}
    {loading && <div className="planner-state planner-section">Loading recommendations…</div>}
    {!loading && data && <section className="planner-section"><p className="planner-note">Suggestions for <strong>{data.destination}</strong> · Cost level: <strong>{title(data.budgetLevel)}</strong></p>{items.length ? <div className="recommendations-grid">{items.map((item) => <article className="recommendation-card" key={`${item.category}-${item.id}`}><span className="section-tag">{item.category}</span><h3>{item.name}</h3><p>{item.description || 'No description available.'}</p><div className="recommendation-meta"><span>Cost: {title(item.costLevel)}</span><span>Rating: {item.rating ?? '—'}</span><span>Match: {item.matchScore ?? 0}%</span>{(item.matchedInterests || []).map((interest) => <span key={interest}>{title(interest)}</span>)}</div></article>)}</div> : <div className="planner-state">No recommendations matched these preferences. Try a different interest or budget.</div>}</section>}
    {!loading && !data && !error && <div className="planner-state planner-section">Choose your travel preferences to load recommendations.</div>}
  </main>;
}
