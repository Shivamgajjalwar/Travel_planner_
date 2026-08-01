import { X } from 'lucide-react';
import { useLocation } from 'react-router-dom';
import { useBooking } from '../../context/BookingContext.jsx';

const date = (value) => value ? new Date(`${value}T00:00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '—';
const money = (value, currency = 'INR') => new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(Number(value || 0));

export function BookingDetailsDialog({ type, option, trips, tripId, onTripChange, onClose, onConfirm, saving, showTripSelector = true }) {
  const location = useLocation(); const { booking } = useBooking();
  const isCreateTripBooking = location.pathname.startsWith('/dashboard/create-trip') && String(tripId) === String(booking.tripId);
  if (!option) return null;
  return <div className="booking-dialog-backdrop" role="presentation" onMouseDown={onClose}>
    <section className="booking-dialog" role="dialog" aria-modal="true" aria-labelledby="booking-details-title" onMouseDown={(event) => event.stopPropagation()}>
      <button className="booking-dialog-close" type="button" onClick={onClose} aria-label="Close"><X size={20}/></button>
      <span className="booking-dialog-kicker">{type} BOOKING</span><h2 id="booking-details-title">Review your booking</h2>
      <dl className="booking-dialog-details"><div><dt>Route</dt><dd>{option.origin} → {option.destination}</dd></div><div><dt>Travel date</dt><dd>{date(option.travelDate)}</dd></div><div><dt>Details</dt><dd>{option.provider}</dd></div><div><dt>Total fare</dt><dd>{money(option.amount, option.currency)}</dd></div></dl>
      {showTripSelector && !isCreateTripBooking && <label className="booking-dialog-trip">Trip for this booking<select value={tripId} onChange={(event) => onTripChange(event.target.value)}><option value="">Select a trip</option>{trips.map((trip) => <option key={trip.id} value={trip.id}>{trip.tripName}</option>)}</select></label>}
      <div className="booking-dialog-actions"><button type="button" className="booking-dialog-secondary" onClick={onClose}>Close</button><button type="button" className="booking-dialog-primary" disabled={saving || !tripId} onClick={onConfirm}>{saving ? 'Confirming…' : 'Confirm booking'}</button></div>
    </section>
  </div>;
}

export function BookingConfirmationDialog({ booking, tripName, onViewTrip, onMyBookings, onContinue, onClose }) {
  if (!booking) return null;
  return <div className="booking-dialog-backdrop" role="presentation" onMouseDown={onClose}>
    <section className="booking-dialog booking-confirmation" role="dialog" aria-modal="true" aria-labelledby="booking-confirmation-title" onMouseDown={(event) => event.stopPropagation()}>
      <button className="booking-dialog-close" type="button" onClick={onClose} aria-label="Close"><X size={20}/></button><span className="booking-dialog-kicker">BOOKING CONFIRMED</span><h2 id="booking-confirmation-title">Your journey is confirmed</h2>
      <dl className="booking-dialog-details"><div><dt>Booking ID</dt><dd>#{booking.bookingId}</dd></div><div><dt>Booking type</dt><dd>{booking.bookingType}</dd></div><div><dt>Trip name</dt><dd>{tripName || '—'}</dd></div><div><dt>Source</dt><dd>{booking.origin || '—'}</dd></div><div><dt>Destination</dt><dd>{booking.destination || '—'}</dd></div><div><dt>Travel date</dt><dd>{date(booking.travelDate)}</dd></div><div><dt>Total fare</dt><dd>{money(booking.amount, booking.currency)}</dd></div></dl>
      <div className="booking-dialog-actions confirmation-actions"><button type="button" className="booking-dialog-primary" onClick={onViewTrip}>View Trip</button><button type="button" className="booking-dialog-secondary" onClick={onMyBookings}>My Bookings</button><button type="button" className="booking-dialog-secondary" onClick={onContinue}>Continue Planning</button><button type="button" className="booking-dialog-secondary" onClick={onClose}>Close</button></div>
    </section>
  </div>;
}
