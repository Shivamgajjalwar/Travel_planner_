import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useBooking } from '../context/BookingContext.jsx';

export default function BookingAuthGuard({ children }) {
  const navigate = useNavigate();
  const location = useLocation();
  const { isAuthenticated } = useAuth();
  const { updateBooking } = useBooking();

  function handleClickCapture(event) {
    const bookingAction = event.target.closest('[data-booking-action]');
    if (isAuthenticated || !bookingAction) return;
    event.preventDefault();
    event.stopPropagation();
    updateBooking({
      pendingSelection: {
        type: bookingAction.dataset.bookingType || null,
        selectionId: bookingAction.dataset.bookingSelectionId || null,
        returnTo: `${location.pathname}${location.search}`,
      },
    });
    navigate('/login', {
      state: {
        from: location,
        authMessage: '🔒 Please log in to continue. Booking and saved travel features are available only for registered users.',
      },
    });
  }

  return <div onClickCapture={handleClickCapture}>{children}</div>;
}
