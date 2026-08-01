import { useCallback, useEffect, useState } from 'react';
import { getMyTrips } from '../services/tripService.js';

export default function useTrips() {
  const [trips, setTrips] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadTrips = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setTrips(await getMyTrips());
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadTrips(); }, [loadTrips]);
  return { trips, setTrips, loading, error, setError, loadTrips };
}
