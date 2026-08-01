import { Link } from 'react-router-dom';

export default function PaymentFailed() {
  return <main className="create-trip-page"><section className="create-trip-container"><div className="create-trip-main-card"><h1>Payment failed</h1><p>We could not complete your payment. Please try again.</p><Link className="create-trip-next" to="/dashboard/create-trip/review">Return to review</Link></div></section></main>;
}
