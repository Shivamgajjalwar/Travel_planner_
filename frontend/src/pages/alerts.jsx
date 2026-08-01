import React from 'react';
import TravelServicePage, { createItem } from '../components/TravelServicePage.jsx';

export default function AlertsPage() {
  return <TravelServicePage config={alertsConfig} />;
}

const alertsConfig = {
  badge: 'Travel alerts and reminders',
  headerTitle: 'Travel Alerts',
  title: 'Travel Alerts',
  icon: '🔔',
  accent: '#003580',
  accent2: '#0b63ce',
  accentSoft: '#eaf2ff',
  buttonGradient: 'linear-gradient(135deg, #003580, #0b63ce)',
  defaultImage: 'https://images.unsplash.com/photo-1502920514313-52581002a659?auto=format&fit=crop&w=900&q=80',
  filterTitle: 'Alert Type',
  resultCountLabel: 'Alerts',
  resultsSubheading: 'Track check-in, weather, payment, documents and schedule alerts',
  ctaLabel: 'View Alert',
  confirmLabel: 'Mark Alert as Checked',
  tipTitle: 'Alert tip',
  tipText: 'Turn on alerts for check-in, payment due dates and weather changes before your travel day.',
  filters: ['High Priority', 'Weather', 'Payment', 'Check-in', 'Documents', 'Schedule'],
  searchFields: [
    { name: 'from', label: 'From', placeholder: 'Trip name', defaultValue: 'Goa Summer Escape' },
    { name: 'to', label: 'To', placeholder: 'Alert type', defaultValue: 'All Alerts' },
    { name: 'date', label: 'Depart', type: 'date', defaultValue: '2026-07-15' },
    { name: 'passengers', label: 'Passengers', type: 'select', defaultValue: '2 Passengers', options: ['1 Passenger', '2 Passengers', '3 Passengers', 'Family'] },
    { name: 'priority', label: 'Class', type: 'select', defaultValue: 'All', options: ['All', 'High Priority', 'Medium', 'Low'] },
  ],
  items: [
    createItem(1, 'Flight Web Check-in Opens Soon', 'Goa Summer Escape → Flight', 0, 'Check-in', {
      discount: 'High', departTime: '19 Jul', arrivalTime: '24h', duration: '24h before departure', durationMinutes: 1440, distance: 'Flight reminder', source: 'Goa Trip', destination: 'Check-in', rating: 'High', reviews: '(Required)', capacity: '2 travellers', date: '19 Jul 2026', operator: 'Flight Alert',
      image: 'https://images.unsplash.com/photo-1436491865332-7a61a109cc05?auto=format&fit=crop&w=900&q=80',
      tags: ['Check-in', 'High Priority', 'Flight', 'Documents'],
      highlights: ['High priority', 'Choose seats early', 'Avoid airport rush', 'Flight reminder'],
      description: 'Complete web check-in when it opens to choose better seats and avoid airport rush.',
      details: [{ label: 'Priority', value: 'High' }, { label: 'Opens', value: '24h before' }, { label: 'Trip', value: 'Goa Summer Escape' }, { label: 'Action', value: 'Web check-in' }],
      priceLabel: 'Action', priceNote: 'required'
    }),
    createItem(2, 'Hotel Payment Due', 'Kerala Family Holiday → Hotel', 0, 'Payment', {
      discount: 'Medium', departTime: '08 Aug', arrivalTime: '2d', duration: '2 days left', durationMinutes: 2880, distance: 'Payment reminder', source: 'Kerala Trip', destination: 'Hotel', rating: 'Medium', reviews: '(Pending)', capacity: 'Family', date: '08 Aug 2026', operator: 'Payment Alert',
      image: 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?auto=format&fit=crop&w=900&q=80',
      tags: ['Payment', 'Reminder', 'Hotel', 'Documents'],
      highlights: ['Payment reminder', 'Hotel confirmation', 'Due date alert', 'Family package'],
      details: [{ label: 'Priority', value: 'Medium' }, { label: 'Due Date', value: '08 Aug 2026' }, { label: 'Trip', value: 'Kerala Family Holiday' }, { label: 'Action', value: 'Pay balance' }],
      priceLabel: 'Pending', priceNote: 'payment'
    }),
    createItem(3, 'Rain Forecast Alert', 'Goa Beach Trip → Weather', 0, 'Weather', {
      discount: 'Medium', departTime: '20 Jul', arrivalTime: 'Rain', duration: 'Weekend', durationMinutes: 4320, distance: 'Weather update', source: 'Goa Trip', destination: 'Weather', rating: 'Medium', reviews: '(Plan change)', capacity: 'Outdoor plan', date: '20 Jul 2026', operator: 'Weather Alert',
      image: 'https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?auto=format&fit=crop&w=900&q=80',
      tags: ['Weather', 'Outdoor', 'Plan Change', 'High Priority'],
      highlights: ['Rain forecast', 'Outdoor backup', 'Activity reschedule', 'Carry raincoat'],
      details: [{ label: 'Priority', value: 'Medium' }, { label: 'Forecast', value: 'Rain possible' }, { label: 'Trip', value: 'Goa Beach Trip' }, { label: 'Action', value: 'Backup plan' }],
      priceLabel: 'Weather', priceNote: 'update'
    }),
    createItem(4, 'ID Proof Reminder', 'Mumbai Weekend Plan → Documents', 0, 'Documents', {
      discount: 'Low', departTime: 'Before', arrivalTime: 'Ready', duration: 'Before travel', durationMinutes: 9999, distance: 'Document reminder', source: 'Mumbai Trip', destination: 'ID Proof', rating: 'Low', reviews: '(Reminder)', capacity: 'Solo', date: 'Draft', operator: 'Document Alert',
      image: 'https://images.unsplash.com/photo-1554224154-22dec7ec8818?auto=format&fit=crop&w=900&q=80',
      tags: ['Documents', 'Reminder', 'Safe', 'Check-in'],
      highlights: ['Carry government ID', 'Save booking screenshots', 'Hotel check-in ready', 'Train travel ready'],
      details: [{ label: 'Priority', value: 'Low' }, { label: 'Document', value: 'Government ID' }, { label: 'Trip', value: 'Mumbai Weekend Plan' }, { label: 'Action', value: 'Keep ready' }],
      priceLabel: 'Ready', priceNote: 'document'
    }),
    createItem(5, 'Cab Pickup Reminder', 'Udaipur Lake Holiday → Cab', 0, 'Schedule', {
      discount: 'High', departTime: '05:30', arrivalTime: '06:00', duration: '30 min before', durationMinutes: 30, distance: 'Pickup reminder', source: 'Hotel', destination: 'Airport', rating: 'High', reviews: '(On-time)', capacity: '2 travellers', date: '20 Oct 2026', operator: 'Cab Alert',
      image: 'https://images.unsplash.com/photo-1449965408869-eaa3f722e40d?auto=format&fit=crop&w=900&q=80',
      tags: ['Schedule', 'High Priority', 'Cab', 'Check-in'],
      highlights: ['Cab pickup', 'Airport transfer', 'Leave early', 'Traffic buffer'],
      details: [{ label: 'Pickup', value: 'Hotel lobby' }, { label: 'Time', value: '05:30 AM' }, { label: 'Buffer', value: '30 min' }, { label: 'Priority', value: 'High' }],
      priceLabel: 'Reminder', priceNote: 'cab'
    }),
    createItem(6, 'Passport Validity Check', 'Thailand Island Plan → Documents', 0, 'Documents', {
      discount: 'High', departTime: 'Visa', arrivalTime: 'Check', duration: 'Before visa', durationMinutes: 9999, distance: 'Passport alert', source: 'Thailand Plan', destination: 'Passport', rating: 'High', reviews: '(Important)', capacity: '2 travellers', date: 'Before booking', operator: 'Document Alert',
      image: 'https://images.unsplash.com/photo-1528744598421-b7b93e12dfdd?auto=format&fit=crop&w=900&q=80',
      tags: ['Documents', 'High Priority', 'International', 'Payment'],
      highlights: ['6-month validity', 'Passport scan', 'Visa documents', 'Emergency copy'],
      details: [{ label: 'Priority', value: 'High' }, { label: 'Document', value: 'Passport' }, { label: 'Rule', value: '6 months validity' }, { label: 'Action', value: 'Verify now' }],
      priceLabel: 'Check', priceNote: 'passport'
    }),
    createItem(7, 'Train Platform Update', 'Mumbai Weekend Plan → Train', 0, 'Schedule', {
      discount: 'Live', departTime: '21:20', arrivalTime: 'Platform', duration: 'Live update', durationMinutes: 60, distance: 'Train alert', source: 'Nagpur', destination: 'Mumbai', rating: 'Medium', reviews: '(Live)', capacity: 'Solo', date: 'Travel day', operator: 'Train Alert',
      image: 'https://images.unsplash.com/photo-1474487548417-781cb71495f3?auto=format&fit=crop&w=900&q=80',
      tags: ['Schedule', 'Train', 'Check-in', 'Documents'],
      highlights: ['Platform update', 'Coach position', 'PNR reminder', 'Boarding time'],
      details: [{ label: 'Train', value: 'Duronto Express' }, { label: 'PNR', value: 'Saved' }, { label: 'Platform', value: 'Live' }, { label: 'Action', value: 'Reach early' }],
      priceLabel: 'Live', priceNote: 'status'
    }),
    createItem(8, 'Price Drop Alert', 'Goa Summer Escape → Flight', 0, 'Payment', {
      discount: 'Deal', departTime: 'Now', arrivalTime: 'Drop', duration: 'Limited time', durationMinutes: 120, distance: 'Fare alert', source: 'Nagpur', destination: 'Goa', rating: 'Medium', reviews: '(Save ₹1200)', capacity: '2 travellers', date: 'Today', operator: 'Price Alert',
      image: 'https://images.unsplash.com/photo-1502920514313-52581002a659?auto=format&fit=crop&w=900&q=80',
      tags: ['Payment', 'Deal', 'Flight', 'High Priority'],
      highlights: ['Fare dropped', 'Limited time', 'Compare before booking', 'Save money'],
      details: [{ label: 'Old fare', value: '₹7,200' }, { label: 'New fare', value: '₹6,000' }, { label: 'Saving', value: '₹1,200' }, { label: 'Action', value: 'Book quickly' }],
      priceLabel: 'Deal', priceNote: 'price drop'
    }),
  ],
};
