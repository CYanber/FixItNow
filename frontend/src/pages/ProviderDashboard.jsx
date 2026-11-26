import { useEffect, useState } from 'react';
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
        </>
      )}
    </DashboardLayout>
  );
}
