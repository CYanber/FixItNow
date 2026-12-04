import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';

export default function CustomerDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.dashboard('CUSTOMER').then(setData).catch((e) => setError(e.message));
  }, []);

  return (
    <DashboardLayout title="Customer Dashboard">
      {error && <div className="alert error">{error}</div>}
      {data && (
        <>
          <div className="card">
            <h2>{data.greeting}</h2>
            <p className="muted">Signed in as {data.user.email}</p>
          </div>
          <p>
            <Link className="btn" to="/customer/bookings">Book a service</Link>
          </p>
          <div className="stats">
            <div className="stat">
              <div className="stat-num">{data.verifiedProviders}</div>
              <div>Verified providers on the platform</div>
            </div>
            <div className="stat">
              <div className="stat-num">{data.activeBookings}</div>
              <div>Your active bookings</div>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
