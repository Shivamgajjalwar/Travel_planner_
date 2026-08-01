import { createContext, useCallback, useContext, useMemo, useState } from 'react';

const BookingContext = createContext(null);
const emptyBooking = { tripId: null, destination: null, transport: '', bookingType: null, hotel: null, travellers: 1, travelDate: '', budget: '', transportCost: 0, hotelCost: 0, origin: '', selectedFlight: null, flightSearch: null, publicSearches: {}, pendingSelection: null };
const destinationDefaults = { city: null, state: null, country: null, formattedAddress: null, latitude: null, longitude: null, placeId: null, timezone: null };

export function BookingProvider({ children }) {
  const [booking, setBooking] = useState(emptyBooking);
  const updateBooking = useCallback((patch) => setBooking((current) => ({
    ...current,
    ...patch,
    ...('destination' in patch ? {
      destination: patch.destination == null ? null : { ...destinationDefaults, ...current.destination, ...patch.destination },
    } : {}),
  })), []);
  const resetBooking = useCallback(() => setBooking(emptyBooking), []);
  const value = useMemo(() => ({ booking, updateBooking, resetBooking }), [booking, updateBooking, resetBooking]);
  return <BookingContext.Provider value={value}>{children}</BookingContext.Provider>;
}

export function useBooking() {
  const context = useContext(BookingContext);
  if (!context) throw new Error('useBooking must be used inside BookingProvider.');
  return context;
}
