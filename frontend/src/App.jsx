import 'bootstrap/dist/css/bootstrap.min.css'
import './styles.css'

import {
  BrowserRouter as Router,
  Routes,
  Route,
  useLocation
} from 'react-router-dom'

import { AuthProvider } from './context/AuthContext.jsx'
import { BookingProvider } from './context/BookingContext.jsx'
import Navbar from './components/common/Navbar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import BookingAuthGuard from './components/BookingAuthGuard.jsx'

import Home from './pages/home.jsx'
import FlightPage from './pages/flights.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import ForgotPassword from './pages/ForgotPassword.jsx'
import Dashboard from './pages/Dashboard.jsx'
import ProfilePage from './pages/ProfilePage.jsx'
import HotelsPage from './pages/hotel.jsx'
import TravelPackages from './pages/packages.jsx'
import TrainsPage from './pages/trains.jsx'
import BusesPage from './pages/buses.jsx'
import CabsPage from './pages/cabs.jsx'
import ActivitiesPage from './pages/activities.jsx'
import MyTripsPage from './pages/myTrips.jsx'
import TripDetails from './pages/TripDetails.jsx'
import TripEditor from './pages/TripEditor.jsx'
import BudgetPage from './pages/budget.jsx'
import RecommendationsPage from './pages/recommendations.jsx'
import AlertsPage from './pages/alerts.jsx'
import AdminDashboard from './pages/AdminDashboard.jsx'
import AdminUsers from './pages/AdminUsers.jsx'
import AdminTrips from './pages/AdminTrips.jsx'
import AdminBookings from './pages/AdminBookings.jsx'
import AdminReports from './pages/AdminReports.jsx'
import AdminSettings from './pages/AdminSettings.jsx'
import AdminPayments from './pages/AdminPayments.jsx'
import CreateTripWizard from './pages/dashboard/CreateTripWizard.jsx'
import TransportSelection from './pages/dashboard/TransportSelection.jsx'
import TransportBooking from './pages/dashboard/TransportBooking.jsx'
import FlightBooking from './pages/dashboard/FlightBooking.jsx'
import DestinationDetails from './pages/dashboard/DestinationDetails.jsx'
import ReviewBooking from './pages/dashboard/ReviewBooking.jsx'
import Payment from './pages/dashboard/Payment.jsx'
import PaymentSuccess from './pages/PaymentSuccess.jsx'
import PaymentFailed from './pages/PaymentFailed.jsx'
import PaymentCancelled from './pages/PaymentCancelled.jsx'
import PaymentHistory from './pages/PaymentHistory.jsx'

const authRoutes = ['/login', '/register', '/forgot-password']

function PageShell({ children }) {
  return (
    <div
      className="container-fluid"
      style={{
        paddingTop: '86px',
        paddingLeft: 0,
        paddingRight: 0
      }}
    >
      {children}
    </div>
  )
}

function AppContent() {
  const location = useLocation()

  const isAuthRoute = authRoutes.includes(location.pathname)

  const isDashboardRoute = location.pathname.startsWith('/dashboard') || location.pathname.startsWith('/profile') || location.pathname.startsWith('/admin')

  const hideNavbar = isAuthRoute || isDashboardRoute

  return (
    <>
      {!hideNavbar && <Navbar />}

      <BookingAuthGuard>
      <Routes>
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        {/* Dashboard should not use PageShell because it has its own sidebar/layout */}
        <Route
          path="/profile"
          element={
            <ProtectedRoute allowedRoles={['USER']}>
              <ProfilePage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute allowedRoles={['USER']}>
              <Dashboard />
            </ProtectedRoute>
          }
        />
        <Route path="/dashboard/create-trip" element={<ProtectedRoute allowedRoles={['USER']}><CreateTripWizard /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/transport" element={<ProtectedRoute allowedRoles={['USER']}><TransportSelection /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/flight" element={<ProtectedRoute allowedRoles={['USER']}><FlightBooking /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/train" element={<ProtectedRoute allowedRoles={['USER']}><TransportBooking type="TRAIN" /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/details" element={<ProtectedRoute allowedRoles={['USER']}><DestinationDetails /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/review" element={<ProtectedRoute allowedRoles={['USER']}><ReviewBooking /></ProtectedRoute>} />
        <Route path="/dashboard/create-trip/payment" element={<ProtectedRoute allowedRoles={['USER']}><Payment /></ProtectedRoute>} />
        <Route path="/payment/success" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><PaymentSuccess /></PageShell></ProtectedRoute>} />
        <Route path="/payment/failed" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><PaymentFailed /></PageShell></ProtectedRoute>} />
        <Route path="/payment/cancelled" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><PaymentCancelled /></PageShell></ProtectedRoute>} />
        <Route path="/payments" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><PaymentHistory /></PageShell></ProtectedRoute>} />

        <Route path="/" element={<PageShell><Home /></PageShell>} />
        <Route path="/flights" element={<PageShell><FlightPage /></PageShell>} />
        <Route path="/hotels" element={<PageShell><HotelsPage /></PageShell>} />
        <Route path="/trains" element={<PageShell><TrainsPage /></PageShell>} />
        <Route path="/packages" element={<PageShell><TravelPackages /></PageShell>} />
        <Route path="/buses" element={<PageShell><BusesPage /></PageShell>} />
        <Route path="/cabs" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><CabsPage /></PageShell></ProtectedRoute>} />
        <Route path="/activities" element={<PageShell><ActivitiesPage /></PageShell>} />
        <Route path="/my-trips" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><MyTripsPage /></PageShell></ProtectedRoute>} />
        <Route path="/trips" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><MyTripsPage /></PageShell></ProtectedRoute>} />
        <Route path="/my-trips/:id" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><TripDetails /></PageShell></ProtectedRoute>} />
        <Route path="/trips/:id/view" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><TripDetails /></PageShell></ProtectedRoute>} />
        <Route path="/trips/:id/edit" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><TripEditor /></PageShell></ProtectedRoute>} />
        <Route path="/trips/:id/duplicate" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><TripEditor /></PageShell></ProtectedRoute>} />
        <Route path="/trips/:id" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><TripDetails /></PageShell></ProtectedRoute>} />
        <Route path="/create-trip" element={<ProtectedRoute allowedRoles={['USER']}><CreateTripWizard /></ProtectedRoute>} />
        <Route path="/admin" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/dashboard" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/users" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminUsers /></ProtectedRoute>} />
        <Route path="/admin/trips" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminTrips /></ProtectedRoute>} />
        <Route path="/admin/bookings" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminBookings /></ProtectedRoute>} />
        <Route path="/admin/reports" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminReports /></ProtectedRoute>} />
        <Route path="/admin/settings" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminSettings /></ProtectedRoute>} />
        <Route path="/admin/payments" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminPayments /></ProtectedRoute>} />
        <Route path="/budget" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><BudgetPage /></PageShell></ProtectedRoute>} />
        <Route path="/recommendations" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><RecommendationsPage /></PageShell></ProtectedRoute>} />
        <Route path="/alerts" element={<ProtectedRoute allowedRoles={['USER']}><PageShell><AlertsPage /></PageShell></ProtectedRoute>} />

        <Route path="*" element={<PageShell><NotFoundPage /></PageShell>} />
      </Routes>
      </BookingAuthGuard>
    </>
  )
}

function App() {
  return (
    <AuthProvider>
      <BookingProvider>
        <Router><AppContent /></Router>
      </BookingProvider>
    </AuthProvider>
  )
}

function NotFoundPage() {
  return (
    <div
      className="d-flex flex-column align-items-center justify-content-center vh-100"
      style={{
        background: 'linear-gradient(135deg, #fee2e2 0%, #fecaca 100%)',
        paddingBottom: '100px'
      }}
    >
      <h1
        style={{
          fontSize: '5rem',
          color: '#dc2626',
          marginBottom: '1rem',
          fontWeight: 'bold'
        }}
      >
        404
      </h1>

      <h2
        style={{
          fontSize: '2rem',
          color: '#1e3a8a',
          marginBottom: '1rem'
        }}
      >
        Page Not Found
      </h2>

      <p
        style={{
          fontSize: '1.2rem',
          color: '#666'
        }}
      >
        Sorry, the page you're looking for doesn&apos;t exist.
      </p>
    </div>
  )
}

export default App
