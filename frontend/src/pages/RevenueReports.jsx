import { useEffect, useState } from 'react';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';

function Lines({ title, label, lines, name }) {
  return (
    <div className="card">
      <h2>{title}</h2>
      {lines.length === 0 ? (
        <p className="muted">No payments yet.</p>
      ) : (
        <table>
          <thead>
            <tr><th>{label}</th><th>Paid jobs</th><th>Amount</th></tr>
          </thead>
          <tbody>
            {lines.map((l) => (
              <tr key={l.label}>
                <td>{name(l.label)}</td>
                <td>{l.count}</td>
                <td>₱{l.amount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default function RevenueReports() {
  const [report, setReport] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.revenue().then(setReport).catch((e) => setError(e.message));
  }, []);

  return (
    <DashboardLayout title="Revenue Reports">
      {error && <div className="alert error">{error}</div>}
      {report && (
        <>
          <div className="stats">
            <div className="stat"><div className="stat-num">₱{report.totalRevenue}</div>Total payments received</div>
            <div className="stat"><div className="stat-num">{report.paidCount}</div>Paid jobs</div>
            <div className="stat"><div className="stat-num">₱{report.awaitingAmount}</div>Awaiting payment ({report.awaitingCount})</div>
          </div>
          <Lines title="By service" label="Service" lines={report.byService} name={(k) => k} />
          <Lines title="By provider" label="Provider" lines={report.byProvider} name={(k) => k} />
          <p className="muted small">Revenue is the total of customer payments recorded. Payments are demo payments.</p>
        </>
      )}
    </DashboardLayout>
  );
}
