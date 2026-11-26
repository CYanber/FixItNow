import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

// Navigation menus per role (SRS: customer, provider, admin).
// Items without `active` are features for later increments and are shown disabled.
const MENUS = {
  CUSTOMER: [
    { label: 'Dashboard', active: true },
    { label: 'Find Providers' },
    { label: 'My Bookings' },
    { label: 'My Reviews' },
  ],
  PROVIDER: [
    { label: 'Dashboard', active: true },
    { label: 'My Services' },
    { label: 'Booking Requests' },
    { label: 'Earnings' },
  ],
  ADMIN: [
    { label: 'Dashboard', active: true },
    { label: 'Users & Verification', active: true },
    { label: 'Bookings Overview' },
    { label: 'Revenue Reports' },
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
          {MENUS[user.role].map((item) => (
            <div
              key={item.label}
              className={`nav-item ${item.active ? 'active' : 'disabled'}`}
              title={item.active ? '' : 'Coming in a later increment'}
            >
              {item.label}
            </div>
          ))}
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
