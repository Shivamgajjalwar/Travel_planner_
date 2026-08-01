import { useEffect, useState } from 'react';
import { useLocation, useNavigate, useParams } from 'react-router-dom';
import ApiErrorAlert from '../components/ApiErrorAlert.jsx';
import { createTrip, getTrip, updateTrip } from '../api/trips.js';
import '../pages/CreateTrip.css';

const tripTypes = ['SOLO', 'COUPLE', 'FAMILY', 'FRIENDS', 'BUSINESS'];
const blankTrip = { tripName: '', destinationName: '', destinationPlaceId: '', destinationImageUrl: '', destinationLatitude: '', destinationLongitude: '', description: '', selectedHotelName: '', hotelAddress: '', travellers: 1, startDate: '', endDate: '', budget: 0, tripType: 'SOLO', status: 'PLANNED' };
const normalize = (trip) => ({ ...blankTrip, ...trip, destinationLatitude: trip.destinationLatitude ?? '', destinationLongitude: trip.destinationLongitude ?? '', description: trip.description ?? '', destinationPlaceId: trip.destinationPlaceId ?? '', destinationImageUrl: trip.destinationImageUrl ?? '', selectedHotelName: trip.selectedHotelName ?? '', hotelAddress: trip.hotelAddress ?? '', budget: trip.budget ?? 0 });

export default function TripEditor() {
  const { id } = useParams(); const { pathname } = useLocation(); const navigate = useNavigate();
  const duplicate = pathname.endsWith('/duplicate'); const viewOnly = pathname.endsWith('/view');
  const [trip, setTrip] = useState(blankTrip); const [loading, setLoading] = useState(true); const [saving, setSaving] = useState(false); const [error, setError] = useState(null);
  useEffect(() => { let cancelled = false; getTrip(id).then((data) => { if (!cancelled) setTrip({ ...normalize(data), tripName: duplicate ? `${data.tripName} copy` : data.tripName, status: duplicate ? 'PLANNED' : data.status }); }).catch((requestError) => !cancelled && setError(requestError)).finally(() => !cancelled && setLoading(false)); return () => { cancelled = true; }; }, [id, duplicate]);
  const set = (field, value) => setTrip((current) => ({ ...current, [field]: value }));
  const save = async (event) => { event.preventDefault(); setSaving(true); setError(null); try { const payload = { ...trip, travellers: Number(trip.travellers), budget: Number(trip.budget), destinationLatitude: trip.destinationLatitude === '' ? null : Number(trip.destinationLatitude), destinationLongitude: trip.destinationLongitude === '' ? null : Number(trip.destinationLongitude) }; if (duplicate) { delete payload.status; await createTrip(payload); } else await updateTrip(id, payload); navigate('/my-trips'); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const title = viewOnly ? 'Trip Details' : duplicate ? 'Duplicate Trip' : 'Edit Trip';
  if (loading) return <main className="create-trip-page"><p className="trips-state">Loading trip…</p></main>;
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>{viewOnly ? 'TRIP DETAILS' : duplicate ? 'NEW COPY' : 'TRIP MANAGEMENT'}</span><h1>{title}</h1><p>{viewOnly ? 'Review the saved details for this trip.' : duplicate ? 'Change any details before saving the new trip.' : 'Update the saved details for this trip.'}</p></header><form className="create-trip-main-card create-trip-form" onSubmit={save}>
    <label>Trip name<input className="field-input" value={trip.tripName} onChange={(e) => set('tripName', e.target.value)} disabled={viewOnly} required /></label><label>Destination<input className="field-input" value={trip.destinationName} onChange={(e) => set('destinationName', e.target.value)} disabled={viewOnly} required /></label>
    <label>Start date<input className="field-input" type="date" value={trip.startDate} onChange={(e) => set('startDate', e.target.value)} disabled={viewOnly} required /></label><label>End date<input className="field-input" type="date" value={trip.endDate} onChange={(e) => set('endDate', e.target.value)} disabled={viewOnly} required /></label>
    <label>Travellers<input className="field-input" type="number" min="1" value={trip.travellers} onChange={(e) => set('travellers', e.target.value)} disabled={viewOnly} required /></label><label>Budget<input className="field-input" type="number" min="0" step="0.01" value={trip.budget} onChange={(e) => set('budget', e.target.value)} disabled={viewOnly} required /></label>
    <label>Trip type<select value={trip.tripType} onChange={(e) => set('tripType', e.target.value)} disabled={viewOnly}>{tripTypes.map((value) => <option key={value} value={value}>{value}</option>)}</select></label><label>Hotel name<input className="field-input" value={trip.selectedHotelName} onChange={(e) => set('selectedHotelName', e.target.value)} disabled={viewOnly} required /></label>
    <label className="create-trip-full-field">Hotel address<input className="field-input" value={trip.hotelAddress} onChange={(e) => set('hotelAddress', e.target.value)} disabled={viewOnly} required /></label><label className="create-trip-full-field">Description<textarea className="field-input" value={trip.description} onChange={(e) => set('description', e.target.value)} disabled={viewOnly} /></label>
    <ApiErrorAlert error={error} /><footer className="create-trip-actions"><button className="create-trip-cancel" type="button" onClick={() => navigate('/my-trips')}>Back to Trips</button>{!viewOnly && <button className="create-trip-next" disabled={saving}>{saving ? 'Saving…' : duplicate ? 'Create Copy' : 'Save Changes'}</button>}</footer>
  </form></div></main>;
}
