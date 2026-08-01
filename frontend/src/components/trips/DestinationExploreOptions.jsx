import { Building2, Check, MapPin, Phone, Star } from 'lucide-react';
import './DestinationExploreOptions.css';

function CardSkeletons({ count, className }) {
  return <div className={className}>{Array.from({ length: count }, (_, index) => <div className="explore-card-skeleton" key={index}><span/><i/><i/></div>)}</div>;
}

export default function DestinationExploreOptions({ attractions, hotels, loading, attractionsError, hotelsError, selectedHotel, onSelectHotel }) {
  return <div className="destination-explore-options">
    <section className="explore-option-section"><div className="explore-section-heading"><div><h3>Tourist attractions</h3><p>Popular places to add to your itinerary.</p></div></div>
      {loading ? <CardSkeletons count={4} className="attraction-card-grid"/> : attractionsError ? <p className="explore-friendly-message">{attractionsError}</p> : attractions.length === 0 ? <p className="explore-friendly-message">No nearby attractions found.</p> : <div className="attraction-card-grid">{attractions.map((attraction) => <article className="attraction-card" key={`${attraction.name}-${attraction.address}`}><div className="attraction-image-placeholder"><MapPin size={22}/></div><div><strong>{attraction.name}</strong><p>{attraction.address || 'Address unavailable'}</p>{attraction.rating != null && <span><Star size={13} fill="currentColor"/> {attraction.rating}</span>}</div></article>)}</div>}
    </section>

    <section className="explore-option-section hotel-option-section"><div className="explore-section-heading"><div><h3>Select a hotel</h3><p>Choose one nearby stay for this trip.</p></div></div>
      {loading ? <CardSkeletons count={3} className="hotel-card-list"/> : hotelsError ? <p className="explore-friendly-message">{hotelsError}</p> : hotels.length === 0 ? <p className="explore-friendly-message">No hotels found.</p> : <div className="hotel-card-list">{hotels.map((hotel) => {
        const isSelected = selectedHotel?.hotelName === hotel.hotelName && selectedHotel?.address === hotel.address;
        return <button className={`nearby-hotel-card ${isSelected ? 'selected' : ''}`} type="button" key={`${hotel.hotelName}-${hotel.address}`} onClick={() => onSelectHotel(hotel)}><div className="hotel-image-placeholder"><Building2 size={23}/></div><div className="hotel-card-content"><strong>{hotel.hotelName}</strong><p><MapPin size={14}/>{hotel.address || 'Address unavailable'}</p>{hotel.website && <span>{hotel.website}</span>}{hotel.phone && <span><Phone size={13}/>{hotel.phone}</span>}{hotel.rating != null && <span><Star size={13} fill="currentColor"/>{hotel.rating}</span>}</div>{isSelected && <span className="hotel-selected-check"><Check size={16}/></span>}</button>;
      })}</div>}
      <div className="selected-hotel-summary"><strong>Selected Hotel</strong><span>{selectedHotel?.hotelName || 'No hotel selected'}</span><strong>Hotel Address</strong><span>{selectedHotel?.address || 'Select a hotel to auto-fill its address.'}</span></div>
    </section>
  </div>;
}
