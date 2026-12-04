import { useEffect, useState } from 'react';
import { api } from '../api.js';
import BookingTable from '../components/BookingTable.jsx';
import DashboardLayout from '../components/DashboardLayout.jsx';

const DONE = { accept: 'Booking accepted.', decline: 'Booking declined.', complete: 'Booking marked as completed.' };

export default function ProviderBookings() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const load = () => api.bookings('PROVIDER').then(setBookings).catch((e) => setError(e.message));

  useEffect(() => {
    load();
  }, []);

  const respond = async (id, action) => {
    setError('');
    setSuccess('');
    try {
      await api.respondBooking(id, action);
      setSuccess(DONE[action]);
    } catch (e) {
      setError(e.message);
    }
    await load();
  };

  return (
    <DashboardLayout title="Booking Requests">
      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}
      <div className="card">
        <BookingTable
          bookings={bookings}
          who={['customer']}
          actions={(b) => (
            <>
              {b.status === 'PENDING' && (
                <>
                  <button className="btn small" onClick={() => respond(b.id, 'accept')}>Accept</button>
                  <button className="btn small secondary" onClick={() => respond(b.id, 'decline')}>Decline</button>
                </>
              )}
              {b.status === 'ACCEPTED' && (
                <button className="btn small" onClick={() => respond(b.id, 'complete')}>Mark completed</button>
              )}
            </>
          )}
        />
      </div>
    </DashboardLayout>
  );
}
