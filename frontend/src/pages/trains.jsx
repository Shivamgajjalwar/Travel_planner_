import { useEffect, useMemo, useState } from 'react';
import { Search, X } from 'lucide-react';
import { useLocation, useNavigate } from 'react-router-dom';
import xyzb from '../assets/rail.png';
import { useAuth } from '../context/AuthContext.jsx';
import { useBooking } from '../context/BookingContext.jsx';
import { getTrainDetails, searchStations, searchTrains } from '../api/trains.js';
import { estimateTrainFare } from '../services/trainFareEstimator.js';
import { resolveDestination } from '../services/destinationResolver.js';

const DAY_NAMES = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
const runningDays = (value) => {
  if (Array.isArray(value)) return value.join(' ');
  const days = String(value || '').replace(/[^01]/g, '');
  return days.length === 7 ? days.split('').flatMap((enabled, index) => enabled === '1' ? [DAY_NAMES[index]] : []).join(' ') : String(value || '');
};
const classes = (train) => (train.seats || []).map((seat) => seat.class || seat.seatClass).filter(Boolean);
const stationExactMatch = (items, value) => items.filter((item) => [item.name, item.code].some((candidate) => String(candidate).trim().toLowerCase() === value.trim().toLowerCase()));

export function TrainSearch({ onTrainSelected, embedded = false }) {
  const navigate = useNavigate(); const location = useLocation(); const { isAuthenticated } = useAuth(); const { booking, updateBooking } = useBooking();
  const today = new Date().toISOString().slice(0, 10);
  const [searchParams, setSearchParams] = useState(() => ({ source: booking.origin || '', destination: booking.destination?.city || '', sourceCode: '', destinationCode: '', departDate: booking.travelDate || '', passengers: String(booking.travellers || 1), seatClass: '' }));
  const [trains, setTrains] = useState([]); const [suggestions, setSuggestions] = useState({ source: [], destination: [] });
  const [query, setQuery] = useState({ field: '', value: '' }); const [selectedFilters, setSelectedFilters] = useState({});
  const [sort, setSort] = useState('price'); const [loading, setLoading] = useState(false); const [error, setError] = useState('');
  const [selectedTrain, setSelectedTrain] = useState(null); const [choiceTrain, setChoiceTrain] = useState(null);

  useEffect(() => {
    if (!query.field || query.value.trim().length < 2) return undefined;
    const timer = window.setTimeout(async () => {
      try { const items = await searchStations(query.value); setSuggestions((current) => ({ ...current, [query.field]: items })); }
      catch (requestError) { setSuggestions((current) => ({ ...current, [query.field]: [] })); setError(requestError.message || 'Unable to retrieve station suggestions.'); }
    }, 250);
    return () => window.clearTimeout(timer);
  }, [query]);

  const change = ({ target: { name, value } }) => {
    setSearchParams((current) => ({ ...current, [name]: value, ...(name === 'source' ? { sourceCode: '' } : {}), ...(name === 'destination' ? { destinationCode: '' } : {}) }));
    if (name === 'source' || name === 'destination') setQuery({ field: name, value });
  };
  const chooseStation = (field, station) => {
    setSearchParams((current) => ({ ...current, [field]: station.name, [field === 'source' ? 'sourceCode' : 'destinationCode']: station.code }));
    setSuggestions((current) => ({ ...current, [field]: [] }));
  };
  const resolveStation = async (field) => {
    const codeKey = field === 'source' ? 'sourceCode' : 'destinationCode';
    if (searchParams[codeKey]) return { name: searchParams[field], code: searchParams[codeKey] };
    const matches = stationExactMatch(await searchStations(searchParams[field]), searchParams[field]);
    if (matches.length === 1) return matches[0];
    setSuggestions((current) => ({ ...current, [field]: matches }));
    throw new Error(matches.length > 1 ? `Choose the ${field} station from the matching suggestions.` : `Enter a valid ${field} station.`);
  };
  const handleSearch = async (event) => {
    event?.preventDefault(); setError('');
    if (!searchParams.source.trim() || !searchParams.destination.trim()) return setError('Enter both departure and arrival stations.');
    try {
      setLoading(true);
      const [source, destination] = await Promise.all([resolveStation('source'), resolveStation('destination')]);
      const criteria = { ...searchParams, source: source.name, destination: destination.name, sourceCode: source.code, destinationCode: destination.code };
      setSearchParams(criteria); updateBooking({ publicSearches: { ...booking.publicSearches, TRAIN: { criteria } } });
      const items = await searchTrains(source.code, destination.code);
      setTrains(items.map((train) => ({ ...train, source: source.name, destination: destination.name, image: train.image || xyzb })));
    } catch (requestError) { setTrains([]); setError(requestError.message || 'Unable to retrieve live train data.'); }
    finally { setLoading(false); }
  };
  const enrich = async (train) => {
    try {
      const details = await getTrainDetails(train.trainNo || train.id, { from: searchParams.sourceCode, to: searchParams.destinationCode, travelClass: searchParams.seatClass });
      const detailSeats = details.availableClasses?.map((value) => ({ class: value })) || details.fares?.map((fare) => ({ class: fare.seatClass })) || [];
      return { ...train, ...details, duration: details.journeyTime || train.duration, distance: details.distance || train.distance, seats: detailSeats.length ? detailSeats : train.seats };
    } catch { return train; }
  };
  const openTrain = async (train) => setSelectedTrain(await enrich(train));
  const types = useMemo(() => [...new Set(trains.map((train) => train.type).filter(Boolean))], [trains]);
  const visible = useMemo(() => trains.filter((train) => !types.some((type) => selectedFilters[type]) || selectedFilters[train.type])
    .sort((left, right) => sort === 'duration' ? durationMinutes(left.duration) - durationMinutes(right.duration) : estimateTrainFare({ travelClass: searchParams.seatClass || classes(left)[0], type: left.type, distance: left.distance }) - estimateTrainFare({ travelClass: searchParams.seatClass || classes(right)[0], type: right.type, distance: right.distance })), [trains, selectedFilters, types, sort, searchParams.seatClass]);
  const selectForBooking = (train) => {
    const estimatedFare = estimateTrainFare({ travelClass: searchParams.seatClass || classes(train)[0], type: train.type, distance: train.distance });
    setChoiceTrain({ ...train, estimatedFare, runningDays: runningDays(train.runningDays) });
  };
  const continueBooking = async (bookingType) => {
    try {
      setError('');
      const train = choiceTrain;
      const destination = bookingType === 'COMPLETE_TRIP' ? await resolveDestination(searchParams.destination) : booking.destination;
      updateBooking({ bookingType, selectedTrain: train, pendingSelection: null, transport: 'TRAIN', origin: searchParams.source, travelDate: searchParams.departDate, travellers: Number(searchParams.passengers), transportCost: train.estimatedFare, ...(destination ? { destination } : {}) });
      setChoiceTrain(null); navigate(bookingType === 'TRAIN_ONLY' ? '/dashboard/create-trip/payment' : '/dashboard/create-trip/details');
    } catch (requestError) { setError(requestError.message || 'Unable to resolve the selected destination.'); }
  };
  const beginBooking = async (train) => {
    if (onTrainSelected) {
      try {
        setError('');
        await onTrainSelected({ ...train, estimatedFare: fare(train), runningDays: runningDays(train.runningDays) }, searchParams);
      } catch (requestError) { setError(requestError.message || 'Unable to save the selected train.'); }
      return;
    }
    if (!isAuthenticated) { updateBooking({ pendingSelection: { type: 'TRAIN', selectionId: train.id, returnTo: `${location.pathname}${location.search}` } }); navigate('/login', { state: { from: location, authMessage: 'Please log in to continue with this train booking.' } }); return; }
    selectForBooking(train);
  };
  const fare = (train) => estimateTrainFare({ travelClass: searchParams.seatClass || classes(train)[0], type: train.type, distance: train.distance });

  return <div style={{ backgroundColor: '#f5f7fa', minHeight: '100vh' }}><header style={{ background: 'linear-gradient(135deg, #fff 0%, #f8f9fb 100%)', borderBottom: '1px solid #e8ecf1', padding: '16px 0', boxShadow: '0 2px 8px rgba(0,0,0,.05)' }}><div style={{ maxWidth: 1400, margin: '0 auto', padding: '0 20px' }}>{!embedded && <div style={{ display: 'flex', alignItems: 'center', gap: 10, color: '#003580', marginBottom: 20 }}><img src={xyzb} alt="Train" style={{ width: 50, height: 50, objectFit: 'contain' }}/><h1 style={{ margin: 0, fontSize: 32 }}>Train Tickets</h1></div>}<form onSubmit={handleSearch} style={{ background: '#fff', borderRadius: 8, padding: 20, display: 'grid', gridTemplateColumns: '1fr 1fr 1fr 1fr 1fr auto', gap: 15, alignItems: 'end', boxShadow: '0 4px 12px rgba(0,0,0,.08)' }}>
    {['source', 'destination'].map((field) => <div key={field} style={{ position: 'relative' }}><label style={labelStyle}>{field === 'source' ? 'FROM' : 'TO'}</label><input required name={field} value={searchParams[field]} onChange={change} placeholder={field === 'source' ? 'Departure station' : 'Arrival station'} style={inputStyle}/>{suggestions[field].length > 0 && <div style={suggestionStyle}>{suggestions[field].map((station) => <button type="button" key={station.code} onClick={() => chooseStation(field, station)} style={suggestionButton}>{station.name} ({station.code})</button>)}</div>}</div>)}
    <div><label style={labelStyle}>DEPART</label><input required type="date" min={today} name="departDate" value={searchParams.departDate} onChange={change} style={inputStyle}/></div><div><label style={labelStyle}>PASSENGERS</label><select name="passengers" value={searchParams.passengers} onChange={change} style={inputStyle}>{[1,2,3,4,5].map((value) => <option key={value} value={value}>{value} Passenger{value > 1 ? 's' : ''}</option>)}</select></div><div><label style={labelStyle}>CLASS</label><select name="seatClass" value={searchParams.seatClass} onChange={change} style={inputStyle}><option value="">Any class</option>{['1A','2A','3A','3E','SL','CC','EC','2S'].map((value) => <option key={value}>{value}</option>)}</select></div><button type="submit" disabled={loading} style={searchButton}><Search size={17}/>{loading ? 'Searching...' : 'Search'}</button></form></div></header>
    {error && <p style={{ maxWidth: 1360, margin: '20px auto 0', padding: 12, color: '#b42318', background: '#fef3f2', borderRadius: 6 }}>{error}</p>}<div style={{ maxWidth: 1400, margin: '0 auto', padding: '30px 20px', display: 'grid', gridTemplateColumns: '280px 1fr', gap: 30 }}><aside style={sidebarStyle}><h3>Filters</h3>{types.length > 0 && <><h4 style={filterTitle}>Train Type</h4>{types.map((type) => <label key={type} style={filterLabel}><input type="checkbox" checked={!!selectedFilters[type]} onChange={() => setSelectedFilters((current) => ({ ...current, [type]: !current[type] }))}/>{type}</label>)}</>}</aside><main><div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 25 }}><div><h2 style={{ margin: 0 }}>{trains.length} Trains Found</h2>{trains.length > 0 && <p style={{ color: '#666' }}>{searchParams.source} → {searchParams.destination}</p>}</div><select value={sort} onChange={(event) => setSort(event.target.value)} style={{ ...inputStyle, width: 'auto' }}><option value="price">Estimated Fare</option><option value="duration">Journey Duration</option></select></div>{trains.length > 0 && <p style={{ color: '#666', fontSize: 13 }}>Estimated Fare is a deterministic estimate, not a live ticket price.</p>}<div style={{ display: 'grid', gap: 20 }}>{loading ? <p>Loading live trains...</p> : visible.map((train) => <article key={train.id} style={cardStyle}><img src={train.image} alt="Indian Railways" style={{ width: 180, height: 120, objectFit: 'cover', borderRadius: 8 }}/><div><h3 style={{ margin: '0 0 5px' }}>{train.name || train.trainNo}</h3><p style={muted}>Train Number: {train.trainNo}</p><div style={{ display: 'flex', gap: 16, alignItems: 'center' }}><strong>{train.departTime || '—'}</strong>{train.duration && <span style={muted}>{train.duration}{train.distance ? ` · ${train.distance}` : ''}</span>}<strong>{train.arrivalTime || '—'}</strong></div><p style={muted}>{train.source} → {train.destination}</p>{train.runningDays && <p style={muted}>Running Days: {runningDays(train.runningDays)}</p>}{classes(train).length > 0 && <p style={muted}>Available Classes: {classes(train).join(', ')}</p>}<button onClick={() => openTrain(train)} style={detailsButton}>View details</button></div><div style={{ textAlign: 'right', minWidth: 160 }}><span style={muted}>Estimated Fare</span><strong style={{ display: 'block', fontSize: 22, color: '#667eea' }}>₹{fare(train).toLocaleString('en-IN')}</strong><small>per person</small><button data-booking-action data-booking-type="TRAIN" data-booking-selection-id={train.id} onClick={() => beginBooking(train)} style={{ ...searchButton, marginTop: 12, width: '100%' }}>Book Now</button></div></article>)}{!loading && trains.length === 0 && <p style={{ color: '#666', textAlign: 'center', padding: 40 }}>Search for trains between two stations to see live results.</p>}{!loading && trains.length > 0 && visible.length === 0 && <p>No trains match the selected filters.</p>}</div></main></div>
    {selectedTrain && <TrainDetails train={selectedTrain} onClose={() => setSelectedTrain(null)} onBook={() => { setSelectedTrain(null); beginBooking(selectedTrain); }} fare={fare(selectedTrain)}/>} {choiceTrain && <BookingChoice train={choiceTrain} onClose={() => setChoiceTrain(null)} onChoose={continueBooking}/>}</div>;
}

export default function TrainsPage() {
  return <TrainSearch />;
}

function TrainDetails({ train, onClose, onBook, fare }) { return <div style={backdrop}><section style={modal}><button onClick={onClose} style={closeButton}><X/></button><h2>{train.name || train.trainNo}</h2><p style={muted}>Train Number: {train.trainNo}</p><p><strong>{train.departTime || '—'}</strong> → <strong>{train.arrivalTime || '—'}</strong>{train.duration && ` · ${train.duration}`}</p>{train.runningDays && <p>Running Days: {runningDays(train.runningDays)}</p>}{classes(train).length > 0 && <p>Available Classes: {classes(train).join(', ')}</p>}<p><span style={muted}>Estimated Fare</span><strong style={{ marginLeft: 8 }}>₹{fare.toLocaleString('en-IN')}</strong></p><button data-booking-action data-booking-type="TRAIN" data-booking-selection-id={train.id} onClick={onBook} style={searchButton}>Book Now</button></section></div>; }
function BookingChoice({ train, onClose, onChoose }) { return <div style={backdrop}><section style={modal}><button onClick={onClose} style={closeButton}><X/></button><h2>Choose how you’d like to continue</h2><p>{train.name} · {train.trainNo} · Estimated Fare ₹{train.estimatedFare.toLocaleString('en-IN')}</p><button onClick={() => onChoose('COMPLETE_TRIP')} style={choiceButton}><strong>Plan Complete Trip</strong><span>Continue with destination planning and payment.</span></button><button onClick={() => onChoose('TRAIN_ONLY')} style={choiceButton}><strong>Quick Booking</strong><span>Continue directly to payment.</span></button></section></div>; }
const durationMinutes = (value) => { const parts = String(value || '').match(/(\d+)\s*h(?:\s*(\d+)\s*m)?/i); return parts ? Number(parts[1]) * 60 + Number(parts[2] || 0) : Number.MAX_SAFE_INTEGER; }; const labelStyle = { fontSize: 12, color: '#666', fontWeight: 600, display: 'block', marginBottom: 5 }; const inputStyle = { width: '100%', padding: 12, border: '1px solid #ddd', borderRadius: 4, fontSize: 14, boxSizing: 'border-box' }; const searchButton = { padding: '12px 20px', background: '#003580', color: 'white', border: 0, borderRadius: 4, cursor: 'pointer', fontWeight: 600, display: 'inline-flex', gap: 8, alignItems: 'center', justifyContent: 'center' }; const suggestionStyle = { position: 'absolute', zIndex: 20, width: '100%', background: 'white', border: '1px solid #ddd', borderRadius: 4, maxHeight: 210, overflowY: 'auto' }; const suggestionButton = { display: 'block', width: '100%', textAlign: 'left', padding: '9px 12px', border: 0, background: 'white', cursor: 'pointer' }; const sidebarStyle = { background: 'white', padding: 20, borderRadius: 8, height: 'fit-content', boxShadow: '0 2px 4px rgba(0,0,0,.05)' }; const filterTitle = { fontSize: 13, color: '#666', textTransform: 'uppercase', marginTop: 25 }; const filterLabel = { display: 'flex', gap: 8, marginBottom: 10, fontSize: 13 }; const cardStyle = { background: 'white', borderRadius: 8, border: '1px solid #e8ecf1', boxShadow: '0 2px 4px rgba(0,0,0,.05)', display: 'grid', gridTemplateColumns: 'auto 1fr auto', gap: 20, padding: 20 }; const muted = { color: '#666', fontSize: 13 }; const detailsButton = { border: 0, padding: 0, color: '#003580', background: 'none', fontWeight: 600, cursor: 'pointer' }; const backdrop = { position: 'fixed', inset: 0, zIndex: 1000, background: 'rgba(0,0,0,.7)', display: 'grid', placeItems: 'center', padding: 20 }; const modal = { position: 'relative', background: 'white', borderRadius: 8, width: 'min(560px, 100%)', padding: 30 }; const closeButton = { position: 'absolute', right: 12, top: 12, border: 0, background: 'transparent', cursor: 'pointer' }; const choiceButton = { display: 'grid', gap: 4, width: '100%', textAlign: 'left', padding: 16, marginTop: 12, border: '1px solid #ddd', borderRadius: 6, background: 'white', cursor: 'pointer' };
