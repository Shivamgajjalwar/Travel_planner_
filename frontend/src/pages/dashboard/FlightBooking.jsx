import { useNavigate } from 'react-router-dom';
import FlightSearch from '../../components/flights/FlightSearch.jsx';
import { updateTransport } from '../../api/trips.js';
import { useBooking } from '../../context/BookingContext.jsx';

// This route deliberately reuses the public search component; it is the foundation for other transport modules.
export default function FlightBooking() {
  const navigate = useNavigate(); const { booking, updateBooking } = useBooking();
  const selectFlight = async (flight, criteria) => {
    if (!criteria.travelDate) throw new Error('Choose a travel date before selecting a flight.');
    await updateTransport(booking.tripId, { transportType: 'FLIGHT', origin: criteria.origin, travelDate: criteria.travelDate, travellers: Number(criteria.passengers), transportCost: flight.estimatedFare });
    updateBooking({ selectedFlight: flight, origin: criteria.origin, travelDate: criteria.travelDate, travellers: Number(criteria.passengers), transportCost: flight.estimatedFare });
    navigate('/dashboard/create-trip/details');
  };
  if (!booking.destination || booking.transport !== 'FLIGHT') { navigate('/dashboard/create-trip/transport', { replace: true }); return null; }
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 3 OF 6</span><h1>Flight booking</h1><p>Search live flights and select one to continue your trip.</p></header><FlightSearch onFlightSelected={selectFlight}/><footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate('/dashboard/create-trip/transport')}>Back</button></footer></div></main>;
}
