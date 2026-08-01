import { useNavigate } from 'react-router-dom';
import { MapPin } from 'lucide-react';
import { updateTransport } from '../../api/trips.js';
import { useBooking } from '../../context/BookingContext.jsx';
import { TrainSearch } from '../trains.jsx';
import '../CreateTrip.css';

export default function TransportBooking({ type }) {
  const navigate = useNavigate(); const { booking, updateBooking } = useBooking();
  if (!booking.destination || booking.transport !== 'TRAIN' || type !== 'TRAIN') { navigate('/dashboard/create-trip/transport', { replace: true }); return null; }
  const selectTrain = async (train, criteria) => {
    const travelDate = criteria.departDate;
    if (!travelDate) throw new Error('Choose a travel date before selecting a train.');
    await updateTransport(booking.tripId, { transportType: 'TRAIN', origin: criteria.source, travelDate, travellers: Number(criteria.passengers), transportCost: train.estimatedFare });
    updateBooking({ selectedTrain: train, origin: criteria.source, travelDate, travellers: Number(criteria.passengers), transportCost: train.estimatedFare });
    navigate('/dashboard/create-trip/details');
  };
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 3 OF 6</span><h1>Train booking</h1><p><MapPin size={16}/> Destination: <strong>{booking.destination.city}</strong></p></header><TrainSearch embedded onTrainSelected={selectTrain}/><footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate('/dashboard/create-trip/transport')}>Back</button></footer></div></main>;
}
