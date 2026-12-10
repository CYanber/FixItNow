import { useEffect, useState } from 'react';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';
import { METHODS } from '../services.js';

export default function Earnings() {
  const [summary, setSummary] = useState(null);
  const [paid, setPaid] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([api.earnings(), api.bookings('PROVIDER')])
      .then(([s, b]) => {
        setSummary(s);
        setPaid(b.filter((x) => x.receiptNo));
      })
      .catch((e) => setError(e.message));
  }, []);

  return (
    <DashboardLayout title="My Earnings">
      {error && <div className="alert error">{error}</div>}
      {summary && (
        <div className="stats">
          <div className="stat"><div className="stat-num">₱{summary.totalEarned}</div>Total earned</div>
          <div className="stat"><div className="stat-num">{summary.paidCount}</div>Paid jobs</div>
          <div className="stat"><div className="stat-num">₱{summary.awaitingAmount}</div>Awaiting payment ({summary.awaitingCount})</div>
        </div>
      )}
      <div className="card">
        <h2>Paid jobs</h2>
        {paid.length === 0 ? (
          <p className="muted">No paid jobs yet. A job is paid after you complete it and the customer pays.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Paid on</th><th>Receipt</th><th>Customer</th><th>Service</th><th>Method</th><th>Amount</th></tr>
              </thead>
              <tbody>
                {paid.map((b) => (
                  <tr key={b.id}>
                    <td>{b.paidAt?.replace('T', ' ')}</td>
                    <td>{b.receiptNo}</td>
                    <td>{b.customerName}</td>
                    <td>{b.serviceType}</td>
                    <td>{METHODS[b.paymentMethod] || b.paymentMethod}</td>
                    <td>₱{b.price}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
