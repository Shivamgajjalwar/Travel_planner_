import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { reviewTrip, deleteTrip, getTrip } from '../../api/trips.js';
import { getBookingsByTrip } from '../../api/bookings.js';
import { useBooking } from '../../context/BookingContext.jsx';
import { useAuth } from '../../context/AuthContext.jsx';
import ApiErrorAlert from '../../components/ApiErrorAlert.jsx';
import { createOrder, verifyPayment } from '../../services/paymentService.js';
import '../CreateTrip.css';

const money = (value) => `₹${Number(value || 0).toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })}`;
const labels = { FLIGHT: '✈ Flight', TRAIN: '🚆 Train', CAB: '🚖 Cab', BUS: '🚌 Bus' };
const RAZORPAY_SCRIPT_URL = 'https://checkout.razorpay.com/v1/checkout.js';

function loadRazorpayCheckout() {
  if (window.Razorpay) return Promise.resolve();

  return new Promise((resolve, reject) => {
    const existing = document.querySelector(`script[src="${RAZORPAY_SCRIPT_URL}"]`);
    const script = existing || document.createElement('script');
    const timeout = window.setTimeout(() => reject(new Error('Razorpay checkout timed out while loading. Please try again.')), 15000);
    const complete = () => window.clearTimeout(timeout);

    script.onload = () => { complete(); window.Razorpay ? resolve() : reject(new Error('Razorpay checkout could not be loaded.')); };
    script.onerror = () => { complete(); reject(new Error('Unable to load Razorpay checkout. Check your connection and try again.')); };
    if (!existing) { script.src = RAZORPAY_SCRIPT_URL; script.async = true; document.body.appendChild(script); }
  });
}

export default function ReviewBooking() {
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  const { booking, resetBooking, updateBooking } = useBooking();
  const [trip, setTrip] = useState(null); const [bookings, setBookings] = useState([]);
  const [error, setError] = useState(''); const [saving, setSaving] = useState(false); const [loadingReview, setLoadingReview] = useState(true);
  const payingRef = useRef(false);
  const load = useCallback(async () => { if (!booking.tripId) return; setLoadingReview(true); try { const [tripData, bookingData] = await Promise.all([getTrip(booking.tripId), getBookingsByTrip(booking.tripId)]); setTrip(tripData); setBookings(bookingData || []); } catch (requestError) { setError(requestError); } finally { setLoadingReview(false); } }, [booking.tripId]);
  useEffect(() => { void load(); }, [load]);
  useEffect(() => { const refresh = () => void load(); window.addEventListener('travel-planner-booking-updated', refresh); return () => window.removeEventListener('travel-planner-booking-updated', refresh); }, [load]);
  const breakdown = useMemo(() => bookings.filter((item) => item.status === 'CONFIRMED').reduce((all, item) => ({ ...all, [item.bookingType]: (all[item.bookingType] || 0) + Number(item.amount || 0) }), {}), [bookings]);
  const confirmedTransportTotal = Object.values(breakdown).reduce((sum, value) => sum + value, 0); const transportTotal = confirmedTransportTotal || Number(trip?.transportCost || booking.transportCost || 0); const hotelTotal = Number(trip?.hotelCost || booking.hotelCost || 0); const grandTotal = transportTotal + hotelTotal;
  const preparedFromReview = useMemo(() => ({ tripId: trip?.id || booking.tripId, totalAmount: grandTotal, currency: 'INR', bookingIds: bookings.map((item) => item.id || item.bookingId).filter(Boolean), userId: user?.id }), [trip?.id, booking.tripId, grandTotal, bookings, user?.id]);
  const paymentPreparation = preparedFromReview;
  useEffect(() => {
    if (paymentPreparation.tripId && paymentPreparation.userId && paymentPreparation.currency) updateBooking({ paymentPreparation });
  }, [paymentPreparation, updateBooking]);
  if (!booking.tripId) { navigate('/dashboard/create-trip', { replace: true }); return null; }
  const draft = async () => { try { setSaving(true); setError(''); await reviewTrip(booking.tripId, { budget: booking.budget || grandTotal }); navigate('/my-trips'); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const remove = async () => { try { setSaving(true); setError(''); await deleteTrip(booking.tripId); resetBooking(); navigate('/dashboard'); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const pay = async () => {
    if (payingRef.current) return;
    if (!isAuthenticated) { navigate('/login', { replace: true }); return; }
    if (loadingReview) return;
    if (!paymentPreparation?.tripId || !paymentPreparation?.totalAmount || !paymentPreparation?.currency || !paymentPreparation?.userId) { setError({ message: 'Payment details are incomplete. Please return to the previous step and select transport and a hotel.' }); return; }
    payingRef.current = true; setSaving(true); setError('');
    try {
      const order = await createOrder({ tripId: paymentPreparation.tripId, amount: paymentPreparation.totalAmount, currency: paymentPreparation.currency });
      await loadRazorpayCheckout();
      let checkoutFinished = false;
      const razorpay = new window.Razorpay({
        key: order.key, amount: order.amount, currency: order.currency, order_id: order.orderId,
        name: 'Travel Planner', description: 'Trip Booking Payment',
        prefill: { name: user?.fullName || user?.name || '', email: user?.email || '', contact: user?.phone || '' },
        theme: { color: '#2563eb' },
        modal: { ondismiss: () => { if (!checkoutFinished) navigate('/payment/cancelled'); } },
        handler: async (response) => {
          checkoutFinished = true;
          try { await verifyPayment({ paymentId: order.paymentId, orderId: order.orderId, razorpayPaymentId: response.razorpay_payment_id, razorpaySignature: response.razorpay_signature }); navigate('/payment/success'); }
          catch (requestError) { setError(requestError); navigate('/payment/failed'); }
          finally { payingRef.current = false; setSaving(false); }
        },
      });
      razorpay.on('payment.failed', () => { checkoutFinished = true; payingRef.current = false; setSaving(false); navigate('/payment/failed'); });
      razorpay.open();
    } catch (requestError) { payingRef.current = false; setSaving(false); setError(requestError); }
  };
  return <main className="create-trip-page"><div className="create-trip-container"><header className="create-trip-heading"><span>STEP 5 OF 6</span><h1>Review booking</h1></header><section className="create-trip-main-card"><div className="trip-review-grid"><section><span>BOOKING DETAILS</span><dl><div><dt>Destination</dt><dd>{trip?.destinationName || booking.destination?.city}</dd></div><div><dt>Planned transport</dt><dd>{trip?.plannedTransportTypes || (booking.plannedTransports || []).join(', ') || 'Not selected'}</dd></div><div><dt>Hotel</dt><dd>{trip?.selectedHotelName || booking.hotel?.name || 'Not selected'}</dd></div></dl></section><section><span>COST SUMMARY</span><dl><div><dt>Transport cost</dt><dd>{money(transportTotal)}</dd></div><div><dt>Hotel cost</dt><dd>{money(hotelTotal)}</dd></div><div><dt>Grand total</dt><dd>{money(grandTotal)}</dd></div></dl>{Object.keys(breakdown).length > 0 && <><h3>Transportation</h3><dl>{Object.entries(breakdown).map(([type, amount]) => <div key={type}><dt>{labels[type] || type}</dt><dd>{money(amount)}</dd></div>)}</dl></>}</section></div><ApiErrorAlert error={error}/><footer className="create-trip-actions"><button className="create-trip-cancel" disabled={saving} onClick={remove}>Delete</button><button className="create-trip-cancel" disabled={saving} onClick={draft}>Save Draft</button><button className="create-trip-next" disabled={saving} onClick={pay}>{saving ? 'Opening payment...' : 'Proceed to Payment'}</button></footer></section></div></main>;
}
