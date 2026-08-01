import { Link } from 'react-router-dom';

export default function PaymentSuccess() {
  return <main className="create-trip-page"><section className="create-trip-container"><div className="create-trip-main-card"><h1>Payment successful</h1><p>Your trip booking payment has been verified successfully.</p><Link className="create-trip-next" to="/my-trips">View my trips</Link></div></section></main>;
}
