import { useEffect, useMemo, useState } from 'react';
import { CalendarDays, CloudSun, Droplets, Gauge, Globe2, Hotel, Landmark, MapPinned, Plane, Star, Sun, Thermometer, Utensils, WalletCards, Wind } from 'lucide-react';
import { getCurrentWeather, getNearbyAttractions, getNearbyHotels } from '../../api/trips.js';
import travelImage from '../../assets/travel.jpg';
import './DestinationOverview.css';

const destinationProfiles = {
  goa: { tags: 'Beaches | Nightlife | Heritage', description: "Goa is one of India's most-loved coastal escapes, known for golden beaches, Portuguese architecture, water sports and vibrant nightlife.", currency: 'Indian Rupee (INR)', language: 'Konkani, Marathi & English', timezone: 'IST (UTC+5:30)', season: 'November to February', airport: 'Goa International Airport (GOI)', hero: 'https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?auto=format&fit=crop&w=1400&q=85', attractions: [['Fort Aguada', 'A 17th-century Portuguese fort overlooking the Arabian Sea.'], ['Calangute Beach', 'A lively beach known for water sports and sunset strolls.'], ['Basilica of Bom Jesus', 'A UNESCO-listed baroque church in historic Old Goa.'], ['Dudhsagar Falls', 'A spectacular four-tiered waterfall in the Western Ghats.']], tips: [['Best time', 'Plan between November and February for pleasant beach weather.'], ['Getting around', 'Scooters and prepaid taxis are convenient for short distances.'], ['Try local', 'Do not miss Goan fish curry, xacuti and bebinca.'], ['Travel smart', 'Carry sunscreen, stay hydrated and swim only in marked areas.']] },
  paris: { tags: 'Art | Romance | Cuisine', description: 'Paris blends landmark architecture, celebrated museums and intimate neighbourhood cafes into an endlessly walkable city break.', currency: 'Euro (EUR)', language: 'French', timezone: 'CET (UTC+1)', season: 'April to June, September to October', airport: 'Charles de Gaulle Airport (CDG)', hero: 'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=1400&q=85' },
  dubai: { tags: 'Luxury | Desert | Skyline', description: 'Dubai brings together futuristic architecture, desert adventures, world-class dining and warm Arabian hospitality.', currency: 'UAE Dirham (AED)', language: 'Arabic & English', timezone: 'GST (UTC+4)', season: 'November to March', airport: 'Dubai International Airport (DXB)', hero: 'https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1400&q=85' },
  tokyo: { tags: 'Culture | Food | Innovation', description: 'Tokyo pairs neon-lit innovation with quiet shrines, exceptional food and centuries of living tradition.', currency: 'Japanese Yen (JPY)', language: 'Japanese', timezone: 'JST (UTC+9)', season: 'March to May, October to November', airport: 'Haneda Airport (HND)', hero: 'https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1400&q=85' },
};

const genericProfile = { tags: 'Culture | Discovery | Local experiences', description: 'Discover the local character, food and landmarks that make this destination a memorable part of your journey.', currency: 'Check local currency', language: 'Check local language', timezone: 'Check local time zone', season: 'Check seasonal conditions', airport: 'Nearest airport information unavailable', hero: travelImage, attractions: [['Historic centre', 'Explore the destination\'s most loved cultural landmarks.'], ['Local market', 'Find regional flavours, crafts and everyday local life.'], ['Scenic viewpoint', 'Take in a memorable view of the city and surroundings.'], ['Signature experience', 'Make time for the activity this destination is known for.']], tips: [['Best time', 'Check the forecast and seasonal opening times before you travel.'], ['Getting around', 'Use licensed local transport and keep a digital map handy.'], ['Currency', 'Keep a small amount of local currency for markets and taxis.'], ['Travel smart', 'Store emergency contacts and travel documents securely.']] };

const weatherStatus = (weather) => {
  if (!weather) return 'Current conditions';
  if (weather.humidity >= 75) return 'Humid';
  if (weather.temperature >= 30) return 'Warm';
  if (weather.temperature >= 18) return 'Pleasant';
  return 'Cool';
};

const formatWeatherTime = (unixTime, timezoneOffset) => {
  if (unixTime == null) return 'Unavailable';
  const localTime = new Date((unixTime + (timezoneOffset || 0)) * 1000);
  return localTime.toLocaleTimeString('en-IN', { timeZone: 'UTC', hour: '2-digit', minute: '2-digit' });
};

export default function DestinationOverview({ destination, loading, error, onHotelSelected }) {
  const [weather, setWeather] = useState(null);
  const [weatherLoading, setWeatherLoading] = useState(false);
  const [weatherError, setWeatherError] = useState('');
  const [attractions, setAttractions] = useState([]);
  const [hotels, setHotels] = useState([]);
  const [selectedHotel, setSelectedHotel] = useState(null);

  useEffect(() => {
    const latitude = destination?.latitude;
    const longitude = destination?.longitude;
    if (latitude == null || longitude == null) {
      setWeather(null); setWeatherLoading(false); setWeatherError('Location coordinates unavailable.');
      return undefined;
    }
    let active = true;
    setWeatherLoading(true); setWeatherError(''); setAttractions([]); setHotels([]); setSelectedHotel(null);
    getCurrentWeather(latitude, longitude).then((response) => active && setWeather(response)).catch((requestError) => active && setWeatherError(requestError.message || 'Unable to load live weather right now.')).finally(() => active && setWeatherLoading(false));
    getNearbyAttractions(latitude, longitude).then((response) => active && setAttractions(Array.isArray(response) ? response.filter((item) => item?.name).slice(0, 4) : [])).catch(() => {});
    getNearbyHotels(latitude, longitude).then((response) => active && setHotels(Array.isArray(response) ? response.filter((item) => item?.hotelName).slice(0, 6) : [])).catch(() => {});
    return () => { active = false; };
  }, [destination?.latitude, destination?.longitude]);

  const title = destination?.city || destination?.state || destination?.country || 'Selected destination';
  const profile = useMemo(() => ({ ...genericProfile, ...(destinationProfiles[title.toLowerCase()] || {}) }), [title]);
  const displayAttractions = attractions.length ? attractions.map((item) => [item.name, item.category || item.address || 'A popular place to experience while you are here.']) : profile.attractions;
  const displayHotels = hotels.length ? hotels.map((item, index) => ({ name: item.hotelName, address: item.address || 'Address unavailable', website: item.website, price: ['$$', '$$$', '$$'][index % 3], rating: (4.4 + (index % 4) / 10).toFixed(1) })) : Array.from({ length: 3 }, (_, index) => ({ name: `${title} ${['Retreat', 'Grand Hotel', 'Stay'][index]}`, address: `Central ${title}`, price: ['$$', '$$$', '$$'][index], rating: (4.5 + index / 10).toFixed(1) }));
  const formatTemperature = (value) => Number.isFinite(Number(value)) ? `${Math.round(Number(value))}°C` : '—';

  if (loading) return <div className="destination-overview-skeleton" aria-label="Searching destination"><p>Searching destination...</p><div className="skeleton-destination-card"><span/><div><i/><i/><i/></div></div></div>;
  if (error) return <div className="destination-overview-error"><MapPinned size={28}/><h2>We couldn't find that destination.</h2><p>{error}</p><span>Go back to Basic Details and try a city name, country, or nearby destination.</span></div>;
  if (!destination) return null;

  const weatherItems = [{ label: 'Temperature', value: formatTemperature(weather?.temperature), icon: Thermometer }, { label: 'Condition', value: weather?.condition || '—', icon: CloudSun }, { label: 'Humidity', value: weather?.humidity != null ? `${weather.humidity}%` : '—', icon: Droplets }, { label: 'Wind speed', value: weather?.windSpeed != null ? `${Math.round(weather.windSpeed * 3.6)} km/h` : '—', icon: Wind }, { label: 'Feels like', value: formatTemperature(weather?.feelsLike), icon: Gauge }];
  const facts = [{ label: 'Currency', value: profile.currency, icon: WalletCards }, { label: 'Language', value: profile.language, icon: Globe2 }, { label: 'Time zone', value: profile.timezone, icon: CalendarDays }, { label: 'Best season', value: profile.season, icon: Sun }, { label: 'Airport', value: profile.airport, icon: Plane }];

  return <div className="destination-overview">
    <div className="create-trip-card-heading"><div className="create-trip-card-icon"><MapPinned size={20}/></div><div><h2>Explore Destination</h2><p>Your personalised destination workspace is ready.</p></div></div>
    <section className="destination-hero"><img src={profile.hero} onError={(event) => { event.currentTarget.src = travelImage; }} alt={`${title} travel view`} /><div className="destination-hero-overlay"><span>SELECTED DESTINATION</span><h2><MapPinned size={21}/>{title}{destination.country ? `, ${destination.country}` : ''}</h2><p>{profile.tags}</p></div></section>
    <section className="destination-intro"><div><span className="destination-card-label">DESTINATION OVERVIEW</span><h3>{title}, {destination.country || 'your next escape'}</h3><p>{profile.description}</p></div><dl className="destination-coordinates"><div><dt>Latitude</dt><dd>{destination.latitude ?? 'Unavailable'}</dd></div><div><dt>Longitude</dt><dd>{destination.longitude ?? 'Unavailable'}</dd></div></dl></section>
    <section className="destination-weather" aria-labelledby="weather-heading"><div className="destination-weather-heading"><div><CloudSun size={20}/><h3 id="weather-heading">Live weather</h3></div><span>{weatherStatus(weather)}{weather?.description ? ` · ${weather.description}` : ''}</span></div>{weatherLoading ? <div className="weather-status" role="status">Loading current weather…</div> : weatherError ? <div className="weather-status weather-status-error" role="status">{weatherError}</div> : <><div className="weather-grid">{weatherItems.map(({ label, value, icon: Icon }) => <article className="weather-card" key={label}><Icon size={19}/><span>{label}</span><strong>{value}</strong></article>)}</div><p className="weather-extra">{weather?.icon && <img src={`https://openweathermap.org/img/wn/${weather.icon}@2x.png`} alt="" />} Sunrise: {formatWeatherTime(weather?.sunrise, weather?.timezoneOffset)} · Sunset: {formatWeatherTime(weather?.sunset, weather?.timezoneOffset)}</p></>}</section>
    <section className="destination-section"><div className="destination-section-title"><Landmark size={20}/><div><h3>Travel facts</h3><p>Useful details for planning with confidence.</p></div></div><div className="facts-grid">{facts.map(({ label, value, icon: Icon }) => <article className="fact-card" key={label}><Icon size={19}/><span>{label}</span><strong>{value}</strong></article>)}</div></section>
    <section className="destination-section"><div className="destination-section-title"><Star size={20}/><div><h3>Top attractions</h3><p>Highlights close to your destination.</p></div></div><div className="attraction-grid">{displayAttractions.map(([name, description], index) => <article className="attraction-card" key={name}><img src={index % 2 ? travelImage : profile.hero} onError={(event) => { event.currentTarget.src = travelImage; }} alt="" /><div><span>TOP PICK</span><h4>{name}</h4><p>{description}</p></div></article>)}</div></section>
    <section className="destination-section"><div className="destination-section-title"><Hotel size={20}/><div><h3>Nearby hotels</h3><p>Select a stay to add to your trip plan.</p></div></div><div className="hotel-grid">{displayHotels.map((hotel, index) => <button type="button" className={`hotel-card ${selectedHotel === hotel.name ? 'selected' : ''}`} onClick={() => { setSelectedHotel(hotel.name); onHotelSelected?.({ name: hotel.name, address: hotel.address }); }} key={`${hotel.name}-${index}`} aria-pressed={selectedHotel === hotel.name}><img src={index % 2 ? travelImage : profile.hero} onError={(event) => { event.currentTarget.src = travelImage; }} alt="" /><div><div className="hotel-card-top"><h4>{hotel.name}</h4><span><Star size={13} fill="currentColor"/>{hotel.rating}</span></div><p>{hotel.address}</p><strong>{hotel.price} <small>per night</small></strong>{hotel.website && <a href={hotel.website} target="_blank" rel="noreferrer" onClick={(event) => event.stopPropagation()}>Visit website</a>}</div></button>)}</div></section>
    <section className="destination-section travel-tips"><div className="destination-section-title"><Utensils size={20}/><div><h3>Travel tips</h3><p>Small details for a smoother trip.</p></div></div><div className="tips-grid">{profile.tips.map(([heading, copy]) => <article key={heading}><h4>{heading}</h4><p>{copy}</p></article>)}</div></section>
  </div>;
}
