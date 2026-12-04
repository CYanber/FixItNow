import { useEffect, useState } from 'react';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');

  const load = () =>
    Promise.all([api.dashboard('ADMIN'), api.adminUsers()])
      .then(([s, u]) => {
        setStats(s);
        setUsers(u);
      })
      .catch((e) => setError(e.message));

  useEffect(() => {
    load();
  }, []);

  const verify = async (id) => {
    try {
      await api.verifyProvider(id);
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <DashboardLayout title="Admin Dashboard">
      {error && <div className="alert error">{error}</div>}
      {stats && (
        <div className="stats">
          <div className="stat"><div className="stat-num">{stats.totalUsers}</div>Total users</div>
          <div className="stat"><div className="stat-num">{stats.customers}</div>Customers</div>
          <div className="stat"><div className="stat-num">{stats.providers}</div>Providers</div>
          <div className="stat"><div className="stat-num">{stats.pendingProviders}</div>Pending verification</div>
          <div className="stat"><div className="stat-num">{stats.totalBookings}</div>Bookings</div>
        </div>
      )}

      <div className="card">
        <h2>Users</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.fullName}</td>
                  <td>{u.email}</td>
                  <td><span className={`badge role-${u.role.toLowerCase()}`}>{u.role}</span></td>
                  <td>{u.role === 'PROVIDER' ? (u.verified ? 'Verified' : 'Pending') : 'Active'}</td>
                  <td>
                    {u.role === 'PROVIDER' && !u.verified && (
                      <button className="btn small" onClick={() => verify(u.id)}>
                        Verify
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </DashboardLayout>
  );
}
