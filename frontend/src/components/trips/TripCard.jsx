import { memo, useState } from 'react';
import { CalendarDays, Edit3, Eye, MapPin, Trash2 } from 'lucide-react';
import { formatCurrency, formatDateRange, tripStatus } from '../../utils/formatters.js';

function TripCard({ trip, onView, onEdit, onDelete, deleting = false }) {
  const status = tripStatus(trip);
  const [imageUnavailable, setImageUnavailable] = useState(false);
  const candidateImageUrl = trip.destinationImageUrl || trip.imageUrl || trip.destinationImage;
  const imageUrl = typeof candidateImageUrl === 'string' && candidateImageUrl.trim() && !/(logo|brand|favicon)/i.test(candidateImageUrl) ? candidateImageUrl.trim() : null;
  return <article className="trip-db-card">
    {imageUrl && !imageUnavailable ? <img className="trip-card-image" src={imageUrl} onError={() => setImageUnavailable(true)} alt={`${trip.destinationName} destination`} /> : <div className="trip-card-image trip-card-image-placeholder" role="img" aria-label="Travel destination placeholder"><MapPin size={25}/></div>}
    <div className="trip-card-top"><span className={`trip-status ${status.toLowerCase()}`}>{status}</span><span>{trip.tripType}</span></div>
    <h2>{trip.tripName}</h2><p className="trip-destination"><MapPin size={17}/>{trip.destinationName}</p>
    <p className="trip-description">{trip.description || 'No notes added.'}</p>
    <div className="trip-card-meta"><span><CalendarDays size={16}/>{formatDateRange(trip.startDate, trip.endDate)}</span><strong>{formatCurrency(trip.budget)}</strong></div>
    <div className="trip-card-actions"><button type="button" onClick={() => onView(trip)} aria-label={`View ${trip.tripName}`}><Eye size={16}/> View</button><button type="button" onClick={() => onEdit(trip)} disabled={deleting}><Edit3 size={16}/> Edit</button><button type="button" className="danger" onClick={() => onDelete(trip)} disabled={deleting}><Trash2 size={16}/>{deleting ? 'Deleting...' : 'Delete'}</button></div>
  </article>;
}

export default memo(TripCard);
