import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Search,
  MapPin,
  CalendarDays,
  Users,
  Star,
  Clock,
  ShieldCheck,
  Heart,
  SlidersHorizontal,
  CheckCircle2,
  X,
  ChevronRight,
  Info,
} from 'lucide-react';
import './TravelServicePage.css';
import { useBooking } from '../context/BookingContext.jsx';
import { getBookableTrips } from '../api/trips.js';
import { createBooking, confirmBooking } from '../api/bookings.js';
import { BookingConfirmationDialog, BookingDetailsDialog } from './bookings/BookingDialogs.jsx';
import './bookings/BookingDialogs.css';

const formatPrice = (price) => {
  if (!price && price !== 0) return 'Custom';
  if (price === 0) return 'Included';
  return `₹${Number(price).toLocaleString('en-IN')}`;
};

const getRatingNumber = (rating) => {
  const parsed = Number.parseFloat(rating);
  return Number.isNaN(parsed) ? 0 : parsed;
};

const getStars = (rating) => {
  const score = getRatingNumber(rating);
  if (!score) return '●';
  const filled = Math.max(1, Math.min(5, Math.round(score)));
  return '★'.repeat(filled) + '☆'.repeat(5 - filled);
};

const sortItems = (items, selectedSort) => {
  const sorted = [...items];

  if (selectedSort === 'price-low') return sorted.sort((a, b) => (a.price || 0) - (b.price || 0));
  if (selectedSort === 'price-high') return sorted.sort((a, b) => (b.price || 0) - (a.price || 0));
  if (selectedSort === 'rating') return sorted.sort((a, b) => getRatingNumber(b.rating) - getRatingNumber(a.rating));
  if (selectedSort === 'departure') return sorted.sort((a, b) => String(a.departTime || '').localeCompare(String(b.departTime || '')));
  if (selectedSort === 'arrival') return sorted.sort((a, b) => String(a.arrivalTime || '').localeCompare(String(b.arrivalTime || '')));
  if (selectedSort === 'fastest') return sorted.sort((a, b) => (a.durationMinutes || 99999) - (b.durationMinutes || 99999));

  return sorted;
};

export default function TravelServicePage({ config }) {
  const navigate = useNavigate();
  const { booking, updateBooking } = useBooking();
  const [activeFilter, setActiveFilter] = useState('All');
  const [favorites, setFavorites] = useState({});
  const [selectedItem, setSelectedItem] = useState(null);
  const [selectedSort, setSelectedSort] = useState('recommended');
  const [searched, setSearched] = useState(false); const [trips, setTrips] = useState([]); const [tripId, setTripId] = useState(''); const [saving, setSaving] = useState(false); const [confirmed, setConfirmed] = useState(null); const [bookingItem, setBookingItem] = useState(null);
  const [formValues, setFormValues] = useState(() => {
    const defaults = {};
    config.searchFields.forEach((field) => {
      defaults[field.name] = booking.publicSearches?.[config.bookingType] ?.criteria?.[field.name] ?? field.defaultValue ?? '';
    });
    return defaults;
  });

  const filters = ['All', ...(config.filters || [])];
  const filteredItems = useMemo(() => {
    let filtered = activeFilter === 'All'
      ? config.items
      : config.items.filter((item) => item.category === activeFilter || item.tags?.includes(activeFilter));
    if (config.enableBooking && searched) { const from = String(formValues.from || '').trim().toLowerCase(); const to = String(formValues.to || '').trim().toLowerCase(); const busClass = String(formValues.busClass || '').toLowerCase(); filtered = filtered.filter((item) => (!from || item.source.toLowerCase().includes(from)) && (!to || item.destination.toLowerCase().includes(to)) && (!busClass || item.category.toLowerCase().includes(busClass) || item.tags.some((tag) => tag.toLowerCase().includes(busClass)))); }

    return sortItems(filtered, selectedSort);
  }, [activeFilter, config.items, selectedSort, config.enableBooking, searched, formValues]);
  useEffect(() => { if (config.enableBooking) getBookableTrips().then((items) => { setTrips(items); if (items[0]) setTripId(String(items[0].id)); }).catch(() => {}); }, [config.enableBooking]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormValues((prev) => {
      const criteria = { ...prev, [name]: value };
      updateBooking({ publicSearches: { ...booking.publicSearches, [config.bookingType]: { criteria } } });
      return criteria;
    });
  };

  const openDetails = (item) => setSelectedItem(item);
  const closeDetails = () => setSelectedItem(null);
  const search = () => { setSearched(true); updateBooking({ publicSearches: { ...booking.publicSearches, [config.bookingType]: { criteria: formValues } } }); };
  const book = async () => { if (!tripId || !bookingItem) return; setSaving(true); try { const passengers = Number.parseInt(formValues.passengers, 10) || 1; const draft = await createBooking({ tripId: Number(tripId), bookingType: config.bookingType, provider: bookingItem.operator, providerBookingId: `${bookingItem.operator}-${bookingItem.id}`, travelDate: formValues.date || new Date().toISOString().slice(0, 10), amount: bookingItem.price * passengers, currency: 'INR', notes: `Bus type: ${bookingItem.category}; Amenities: ${bookingItem.tags.join(', ')}`, origin: bookingItem.source, destination: bookingItem.destination, departure: bookingItem.departTime, arrival: bookingItem.arrivalTime, duration: bookingItem.duration, estimatedFare: bookingItem.price, passengerCount: passengers }); const next = await confirmBooking(draft.bookingId); setSelectedItem(null); setBookingItem(null); setConfirmed(next); window.dispatchEvent(new Event('travel-planner-booking-updated')); } finally { setSaving(false); } };

  return (
    <div
      className="service-page"
      style={{
        '--accent': config.accent || '#003580',
        '--accent-2': config.accent2 || '#0b63ce',
        '--accent-soft': config.accentSoft || '#eaf2ff',
        '--button-gradient': config.buttonGradient || 'linear-gradient(135deg, #003580, #0b63ce)',
      }}
    >
      <header className="service-topbar">
        <div className="service-shell">
          <div className="service-title-row">
            <div className="service-logo-badge">
              {config.logoImage ? <img src={config.logoImage} alt="" /> : <span>{config.icon}</span>}
            </div>
            <div>
              <p className="service-eyebrow">{config.badge}</p>
              <h1>{config.headerTitle || config.title}</h1>
            </div>
          </div>

          <form className="service-search-card" onSubmit={(event) => { event.preventDefault(); search(); }}>
            {config.searchFields.map((field) => (
              <label key={field.name} className="service-field">
                <span>{field.label}</span>
                {field.type === 'select' ? (
                  <select name={field.name} value={formValues[field.name]} onChange={handleChange}>
                    {field.options.map((option) => (
                      <option key={option} value={option}>{option}</option>
                    ))}
                  </select>
                ) : (
                  <input
                    name={field.name}
                    type={field.type || 'text'}
                    min={field.type === 'date' ? new Date().toISOString().slice(0, 10) : undefined}
                    value={formValues[field.name]}
                    onChange={handleChange}
                    placeholder={field.placeholder}
                  />
                )}
              </label>
            ))}
            <button type="submit" className="service-search-btn">
              <Search size={19} /> Search
            </button>
          </form>
        </div>
      </header>

      <main className="service-results-area">
        <div className="service-shell service-layout">
          <aside className="service-filters">
            <h2><SlidersHorizontal size={18} /> Filters</h2>

            <div className="filter-group">
              <h3>{config.filterTitle || 'Type'}</h3>
              {filters.map((filter) => (
                <label key={filter} className="filter-check">
                  <input
                    type="checkbox"
                    checked={activeFilter === filter}
                    onChange={() => setActiveFilter(filter)}
                  />
                  <span>{filter}</span>
                </label>
              ))}
            </div>

            <div className="filter-divider" />

            <div className="service-tip">
              <ShieldCheck size={18} />
              <div>
                <strong>{config.tipTitle}</strong>
                <p>{config.tipText}</p>
              </div>
            </div>
          </aside>

          <section className="service-list-section">
            <div className="service-list-header">
              <div>
                <h2>{filteredItems.length} {config.resultCountLabel || 'Options'} Found</h2>
                <p>{config.resultsSubheading || 'Select source and destination to search'}</p>
              </div>
              <div className="sort-row">
                <span>Sort by:</span>
                <select value={selectedSort} onChange={(e) => setSelectedSort(e.target.value)}>
                  <option value="recommended">Recommended</option>
                  <option value="price-low">Price (Low to High)</option>
                  <option value="price-high">Price (High to Low)</option>
                  <option value="departure">Departure Time</option><option value="arrival">Arrival Time</option><option value="fastest">Duration</option>
                </select>
              </div>
            </div>

            <div className="service-card-list">
              {filteredItems.map((item) => (
                <article key={item.id} className="service-result-card" onClick={() => openDetails(item)}>
                  <div className="result-image-wrap">
                    <img src={item.image || config.defaultImage} alt={item.title} loading="lazy" />
                    {item.discount && <span className="discount-badge">{item.discount}</span>}
                  </div>

                  <div className="result-main">
                    <div className="result-title-line">
                      <div>
                        <h3>{item.title}</h3>
                        <p className="operator-line">{item.operator || item.category}</p>
                      </div>
                      <button
                        type="button"
                        className={`heart-action ${favorites[item.id] ? 'active' : ''}`}
                        aria-label="Save"
                        onClick={(event) => {
                          event.stopPropagation();
                          setFavorites((prev) => ({ ...prev, [item.id]: !prev[item.id] }));
                        }}
                      >
                        <Heart size={18} fill={favorites[item.id] ? 'currentColor' : 'none'} />
                      </button>
                    </div>

                    <div className="journey-line">
                      <div className="journey-point">
                        <strong>{item.departTime || item.startTime || 'Start'}</strong>
                        <span>{item.source || item.route?.split('→')?.[0]?.trim() || 'From'}</span>
                      </div>
                      <div className="journey-duration">
                        <span>{item.duration}</span>
                        <i />
                        <small>{item.distance || item.category}</small>
                      </div>
                      <div className="journey-point right">
                        <strong>{item.arrivalTime || item.endTime || 'End'}</strong>
                        <span>{item.destination || item.route?.split('→')?.[1]?.trim() || item.route}</span>
                      </div>
                    </div>

                    <div className="tag-row">
                      {item.tags.slice(0, 5).map((tag) => <span key={tag}>{tag}</span>)}
                    </div>

                    <div className="rating-line">
                      <span className="stars">{getStars(item.rating)}</span>
                      <span>{item.rating}</span>
                      <small>{item.reviews || item.capacity}</small>
                    </div>
                  </div>

                  <div className="result-price-box">
                    {item.oldPrice && <del>{formatPrice(item.oldPrice)}</del>}
                    <strong>{item.priceLabel || formatPrice(item.price)}</strong>
                    <span>{item.priceNote}</span>
                    <button
                      type="button"
                      data-booking-action
                      data-booking-type={config.bookingType}
                      data-booking-selection-id={item.id}
                      onPointerDown={() => updateBooking({ selectedTransport: { type: config.bookingType, item } })}
                      onClick={(event) => {
                        event.stopPropagation();
                        config.enableBooking ? setBookingItem(item) : openDetails(item);
                      }}
                    >
                      {config.ctaLabel} <ChevronRight size={16} />
                    </button>
                    {config.enableBooking && <button type="button" className="service-details-btn" onClick={(event) => { event.stopPropagation(); openDetails(item); }}>View Details</button>}
                  </div>
                </article>
              ))}
              {!filteredItems.length && <p className="service-empty">No buses found.</p>}
            </div>
          </section>
        </div>
      </main>

      {selectedItem && (
        <div className="service-modal-overlay" onClick={closeDetails}>
          <div className="service-modal" onClick={(event) => event.stopPropagation()}>
            <button type="button" className="modal-close" onClick={closeDetails} aria-label="Close details">
              <X size={20} />
            </button>

            <div className="modal-image-head">
              <img src={selectedItem.image || config.defaultImage} alt={selectedItem.title} />
              <div className="modal-shade" />
              <div className="modal-heading">
                <span>{selectedItem.category}</span>
                <h2>{selectedItem.title}</h2>
                <p><MapPin size={17} /> {selectedItem.route}</p>
              </div>
            </div>

            <div className="modal-body-content">
              <div className="modal-summary-grid">
                <div><Clock size={18} /><span>Duration</span><strong>{selectedItem.duration}</strong></div>
                <div><Star size={18} /><span>Rating / Status</span><strong>{selectedItem.rating}</strong></div>
                <div><Users size={18} /><span>For</span><strong>{selectedItem.capacity}</strong></div>
                <div><CalendarDays size={18} /><span>Date / Time</span><strong>{selectedItem.date}</strong></div>
              </div>

              <section className="modal-info-section">
                <h3><Info size={18} /> Details</h3>
                <p>{selectedItem.fullDescription || selectedItem.description}</p>
              </section>

              <section className="modal-info-section">
                <h3><CheckCircle2 size={18} /> Highlights</h3>
                <div className="modal-chip-row">
                  {(selectedItem.highlights || selectedItem.tags).map((tag) => <span key={tag}>{tag}</span>)}
                </div>
              </section>

              <div className="modal-detail-grid">
                {(selectedItem.details || defaultDetails(selectedItem)).map((detail) => (
                  <div key={detail.label}>
                    <span>{detail.label}</span>
                    <strong>{detail.value}</strong>
                  </div>
                ))}
              </div>

              <div className="modal-footer-actions">
                <div>
                  <span>{selectedItem.priceNote || 'price'}</span>
                  <strong>{selectedItem.priceLabel || formatPrice(selectedItem.price)}</strong>
                </div>
                <button type="button" data-booking-action data-booking-type={config.bookingType} data-booking-selection-id={selectedItem.id} onClick={() => config.enableBooking ? setBookingItem(selectedItem) : updateBooking({ selectedTransport: { type: config.bookingType, item: selectedItem } })}>{config.enableBooking ? 'Book Now' : (config.confirmLabel || `Continue ${config.ctaLabel}`)}</button>
              </div>
            </div>
          </div>
        </div>
      )}
      {config.enableBooking && bookingItem && <BookingDetailsDialog type="BUS" option={{ origin: bookingItem.source, destination: bookingItem.destination, travelDate: formValues.date, provider: `${bookingItem.operator} · ${bookingItem.category} · ${formValues.passengers}`, amount: bookingItem.price * (Number.parseInt(formValues.passengers, 10) || 1), currency: 'INR' }} trips={trips} tripId={tripId} onTripChange={setTripId} onClose={() => setBookingItem(null)} onConfirm={book} saving={saving}/>}<BookingConfirmationDialog booking={confirmed} tripName={trips.find((trip) => String(trip.id) === tripId)?.tripName} onViewTrip={() => navigate(`/trips/${tripId}/view`)} onMyBookings={() => navigate('/my-trips')} onContinue={() => setConfirmed(null)} onClose={() => setConfirmed(null)}/>
    </div>
  );
}

const defaultDetails = (item) => [
  { label: 'Category', value: item.category },
  { label: 'Route / Place', value: item.route },
  { label: 'Travel time', value: item.duration },
  { label: 'Availability', value: item.capacity },
];

export const createItem = (id, title, route, price, category, extra = {}) => ({
  id,
  title,
  route,
  price,
  category,
  duration: extra.duration || 'Flexible',
  durationMinutes: extra.durationMinutes,
  rating: extra.rating || '4.7',
  reviews: extra.reviews,
  capacity: extra.capacity || '2 travellers',
  date: extra.date || 'Today',
  description: extra.description || 'Comfortable, verified and travel-ready option for your next trip.',
  fullDescription: extra.fullDescription,
  tags: extra.tags || [category, 'Instant Booking', 'Verified'],
  highlights: extra.highlights,
  details: extra.details,
  image: extra.image,
  priceNote: extra.priceNote || 'per person',
  priceLabel: extra.priceLabel,
  oldPrice: extra.oldPrice,
  discount: extra.discount,
  departTime: extra.departTime,
  arrivalTime: extra.arrivalTime,
  startTime: extra.startTime,
  endTime: extra.endTime,
  distance: extra.distance,
  source: extra.source,
  destination: extra.destination,
  operator: extra.operator,
});
