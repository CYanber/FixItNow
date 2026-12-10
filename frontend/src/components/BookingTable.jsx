import { METHODS, stars } from '../services.js';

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
            <th>Price</th>
            <th>Status</th>
            <th>Review</th>
            {actions && <th></th>}
          </tr>
        </thead>
        <tbody>
          {bookings.map((b) => (
            <tr key={b.id}>
              <td>
                {b.date} {b.time}
              </td>
              <td>{b.serviceType}</td>
              {who.includes('customer') && <td>{person(b.customerName, b.customerPhone)}</td>}
              {who.includes('provider') && <td>{person(b.providerName, b.providerPhone)}</td>}
              <td>
                {b.address}
                <div className="muted small">{b.description}</div>
              </td>
              <td>
                ₱{b.price}
                {b.receiptNo ? (
                  <div className="muted small">Paid · {METHODS[b.paymentMethod] || b.paymentMethod}</div>
                ) : b.status === 'COMPLETED' ? (
                  <div className="muted small">Unpaid</div>
                ) : null}
              </td>
              <td>
                <span className={`badge status-${b.status.toLowerCase()}`}>{b.status}</span>
              </td>
              <td>
                {b.rating ? (
                  <>
                    {stars(b.rating)}
                    {b.review && <div className="muted small">{b.review}</div>}
                  </>
                ) : (
                  <span className="muted small">–</span>
                )}
              </td>
              {actions && <td className="actions">{actions(b)}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
