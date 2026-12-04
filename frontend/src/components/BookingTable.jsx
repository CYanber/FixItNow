import { SERVICES } from '../services.js';

/** Shared list of bookings. `who` picks which people to show; `actions` renders the row buttons. */
export default function BookingTable({ bookings, who, actions }) {
  if (bookings.length === 0) return <p className="muted">No bookings yet.</p>;

  const person = (name, phone) => (
    <>
      {name}
      {phone && <div className="muted small">{phone}</div>}
    </>
  );

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Date and time</th>
            <th>Service</th>
            {who.includes('customer') && <th>Customer</th>}
            {who.includes('provider') && <th>Provider</th>}
            <th>Address and problem</th>
            <th>Status</th>
            {actions && <th></th>}
          </tr>
        </thead>
        <tbody>
          {bookings.map((b) => (
            <tr key={b.id}>
              <td>
                {b.date} {b.time}
              </td>
              <td>{SERVICES[b.serviceType]}</td>
              {who.includes('customer') && <td>{person(b.customerName, b.customerPhone)}</td>}
              {who.includes('provider') && <td>{person(b.providerName, b.providerPhone)}</td>}
              <td>
                {b.address}
                <div className="muted small">{b.description}</div>
              </td>
              <td>
                <span className={`badge status-${b.status.toLowerCase()}`}>{b.status}</span>
              </td>
              {actions && <td className="actions">{actions(b)}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
