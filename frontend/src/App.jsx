import { Routes, Route, Link } from 'react-router-dom';
import ProtectedRoute, { HomeRedirect } from './ProtectedRoute.jsx';
import { useAuth, dashboardPath } from './AuthContext.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import CustomerDashboard from './pages/CustomerDashboard.jsx';
import ProviderDashboard from './pages/ProviderDashboard.jsx';
import AdminDashboard from './pages/AdminDashboard.jsx';
import Profile from './pages/Profile.jsx';
import CustomerBookings from './pages/CustomerBookings.jsx';
import FindProviders from './pages/FindProviders.jsx';
import Earnings from './pages/Earnings.jsx';
import RevenueReports from './pages/RevenueReports.jsx';
import ProviderBookings from './pages/ProviderBookings.jsx';
import AdminBookings from './pages/AdminBookings.jsx';

function Unauthorized() {
  const { user } = useAuth();
  return (
    <div className="center-screen">
      <div className="card narrow">
        <h2>Access denied</h2>
        <p>You do not have permission to view that page.</p>
        <Link className="btn" to={user ? dashboardPath(user.role) : '/login'}>
          Go to my dashboard
        </Link>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/unauthorized" element={<Unauthorized />} />

      <Route
        path="/customer"
        element={
          <ProtectedRoute roles={['CUSTOMER']}>
            <CustomerDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/provider"
        element={
          <ProtectedRoute roles={['PROVIDER']}>
            <ProviderDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin"
        element={
          <ProtectedRoute roles={['ADMIN']}>
            <AdminDashboard />
          </ProtectedRoute>
        }
      />

      <Route path="/profile" element={<ProtectedRoute><Profile /></ProtectedRoute>} />
      <Route path="/provider/earnings" element={<ProtectedRoute roles={['PROVIDER']}><Earnings /></ProtectedRoute>} />
      <Route path="/admin/revenue" element={<ProtectedRoute roles={['ADMIN']}><RevenueReports /></ProtectedRoute>} />
      <Route path="/customer/providers" element={<ProtectedRoute roles={['CUSTOMER']}><FindProviders /></ProtectedRoute>} />
      <Route path="/customer/bookings" element={<ProtectedRoute roles={['CUSTOMER']}><CustomerBookings /></ProtectedRoute>} />
      <Route path="/provider/bookings" element={<ProtectedRoute roles={['PROVIDER']}><ProviderBookings /></ProtectedRoute>} />
      <Route path="/admin/bookings" element={<ProtectedRoute roles={['ADMIN']}><AdminBookings /></ProtectedRoute>} />

      <Route path="*" element={<HomeRedirect />} />
    </Routes>
  );
}
