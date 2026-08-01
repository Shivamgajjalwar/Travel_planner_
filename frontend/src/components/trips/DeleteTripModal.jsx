import { useEffect } from 'react';

export default function DeleteTripModal({ trip, deleting, onCancel, onConfirm }) {
  useEffect(() => { if (!trip) return undefined; const close = (event) => event.key === 'Escape' && !deleting && onCancel(); window.addEventListener('keydown', close); return () => window.removeEventListener('keydown', close); }, [trip, deleting, onCancel]);
  if (!trip) return null;
  return <div className="trip-modal-backdrop" role="presentation" onMouseDown={() => !deleting && onCancel()}><section className="trip-modal delete-trip-modal" role="dialog" aria-modal="true" aria-labelledby="delete-trip-title" onMouseDown={(event) => event.stopPropagation()}><h2 id="delete-trip-title">Delete this trip?</h2><p>This will permanently remove “{trip.tripName}”.</p><div className="trip-card-actions"><button type="button" onClick={onCancel} disabled={deleting}>Cancel</button><button type="button" className="danger" onClick={onConfirm} disabled={deleting}>{deleting ? 'Deleting...' : 'Delete'}</button></div></section></div>;
}
