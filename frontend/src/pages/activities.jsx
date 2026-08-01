import React from 'react';
import TravelServicePage, { createItem } from '../components/TravelServicePage.jsx';

export default function ActivitiesPage() {
  return <TravelServicePage config={activitiesConfig} />;
}

const activitiesConfig = {
  badge: 'Tours, adventures and experiences',
  headerTitle: 'Activities',
  title: 'Activities',
  icon: '🎯',
  accent: '#003580',
  accent2: '#0b63ce',
  accentSoft: '#eaf2ff',
  buttonGradient: 'linear-gradient(135deg, #003580, #0b63ce)',
  defaultImage: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80',
  filterTitle: 'Activity Type',
  resultCountLabel: 'Activities',
  resultsSubheading: 'Book sightseeing, adventure, food walks and local experiences',
  ctaLabel: 'Book Now',
  confirmLabel: 'Reserve Activity',
  tipTitle: 'Activity tip',
  tipText: 'Book popular activities one day early because morning slots fill quickly during weekends.',
  filters: ['Adventure', 'Sightseeing', 'Food', 'Nature', 'Water Sports', 'Cultural'],
  searchFields: [
    { name: 'city', label: 'From', placeholder: 'City', defaultValue: 'Goa' },
    { name: 'activity', label: 'To', placeholder: 'Activity/place', defaultValue: 'Water Sports' },
    { name: 'date', label: 'Depart', type: 'date', defaultValue: '2026-07-15' },
    { name: 'people', label: 'Passengers', type: 'select', defaultValue: '2 Passengers', options: ['1 Passenger', '2 Passengers', '3 Passengers', '4 Passengers', 'Family'] },
    { name: 'class', label: 'Class', type: 'select', defaultValue: 'Standard', options: ['Standard', 'Premium', 'Private'] },
  ],
  items: [
    createItem(1, 'Goa Scuba Diving Experience', 'Goa → Grande Island', 2499, 'Water Sports', {
      oldPrice: 3499, discount: '-28%', departTime: '08:00', arrivalTime: '13:00', duration: '5h 00m', durationMinutes: 300, distance: 'Boat + dive', source: 'Goa', destination: 'Grande Island', rating: '4.8', reviews: '(1540 reviews)', capacity: '2 travellers', date: '15 Jul', operator: 'Certified Dive Team',
      image: 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80',
      tags: ['Water Sports', 'Adventure', 'Guide', 'Equipment'],
      highlights: ['Instructor included', 'Safety gear', 'Boat ride', 'Underwater photos'],
      description: 'Guided beginner-friendly scuba diving experience with equipment and boat transfer.',
      details: [{ label: 'Location', value: 'Grande Island' }, { label: 'Includes', value: 'Gear + instructor' }, { label: 'Age Limit', value: '12+' }, { label: 'Slot', value: 'Morning' }],
      priceNote: 'per person'
    }),
    createItem(2, 'Jaipur Heritage Walk', 'Jaipur → Old City', 799, 'Cultural', {
      oldPrice: 1199, discount: '-33%', departTime: '07:30', arrivalTime: '10:30', duration: '3h 00m', durationMinutes: 180, distance: '4 km walk', source: 'Jaipur', destination: 'Old City', rating: '4.7', reviews: '(860 reviews)', capacity: 'Small group', date: 'Today', operator: 'Local Expert',
      image: 'https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=900&q=80',
      tags: ['Cultural', 'Sightseeing', 'Guide', 'Walking'],
      highlights: ['Local guide', 'Hidden lanes', 'Photo stops', 'History stories'],
      details: [{ label: 'Meeting Point', value: 'Hawa Mahal' }, { label: 'Group Size', value: '10 max' }, { label: 'Language', value: 'English/Hindi' }, { label: 'Best Time', value: 'Morning' }],
      priceNote: 'per person'
    }),
    createItem(3, 'Manali Paragliding', 'Manali → Solang Valley', 2999, 'Adventure', {
      oldPrice: 3999, discount: '-25%', departTime: '10:00', arrivalTime: '12:00', duration: '2h 00m', durationMinutes: 120, distance: 'Flight + transfer', source: 'Manali', destination: 'Solang Valley', rating: '4.9', reviews: '(1320 reviews)', capacity: 'Solo ride', date: 'Tomorrow', operator: 'Licensed Pilot',
      image: 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=900&q=80',
      tags: ['Adventure', 'Premium', 'Guide', 'Safety'],
      highlights: ['Licensed pilot', 'Safety briefing', 'Mountain views', 'Video option'],
      details: [{ label: 'Flight Time', value: '8-12 min' }, { label: 'Location', value: 'Solang Valley' }, { label: 'Weight Limit', value: '30-90 kg' }, { label: 'Weather', value: 'Subject to wind' }],
      priceNote: 'per person'
    }),
    createItem(4, 'Mumbai Street Food Tour', 'Mumbai → Mohammed Ali Road', 1199, 'Food', {
      oldPrice: 1599, discount: '-25%', departTime: '18:00', arrivalTime: '21:00', duration: '3h 00m', durationMinutes: 180, distance: 'Food trail', source: 'Mumbai', destination: 'Food Street', rating: '4.6', reviews: '(680 reviews)', capacity: 'Group', date: 'Tonight', operator: 'Food Walks India',
      image: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=900&q=80',
      tags: ['Food', 'Cultural', 'Walking', 'Guide'],
      highlights: ['7 tastings', 'Local guide', 'Famous dishes', 'Evening walk'],
      details: [{ label: 'Includes', value: 'Food tastings' }, { label: 'Meeting Point', value: 'CST' }, { label: 'Group Size', value: '12 max' }, { label: 'Food Type', value: 'Veg/Non-veg' }],
      priceNote: 'per person'
    }),
    createItem(5, 'Kerala Backwater Canoe Ride', 'Alleppey → Backwaters', 1799, 'Nature', {
      oldPrice: 2299, discount: '-21%', departTime: '06:30', arrivalTime: '10:30', duration: '4h 00m', durationMinutes: 240, distance: 'Village canals', source: 'Alleppey', destination: 'Backwaters', rating: '4.8', reviews: '(970 reviews)', capacity: '2 travellers', date: '16 Jul', operator: 'Village Canoe Team',
      image: 'https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=900&q=80',
      tags: ['Nature', 'Cultural', 'Guide', 'Breakfast'],
      highlights: ['Canoe ride', 'Village breakfast', 'Bird watching', 'Quiet canals'],
      details: [{ label: 'Includes', value: 'Breakfast' }, { label: 'Best Time', value: 'Morning' }, { label: 'Guide', value: 'Local guide' }, { label: 'Route', value: 'Village canals' }],
      priceNote: 'per person'
    }),
    createItem(6, 'Delhi Monuments Day Tour', 'Delhi → Old & New Delhi', 2199, 'Sightseeing', {
      oldPrice: 2999, discount: '-26%', departTime: '09:00', arrivalTime: '17:00', duration: '8h 00m', durationMinutes: 480, distance: 'City tour', source: 'Delhi', destination: 'Monuments', rating: '4.7', reviews: '(1210 reviews)', capacity: 'Private car', date: '17 Jul', operator: 'Heritage Tours',
      image: 'https://images.unsplash.com/photo-1587474260584-136574528ed5?auto=format&fit=crop&w=900&q=80',
      tags: ['Sightseeing', 'Cultural', 'Private', 'Guide'],
      highlights: ['Qutub Minar', 'India Gate', 'Lotus Temple', 'Private vehicle'],
      details: [{ label: 'Includes', value: 'Guide + car' }, { label: 'Pickup', value: 'Hotel' }, { label: 'Duration', value: 'Full day' }, { label: 'Entry', value: 'Extra' }],
      priceNote: 'per person'
    }),
    createItem(7, 'Rishikesh River Rafting', 'Rishikesh → Shivpuri', 1299, 'Adventure', {
      oldPrice: 1799, discount: '-27%', departTime: '11:00', arrivalTime: '14:00', duration: '3h 00m', durationMinutes: 180, distance: '16 km raft', source: 'Rishikesh', destination: 'Shivpuri', rating: '4.8', reviews: '(1880 reviews)', capacity: 'Group raft', date: 'Weekend', operator: 'Rafting Pro',
      image: 'https://images.unsplash.com/photo-1500534623283-312aade485b7?auto=format&fit=crop&w=900&q=80',
      tags: ['Adventure', 'Water Sports', 'Safety', 'Guide'],
      highlights: ['16 km rafting', 'Safety gear', 'Instructor', 'Cliff jump option'],
      details: [{ label: 'Distance', value: '16 km' }, { label: 'Age Limit', value: '14+' }, { label: 'Includes', value: 'Gear' }, { label: 'Difficulty', value: 'Moderate' }],
      priceNote: 'per person'
    }),
    createItem(8, 'Udaipur Sunset Boat Ride', 'Udaipur → Lake Pichola', 999, 'Sightseeing', {
      oldPrice: 1399, discount: '-28%', departTime: '17:00', arrivalTime: '18:30', duration: '1h 30m', durationMinutes: 90, distance: 'Lake route', source: 'Udaipur', destination: 'Lake Pichola', rating: '4.6', reviews: '(740 reviews)', capacity: 'Shared boat', date: 'Today', operator: 'Lake Tours',
      image: 'https://images.unsplash.com/photo-1599661046827-dacde6976549?auto=format&fit=crop&w=900&q=80',
      tags: ['Sightseeing', 'Nature', 'Sunset', 'Family'],
      highlights: ['Sunset views', 'Lake Palace view', 'Shared boat', 'Photo stops'],
      details: [{ label: 'Boarding', value: 'City Palace Jetty' }, { label: 'Best Time', value: 'Sunset' }, { label: 'Duration', value: '90 min' }, { label: 'Type', value: 'Shared ride' }],
      priceNote: 'per person'
    }),
  ],
};
