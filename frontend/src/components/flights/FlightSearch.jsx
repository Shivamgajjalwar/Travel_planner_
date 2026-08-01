import { useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import {
  LoaderCircle,
  Plane,
  Search,
  SlidersHorizontal,
  X,
} from "lucide-react";
import { searchFlights } from "../../services/flightService.js";
import { useAuth } from "../../context/AuthContext.jsx";
import { useBooking } from "../../context/BookingContext.jsx";
import { resolveDestination } from "../../services/destinationResolver.js";
import "./FlightSearch.css";

const today = new Date().toISOString().slice(0, 10);
const initial = (booking) =>
  booking.flightSearch?.params || {
    origin: booking.origin || "",
    destination: booking.destination?.city || "",
    travelDate: booking.travelDate || "",
    passengers: booking.travellers || 1,
  };
const minutes = (duration) => {
  const match = String(duration || "").match(/(\d+)h\s*(\d+)m/);
  return match
    ? Number(match[1]) * 60 + Number(match[2])
    : Number.MAX_SAFE_INTEGER;
};
const timestamp = (value) => {
  const time = new Date(value).getTime();
  return Number.isNaN(time) ? 0 : time;
};
const time = (value) =>
  value
    ? new Date(value).toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
      })
    : "—";

export default function FlightSearch({ compact = false, onFlightSelected }) {
  const navigate = useNavigate();
  const location = useLocation();
  const { isAuthenticated } = useAuth();
  const { booking, updateBooking } = useBooking();
  const [params, setParams] = useState(() => initial(booking));
  const [results, setResults] = useState(
    () => booking.flightSearch?.results || [],
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [modalFlight, setModalFlight] = useState(
    () => booking.pendingSelection?.flight || null,
  );
  const [drawer, setDrawer] = useState(false);
  const [filters, setFilters] = useState({
    durations: [],
    fares: [],
    airlines: [],
    sort: "CHEAPEST",
  });
  const change = (name, value) =>
    setParams((current) => ({ ...current, [name]: value }));
  const search = async (event) => {
    event?.preventDefault();
    try {
      setLoading(true);
      setError("");
      const payload = { ...params, passengers: Number(params.passengers) };
      const response = await searchFlights(payload);
      setResults(response.flights || []);
      setMessage(
        response.providerMessage ||
          "Estimated fares are indicative only and are not live ticket prices.",
      );
      updateBooking({
        flightSearch: { params: payload, results: response.flights || [] },
        origin: payload.origin,
        travelDate: payload.travelDate,
        travellers: payload.passengers,
      });
    } catch (e) {
      setError(e.message || "Unable to search flights.");
    } finally {
      setLoading(false);
    }
  };
  const openChoice = async (flight) => {
    const snapshot = {
      ...flight,
      estimatedFare: Number(flight.price || 0),
      duration: flight.duration || "Not available",
    };
    if (onFlightSelected) {
      try {
        setError("");
        await onFlightSelected(snapshot, params);
      } catch (requestError) {
        setError(requestError.message || "Unable to save the selected flight.");
      }
      return;
    }
    if (!isAuthenticated) {
      updateBooking({
        pendingSelection: {
          flight: snapshot,
          params,
          returnTo: `${location.pathname}${location.search}`,
        },
        selectedFlight: snapshot,
        flightSearch: { params, results },
      });
      navigate("/login", {
        state: {
          from: location,
          authMessage:
            "Please log in to select this flight. Your search and selected flight will be waiting for you.",
        },
      });
      return;
    }
    setModalFlight(snapshot);
  };
  const continueJourney = async (bookingType) => {
    try {
      setError("");
      const destination =
        bookingType === "COMPLETE_TRIP"
          ? await resolveDestination(
              modalFlight.destination || params.destination,
            )
          : booking.destination;
      updateBooking({
        bookingType,
        selectedFlight: modalFlight,
        pendingSelection: null,
        origin: params.origin,
        travelDate: params.travelDate,
        travellers: Number(params.passengers),
        transport: "FLIGHT",
        transportCost: Number(
          modalFlight.estimatedFare || modalFlight.price || 0,
        ),
        ...(destination ? { destination } : {}),
      });
      setModalFlight(null);
      navigate(
        bookingType === "FLIGHT_ONLY"
          ? "/dashboard/create-trip/payment"
          : "/dashboard/create-trip/details",
      );
    } catch (requestError) {
      setError(
        requestError.message || "Unable to resolve the selected destination.",
      );
    }
  };
  const visible = useMemo(
    () =>
      results
        .filter((flight) => {
          const length = minutes(flight.duration);
          const fare = Number(flight.price || 0);
          const airline = String(flight.airline || "").toLowerCase();
          const d = filters.durations;
          if (
            d.length &&
            !d.some((value) =>
              value === "under2"
                ? length < 120
                : value === "two4"
                  ? length >= 120 && length < 240
                  : length >= 240,
            )
          )
            return false;
          const f = filters.fares;
          if (
            f.length &&
            !f.some((value) =>
              value === "under5"
                ? fare < 5000
                : value === "five10"
                  ? fare >= 5000 && fare < 10000
                  : fare >= 10000,
            )
          )
            return false;
          return (
            !filters.airlines.length ||
            filters.airlines.some((value) =>
              airline.includes(value.toLowerCase()),
            )
          );
        })
        .sort((a, b) =>
          filters.sort === "CHEAPEST"
            ? Number(a.price || 0) - Number(b.price || 0)
            : filters.sort === "FASTEST"
              ? minutes(a.duration) - minutes(b.duration)
              : filters.sort === "EARLIEST"
                ? timestamp(a.departureTime) - timestamp(b.departureTime)
                : timestamp(b.departureTime) - timestamp(a.departureTime),
        ),
    [results, filters],
  );
  const toggle = (group, value) =>
    setFilters((current) => ({
      ...current,
      [group]: current[group].includes(value)
        ? current[group].filter((item) => item !== value)
        : [...current[group], value],
    }));
  const sidebar = (
    <aside className={`flight-filters ${drawer ? "open" : ""}`}>
      <button className="flight-filter-close" onClick={() => setDrawer(false)}>
        <X size={20} />
      </button>
      <h3>Filters</h3>
      <Filter
        title="Duration"
        group="durations"
        options={[
          ["under2", "Under 2 Hours"],
          ["two4", "2–4 Hours"],
          ["fourPlus", "4+ Hours"],
        ]}
      />
      <Filter
        title="Estimated fare"
        group="fares"
        options={[
          ["under5", "₹0–₹5,000"],
          ["five10", "₹5,000–₹10,000"],
          ["tenPlus", "₹10,000+"],
        ]}
      />
      <Filter
        title="Airline"
        group="airlines"
        options={["IndiGo", "Air India", "Akasa", "SpiceJet"].map((x) => [
          x,
          x,
        ])}
      />
      <label className="flight-sort">
        Sort
        <select
          value={filters.sort}
          onChange={(e) => setFilters((x) => ({ ...x, sort: e.target.value }))}
        >
          <option value="CHEAPEST">Cheapest</option>
          <option value="FASTEST">Fastest</option>
          <option value="EARLIEST">Earliest Departure</option>
          <option value="LATEST">Latest Departure</option>
        </select>
      </label>
    </aside>
  );
  function Filter({ title, group, options }) {
    return (
      <fieldset>
        <legend>{title}</legend>
        {options.map(([key, label]) => (
          <label key={key}>
            <input
              type="checkbox"
              checked={filters[group].includes(key)}
              onChange={() => toggle(group, key)}
            />{" "}
            {label}
          </label>
        ))}
      </fieldset>
    );
  }
  return (
    <section className={`flight-search ${compact ? "compact" : ""}`}>
      <form className="flight-search-form" onSubmit={search}>
        <label>
          Origin
          <input
            required
            value={params.origin}
            onChange={(e) => change("origin", e.target.value)}
            placeholder="Mumbai or BOM"
          />
        </label>
        <label>
          Destination
          <input
            required
            value={params.destination}
            onChange={(e) => change("destination", e.target.value)}
            placeholder="Delhi or DEL"
          />
        </label>
        <label>
          Travel date
          <input
            required
            type="date"
            min={today}
            value={params.travelDate}
            onChange={(e) => change("travelDate", e.target.value)}
          />
        </label>
        <label>
          Passengers
          <input
            required
            type="number"
            min="1"
            max="9"
            value={params.passengers}
            onChange={(e) => change("passengers", e.target.value)}
          />
        </label>
        <button type="submit" disabled={loading}>
          {loading ? (
            <LoaderCircle className="flight-spinner" />
          ) : (
            <Search size={18} />
          )}{" "}
          Search flights
        </button>
      </form>
      {error && <p className="flight-error">{error}</p>}
      {message && <p className="flight-note">{message}</p>}
      {results.length > 0 && (
        <>
          <button
            className="flight-mobile-filter"
            onClick={() => setDrawer(true)}
          >
            <SlidersHorizontal size={17} /> Filters & sort
          </button>
          <div className="flight-results-layout">
            {sidebar}
            <div className="flight-result-list">
              <p className="flight-estimate-notice">
                Estimated Fare — not a real ticket price.
              </p>
              {visible.map((flight, index) => (
                <article
                  className="flight-card"
                  key={`${flight.flightNumber}-${index}`}
                >
                  <div>
                    <strong>{flight.airline || "Airline"}</strong>
                    <span>
                      {flight.flightNumber || "Flight number unavailable"}
                    </span>
                  </div>
                  <div className="flight-route">
                    <strong>
                      {flight.origin || params.origin} →{" "}
                      {flight.destination || params.destination}
                    </strong>
                    <span>
                      {time(flight.departureTime)} – {time(flight.arrivalTime)}{" "}
                      · {flight.duration}
                    </span>
                  </div>
                  <div>
                    <span>Estimated Fare</span>
                    <strong>
                      ₹{Number(flight.price || 0).toLocaleString("en-IN")}
                    </strong>
                  </div>
                  <div>
                    <span className="flight-availability">
                      {flight.availability || "CHECK_AVAILABILITY"}
                    </span>
                    <button onClick={() => openChoice(flight)}>
                      Select flight
                    </button>
                  </div>
                </article>
              ))}
              {visible.length === 0 && (
                <p className="flight-empty">
                  No flights match the current filters.
                </p>
              )}
            </div>
          </div>
        </>
      )}
      {modalFlight && (
        <div className="flight-modal-backdrop" role="presentation">
          <section className="flight-modal" role="dialog" aria-modal="true">
            <button className="modal-x" onClick={() => setModalFlight(null)}>
              <X size={20} />
            </button>
            <span className="modal-kicker">
              <Plane size={16} /> {modalFlight.flightNumber}
            </span>
            <h2>Choose how you’d like to continue</h2>
            <button
              className="journey-option"
              onClick={() => continueJourney("COMPLETE_TRIP")}
            >
              <strong>Plan Complete Trip</strong>
              <span>
                Destination Guide · Weather · Hotels · Recommendations · Trip
                Review
              </span>
            </button>
            <button
              className="journey-option"
              onClick={() => continueJourney("FLIGHT_ONLY")}
            >
              <strong>Book Flight Only</strong>
              <span>Skip trip planning and continue directly to payment.</span>
            </button>
            <button
              className="modal-cancel"
              onClick={() => setModalFlight(null)}
            >
              Cancel
            </button>
          </section>
        </div>
      )}
    </section>
  );
}
