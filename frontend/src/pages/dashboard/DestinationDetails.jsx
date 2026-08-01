import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import DestinationOverview from '../../components/trips/DestinationOverview.jsx';
import { updateHotel } from '../../api/trips.js';
import { useBooking } from '../../context/BookingContext.jsx';
import ApiErrorAlert from '../../components/ApiErrorAlert.jsx';
import '../CreateTrip.css';

export default function DestinationDetails() {
  const navigate = useNavigate(); const { booking, updateBooking } = useBooking(); const [error, setError] = useState(''); const [saving, setSaving] = useState(false);
  if (!booking.destination) { navigate('/dashboard/create-trip', { replace: true }); return null; }
  const continueToReview = async () => { if (!booking.hotel) return; try { setSaving(true); setError(''); await updateHotel(booking.tripId, { hotelName: booking.hotel.name, hotelAddress: booking.hotel.address, hotelCost: booking.hotelCost || 4500 }); navigate('/dashboard/create-trip/review'); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 4 OF 6</span><h1>Destination details</h1><p>Your selected destination stays with you throughout the booking.</p></header><section className="create-trip-main-card"><DestinationOverview destination={booking.destination} onHotelSelected={(hotel) => updateBooking({ hotel, hotelCost: 4500 })}/><ApiErrorAlert error={error}/><footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate(`/dashboard/create-trip/${booking.transport.toLowerCase()}`)}>Back</button><button className="create-trip-next" disabled={!booking.hotel || saving} onClick={continueToReview}>{saving ? 'Saving...' : 'Review booking'}</button></footer></section></div></main>;
}
