import React from 'react';
import TravelServicePage, { createItem } from '../components/TravelServicePage.jsx';

export default function BusesPage() {
  return <TravelServicePage config={busConfig} />;
}

const busConfig = {
  bookingType: 'BUS',
  enableBooking: true,
  badge: 'Intercity bus booking',
  headerTitle: 'Bus Tickets',
  title: 'Bus Tickets',
  icon: '🚌',
  accent: '#003580',
  accent2: '#0b63ce',
  accentSoft: '#eaf2ff',
  buttonGradient: 'linear-gradient(135deg, #003580, #0b63ce)',
  defaultImage: 'https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=900&q=80',
  filterTitle: 'Bus Type',
  resultCountLabel: 'Buses',
  resultsSubheading: 'Select source and destination to search',
  ctaLabel: 'Book Now',
  confirmLabel: 'Proceed to Bus Booking',
  tipTitle: 'Smart bus tip',
  tipText: 'Night sleeper buses are usually cheaper on weekdays and better for long routes.',
  filters: ['Express', 'Premium', 'Sleeper', 'Seater', 'Volvo', 'Budget'],
  searchFields: [
    { name: 'from', label: 'From', placeholder: 'Departure city', defaultValue: 'Nagpur' },
    { name: 'to', label: 'To', placeholder: 'Arrival city', defaultValue: 'Pune' },
    { name: 'date', label: 'Depart', type: 'date', defaultValue: '' },
    { name: 'passengers', label: 'Passengers', type: 'select', defaultValue: '1 Passenger', options: ['1 Passenger', '2 Passengers', '3 Passengers', '4 Passengers'] },
    { name: 'busClass', label: 'Class', type: 'select', defaultValue: 'Sleeper', options: ['Sleeper', 'Seater', 'Volvo', 'AC', 'Non-AC'] },
  ],
  items: [
    createItem(1, 'Orange Travels Volvo AC Sleeper', 'Nagpur → Pune', 1199, 'Sleeper', {
      oldPrice: 1699, discount: '-29%', departTime: '21:30', arrivalTime: '07:50', duration: '10h 20m', durationMinutes: 620, distance: '720 km', source: 'Nagpur', destination: 'Pune', rating: '4.8', reviews: '(1240 reviews)', capacity: '36 seats', date: '15 Jul', operator: 'Orange Travels',
      image: 'https://images.unsplash.com/photo-1570125909232-eb263c188f7e?auto=format&fit=crop&w=900&q=80',
      tags: ['Sleeper', 'AC', 'Charging', 'Blanket', 'Express'],
      highlights: ['Private berth style sleeper', 'Live tracking', 'Charging points', 'Clean blanket'],
      description: 'Premium overnight Volvo sleeper with clean berths, charging points and verified operator rating.',
      fullDescription: 'A premium overnight bus for Nagpur to Pune with verified operator support, clean bedding and live tracking.',
      details: [{ label: 'Boarding', value: 'Nagpur Bus Stand' }, { label: 'Dropping', value: 'Pune Station' }, { label: 'Bus Type', value: 'AC Sleeper' }, { label: 'Seats Left', value: '18' }],
      priceNote: 'per seat'
    }),
    createItem(2, 'Prasanna Purple AC Seater', 'Nagpur → Mumbai', 999, 'Seater', {
      oldPrice: 1399, discount: '-24%', departTime: '20:45', arrivalTime: '09:55', duration: '13h 10m', durationMinutes: 790, distance: '830 km', source: 'Nagpur', destination: 'Mumbai', rating: '4.6', reviews: '(890 reviews)', capacity: '42 seats', date: '15 Jul', operator: 'Prasanna Purple',
      image: 'https://images.unsplash.com/photo-1494515843206-f3117d3f51b7?auto=format&fit=crop&w=900&q=80',
      tags: ['Seater', 'AC', 'Budget', 'WiFi', 'Express'],
      highlights: ['Push-back seats', 'WiFi', 'Multiple pickup points', 'Budget fare'],
      details: [{ label: 'Seat Type', value: 'AC Seater' }, { label: 'Pickup', value: 'Ganeshpeth' }, { label: 'Drop', value: 'Dadar' }, { label: 'Operator', value: 'Prasanna Purple' }],
      priceNote: 'per seat'
    }),
    createItem(3, 'VRL Multi Axle Volvo', 'Pune → Bengaluru', 1599, 'Volvo', {
      oldPrice: 2099, discount: '-23%', departTime: '19:15', arrivalTime: '09:15', duration: '14h 00m', durationMinutes: 840, distance: '840 km', source: 'Pune', destination: 'Bengaluru', rating: '4.9', reviews: '(2156 reviews)', capacity: '40 seats', date: '16 Jul', operator: 'VRL Travels',
      image: 'https://images.unsplash.com/photo-1519003722824-194d4455a60c?auto=format&fit=crop&w=900&q=80',
      tags: ['Volvo', 'AC', 'Premium', 'Live Tracking'],
      highlights: ['Multi-axle Volvo', 'Premium suspension', 'Live tracking', 'Experienced driver'],
      details: [{ label: 'Bus Type', value: 'Multi Axle Volvo' }, { label: 'Pickup', value: 'Swargate' }, { label: 'Drop', value: 'Majestic' }, { label: 'Seats Left', value: '14' }],
      priceNote: 'per seat'
    }),
    createItem(4, 'Royal Star Non-AC Sleeper', 'Nagpur → Hyderabad', 749, 'Budget', {
      oldPrice: 1099, discount: '-31%', departTime: '22:15', arrivalTime: '07:55', duration: '9h 40m', durationMinutes: 580, distance: '500 km', source: 'Nagpur', destination: 'Hyderabad', rating: '4.3', reviews: '(520 reviews)', capacity: '34 seats', date: '16 Jul', operator: 'Royal Star',
      image: 'https://images.unsplash.com/photo-1531685250784-7569952593d2?auto=format&fit=crop&w=900&q=80',
      tags: ['Budget', 'Sleeper', 'Verified', 'Express'],
      highlights: ['Low fare', 'Sleeper berth', 'Verified operator', 'Night departure'],
      details: [{ label: 'Bus Type', value: 'Non-AC Sleeper' }, { label: 'Best For', value: 'Budget travellers' }, { label: 'Pickup', value: 'Nagpur' }, { label: 'Drop', value: 'Lakdikapul' }],
      priceNote: 'per seat'
    }),
    createItem(5, 'Neeta Tours Premium Sleeper', 'Mumbai → Goa', 1399, 'Premium', {
      oldPrice: 1899, discount: '-26%', departTime: '21:00', arrivalTime: '08:15', duration: '11h 15m', durationMinutes: 675, distance: '590 km', source: 'Mumbai', destination: 'Goa', rating: '4.7', reviews: '(1110 reviews)', capacity: '30 seats', date: '17 Jul', operator: 'Neeta Tours',
      image: 'https://images.unsplash.com/photo-1517404215738-15263e9f9178?auto=format&fit=crop&w=900&q=80',
      tags: ['Premium', 'Sleeper', 'AC', 'Blanket'],
      highlights: ['Premium sleeper', 'Clean interiors', 'Charging point', 'Rest stop included'],
      details: [{ label: 'Pickup', value: 'Borivali' }, { label: 'Drop', value: 'Panaji' }, { label: 'Amenities', value: 'Blanket + Charging' }, { label: 'Seats Left', value: '9' }],
      priceNote: 'per seat'
    }),
    createItem(6, 'IntrCity SmartBus AC', 'Delhi → Jaipur', 599, 'Express', {
      oldPrice: 899, discount: '-33%', departTime: '06:30', arrivalTime: '11:40', duration: '5h 10m', durationMinutes: 310, distance: '280 km', source: 'Delhi', destination: 'Jaipur', rating: '4.5', reviews: '(740 reviews)', capacity: '38 seats', date: 'Today', operator: 'IntrCity SmartBus',
      image: 'https://images.unsplash.com/photo-1543487945-139a97f387d5?auto=format&fit=crop&w=900&q=80',
      tags: ['Express', 'AC', 'Seater', 'Live Tracking'],
      highlights: ['Morning departure', 'Fast route', 'Live tracking', 'Clean seater'],
      details: [{ label: 'Pickup', value: 'Kashmere Gate' }, { label: 'Drop', value: 'Sindhi Camp' }, { label: 'Bus Type', value: 'AC Seater' }, { label: 'Seats Left', value: '22' }],
      priceNote: 'per seat'
    }),
    createItem(7, 'SRS Travels Luxury Volvo', 'Bengaluru → Chennai', 899, 'Volvo', {
      oldPrice: 1299, discount: '-30%', departTime: '23:00', arrivalTime: '05:45', duration: '6h 45m', durationMinutes: 405, distance: '350 km', source: 'Bengaluru', destination: 'Chennai', rating: '4.6', reviews: '(990 reviews)', capacity: '40 seats', date: 'Tomorrow', operator: 'SRS Travels',
      image: 'https://images.unsplash.com/photo-1509749837427-ac94a2553d0e?auto=format&fit=crop&w=900&q=80',
      tags: ['Volvo', 'Premium', 'AC', 'Express'],
      highlights: ['Luxury seats', 'Night journey', 'Fast arrival', 'Verified operator'],
      details: [{ label: 'Pickup', value: 'Majestic' }, { label: 'Drop', value: 'CMBT' }, { label: 'Seat Type', value: 'Volvo Semi Sleeper' }, { label: 'Seats Left', value: '16' }],
      priceNote: 'per seat'
    }),
    createItem(8, 'Maharaja Budget Seater', 'Pune → Nashik', 499, 'Budget', {
      oldPrice: 699, discount: '-28%', departTime: '07:45', arrivalTime: '12:15', duration: '4h 30m', durationMinutes: 270, distance: '210 km', source: 'Pune', destination: 'Nashik', rating: '4.2', reviews: '(315 reviews)', capacity: '44 seats', date: 'Today', operator: 'Maharaja Travels',
      image: 'https://images.unsplash.com/photo-1529070538774-1843cb3265df?auto=format&fit=crop&w=900&q=80',
      tags: ['Budget', 'Seater', 'Express'],
      highlights: ['Lowest fare', 'Direct route', 'Morning trip', 'Good for students'],
      details: [{ label: 'Pickup', value: 'Shivajinagar' }, { label: 'Drop', value: 'Nashik CBS' }, { label: 'Bus Type', value: 'Non-AC Seater' }, { label: 'Seats Left', value: '25' }],
      priceNote: 'per seat'
    }),
  ],
};
