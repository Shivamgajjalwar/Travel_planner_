import { Bell, CalendarDays, CreditCard, MapPinned, PlaneTakeoff, Plus, Route, Sparkles, TrainFront, UserRound, WalletCards } from 'lucide-react';
import SidebarNavItem from './SidebarNavItem.jsx';

export const dashboardNavigation = [
  { label: 'Overview', icon: Route, path: '/dashboard' },
  { label: 'My Trips', icon: CalendarDays, path: '/trips' },
  { label: 'Create Trip', icon: Plus, path: '/dashboard/create-trip' },
  { label: 'Flights', icon: PlaneTakeoff, path: '/flights' },
  { label: 'Trains', icon: TrainFront, path: '/trains' },
  { label: 'Buses', icon: Route, path: '/buses' },
  { label: 'Cabs', icon: MapPinned, path: '/cabs' },
  { label: 'Profile', icon: UserRound, path: '/profile' },
  { label: 'Budget', icon: WalletCards, path: '/budget' },
  { label: 'Payments', icon: CreditCard, path: '/payments' },
  { label: 'Recommendations', icon: Sparkles, path: '/recommendations' },
  { label: 'Alerts', icon: Bell, path: '/alerts' },
];

export default function DashboardSidebar({ tripCount }) {
  return <aside className="app-sidebar">
    <div className="sidebar-head">
      <div className="brand-symbol"><MapPinned size={24} /></div>
      <div><strong>Travel Planner</strong><span>Smart itinerary suite</span></div>
    </div>
    <nav className="sidebar-nav" aria-label="Dashboard navigation">
      {dashboardNavigation.map((item) => <SidebarNavItem key={item.path} {...item} />)}
    </nav>
    <div className="sidebar-upgrade"><span>Trip readiness</span><strong>{tripCount}</strong><p>You currently have {tripCount} trip plan{tripCount === 1 ? '' : 's'} saved in your account.</p></div>
  </aside>;
}
