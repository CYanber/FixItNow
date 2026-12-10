import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

// Navigation menus per role. Items without `to` are later increments and are shown disabled.
const MENUS = {
  CUSTOMER: [
    { label: 'Dashboard', to: '/customer' },
    { label: 'Find Providers', to: '/customer/providers' },
    { label: 'My Bookings', to: '/customer/bookings' },
    { label: 'My Profile', to: '/profile' },
  ],
  PROVIDER: [
    { label: 'Dashboard', to: '/provider' },
    { label: 'Booking Requests', to: '/provider/bookings' },
    { label: 'My Profile', to: '/profile' },
    { label: 'Earnings', to: '/provider/earnings' },
  ],
  ADMIN: [
    { label: 'Dashboard & Users', to: '/admin' },
    { label: 'Bookings Overview', to: '/admin/bookings' },
    { label: 'My Profile', to: '/profile' },
    { label: 'Revenue Reports', to: '/admin/revenue' },
  ],
};

export default function DashboardLayout({ title, children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">FixItNow</div>
        <nav>
          {MENUS[user.role].map((item) =>
            item.to ? (
              <NavLink key={item.label} to={item.to} end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                {item.label}
              </NavLink>
            ) : (
              <div key={item.label} className="nav-item disabled" title="Coming in a later increment">
                {item.label}
              </div>
            )
          )}
        </nav>
      </aside>
      <div className="main">
        <header className="topbar">
          <h1>{title}</h1>
          <div className="user-box">
            <span>
              {user.fullName} <span className={`badge role-${user.role.toLowerCase()}`}>{user.role}</span>
            </span>
            <button className="btn secondary" onClick={handleLogout}>
              Log out
            </button>
          </div>
        </header>
        <main className="content">{children}</main>
      </div>
    </div>
  );
}
