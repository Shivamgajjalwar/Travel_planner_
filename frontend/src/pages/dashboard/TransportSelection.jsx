import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Plane, TrainFront, CarFront, BusFront, ArrowRight } from 'lucide-react';
import { useBooking } from '../../context/BookingContext.jsx';
import { updatePlannedTransport } from '../../api/trips.js';
import FlightSearch from '../../components/flights/FlightSearch.jsx';
import { TrainSearch } from '../trains.jsx';
import CabsPage from '../cabs.jsx';
import BusesPage from '../buses.jsx';
import '../CreateTrip.css';

const options = [{ key: 'FLIGHT', label: 'Flight', icon: Plane }, { key: 'TRAIN', label: 'Train', icon: TrainFront }, { key: 'CAB', label: 'Cab', icon: CarFront }, { key: 'BUS', label: 'Bus', icon: BusFront }];
export default function TransportSelection() {
  const navigate = useNavigate(); const location = useLocation(); const { booking, updateBooking } = useBooking(); const [saving, setSaving] = useState(false); const [current, setCurrent] = useState(0);
  if (!booking.destination) { navigate('/dashboard/create-trip', { replace: true }); return null; }
  const selected = booking.plannedTransports || []; const choose = (type) => updateBooking({ plannedTransports: selected.includes(type) ? selected.filter((item) => item !== type) : [...selected, type] });
  const stepThree = new URLSearchParams(location.search).get('step') === 'booking';
  const proceed = async () => { try { setSaving(true); await updatePlannedTransport(booking.tripId, selected); updateBooking({ transport: selected[0] }); navigate('/dashboard/create-trip/transport?step=booking'); } finally { setSaving(false); } };
  const queue = booking.plannedTransports || []; const type = queue[current];
  const complete = () => { if (current + 1 >= queue.length) navigate('/dashboard/create-trip/details'); else setCurrent((value) => value + 1); };
  if (stepThree) return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 3 OF 6</span><h1>Transport booking</h1><p>Complete each selected transport before continuing.</p></header><section className="create-trip-main-card"><div className="booking-tabs">{queue.map((item, index) => <span key={item} className={`booking-tab ${index === current ? 'active' : ''}`}>{index < current ? '✓' : index === current ? '▶' : '○'} {item}</span>)}</div>{type === 'FLIGHT' && <FlightSearch onFlightSelected={async (flight, criteria) => { updateBooking({ selectedFlight: flight, transport: type, travelDate: criteria.travelDate, origin: criteria.origin }); complete(); }}/>} {type === 'TRAIN' && <TrainSearch embedded onTrainSelected={async (train, criteria) => { updateBooking({ selectedTrain: train, transport: type, travelDate: criteria.departDate, origin: criteria.source }); complete(); }}/>} {type === 'CAB' && <CabsPage/>}{type === 'BUS' && <BusesPage/>}<footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate('/dashboard/create-trip/transport')}>Back</button>{(type === 'CAB' || type === 'BUS') && <button className="create-trip-next" onClick={complete}>Continue after booking</button>}</footer></section></div></main>;
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 2 OF 6</span><h1>How would you like to travel?</h1><p>Destination: <strong>{booking.destination.city}</strong></p></header><section className="create-trip-main-card"><div className="booking-tabs">{options.map(({key,label,icon: Icon}) => <button key={key} className={`booking-tab ${selected.includes(key) ? 'active' : ''}`} onClick={() => choose(key)}><Icon size={28}/><span>{label}</span></button>)}</div><footer className="create-trip-actions"><button className="create-trip-cancel" onClick={() => navigate('/dashboard/create-trip')}>Back</button><button className="create-trip-next" disabled={!selected.length || saving} onClick={proceed}>{saving ? 'Saving...' : 'Proceed'} <ArrowRight size={17}/></button></footer></section></div></main>;
}
