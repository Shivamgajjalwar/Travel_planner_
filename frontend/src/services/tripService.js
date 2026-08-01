// The service deliberately delegates to the existing API module so request paths,
// JWT handling, and response unwrapping remain unchanged.
export {
  createTrip,
  deleteTrip,
  getMyTrips,
  getTrip,
  getTripPlanningDetails,
  searchDestinations,
  updateTrip,
} from '../api/trips.js';
