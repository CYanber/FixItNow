import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';

export default function ProviderDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.dashboard('PROVIDER').then(setData).catch((e) => setError(e.message));
  }, []);

  return (
    <DashboardLayout title="Provider Dashboard">
      {error && <div className="alert error">{error}</div>}
      {data && (
        <>
          <div className="card">
            <h2>{data.greeting}</h2>
            <p className="muted">Signed in as {data.user.email}</p>
          </div>
          <div className={`alert ${data.verified ? 'success' : 'warn'}`}>
            {data.verified
              ? 'Your account is verified. You can appear in customer searches.'
              : 'Your account is pending admin verification. You will appear in searches once verified.'}
          </div>
          <div className="stats">
            <div className="stat">
              <div className="stat-num">{data.pendingRequests}</div>
              <div>Requests waiting for you</div>
            </div>
          </div>
          <p>
            <Link className="btn" to="/provider/bookings">View booking requests</Link>
          </p>
          {(data.user.services.length === 0 || !data.user.rate) && (
            <div className="alert warn">
              Customers cannot book you yet. <Link to="/profile">Choose your services and set your rate</Link>.
            </div>
          )}
        </>
      )}
    </DashboardLayout>
  );
}
