import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { MapPin, ArrowRight } from 'lucide-react';
import { startTrip } from '../../api/trips.js';
import { useBooking } from '../../context/BookingContext.jsx';
import { resolveDestination } from '../../services/destinationResolver.js';
import ApiErrorAlert from '../../components/ApiErrorAlert.jsx';
import '../CreateTrip.css';

export default function CreateTripWizard() {
  const navigate = useNavigate();
  const { updateBooking } = useBooking();
  const [destination, setDestination] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const submit = async () => {
    if (!destination.trim()) return setError('Enter a destination to continue.');
    try {
      setSaving(true); setError('');
      const destinationDetails = await resolveDestination(destination);
      console.info('Selected destination resolved', {
        city: destinationDetails.city, state: destinationDetails.state, country: destinationDetails.country,
        latitude: destinationDetails.latitude, longitude: destinationDetails.longitude,
      });
      const trip = await startTrip({ destinationName: destinationDetails.city, destinationPlaceId: destinationDetails.placeId, destinationLatitude: destinationDetails.latitude, destinationLongitude: destinationDetails.longitude });
      updateBooking({ tripId: trip.id, destination: destinationDetails, hotel: null, transport: '', plannedTransports: [], travelDate: '', origin: '', selectedFlight: null, flightSearch: null });
      navigate('/dashboard/create-trip/transport');
    } catch (requestError) { setError(requestError); }
    finally { setSaving(false); }
  };
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 1 OF 6</span><h1>Where are you going?</h1><p>Choose a destination first. You can add travel details in the next steps.</p></header><section className="create-trip-main-card"><label className="create-trip-full-field">Destination<span className="field-input"><MapPin size={18}/><input autoFocus value={destination} onChange={(e) => setDestination(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && submit()} placeholder="e.g. Goa" /></span></label><ApiErrorAlert error={error}/><footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate('/dashboard')}>Cancel</button><button className="create-trip-next" onClick={submit} disabled={saving}>{saving ? 'Starting...' : 'Continue'} <ArrowRight size={17}/></button></footer></section></div></main>;
}
