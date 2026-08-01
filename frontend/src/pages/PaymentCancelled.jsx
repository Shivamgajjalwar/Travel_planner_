import { Link } from 'react-router-dom';

export default function PaymentCancelled() {
  return <main className="create-trip-page"><section className="create-trip-container"><div className="create-trip-main-card"><h1>Payment cancelled</h1><p>You closed the payment window before completing payment.</p><Link className="create-trip-next" to="/dashboard/create-trip/review">Return to review</Link></div></section></main>;
}
