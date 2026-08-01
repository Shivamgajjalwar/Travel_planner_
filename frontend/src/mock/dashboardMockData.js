import {
  Bell,
  Bus,
  Car,
  CloudSun,
  Hotel,
  MessageCircle,
  PlaneTakeoff,
  ShieldCheck,
  Ticket,
  TrainFront,
} from 'lucide-react';

// MOCK DATA ONLY: replace each export when its matching backend module is implemented.
export const mockDashboardMetrics = [
  { label: 'Saved Bookings', value: '14', helper: 'Demo: flights, stays, activities', icon: Ticket },
  { label: 'Travel Alerts', value: '03', helper: 'Demo: weather and reminders', icon: Bell },
];

export const mockTimeline = [
  { day: 'Day 1', time: '09:00 AM', title: 'Flight check-in and hotel arrival', meta: 'Transport + Stay' },
  { day: 'Day 1', time: '05:30 PM', title: 'Beach sunset point and dinner plan', meta: 'Activity' },
  { day: 'Day 2', time: '10:00 AM', title: 'North Goa local sightseeing route', meta: 'Places' },
  { day: 'Day 3', time: '12:00 PM', title: 'Checkout, shopping, return journey', meta: 'Return' },
];

export const mockBookingModes = [
  { key: 'flights', label: 'Flights', icon: PlaneTakeoff, cta: 'Search Flights' },
  { key: 'trains', label: 'Trains', icon: TrainFront, cta: 'Search Trains' },
  { key: 'buses', label: 'Buses', icon: Bus, cta: 'Search Buses' },
  { key: 'hotels', label: 'Hotels', icon: Hotel, cta: 'Search Hotels' },
  { key: 'vehicles', label: 'Vehicles', icon: Car, cta: 'Search Vehicles' },
];

export const mockBookingDeals = [
  { title: 'Weekend flight fares', text: 'Demo offer for the booking UI.', value: 'Save up to 18%' },
  { title: 'Bus & train routes', text: 'Demo route pricing for the booking UI.', value: 'From ₹399' },
  { title: 'Cab and rental vehicles', text: 'Demo pickup option for the booking UI.', value: 'Flexible pickup' },
];

export const mockBudgetItems = [
  { label: 'Transport', amount: '₹14,000', width: '72%' },
  { label: 'Accommodation', amount: '₹18,500', width: '85%' },
  { label: 'Food & Activities', amount: '₹9,200', width: '48%' },
];

export const mockAlerts = [
  { title: 'Weather check', text: 'Demo: Light rain expected in Goa on Day 2.', icon: CloudSun },
  { title: 'Group update', text: 'Demo: A collaborator added dinner notes.', icon: MessageCircle },
  { title: 'Safety tip', text: 'Demo: Keep an offline copy of your itinerary.', icon: ShieldCheck },
];
