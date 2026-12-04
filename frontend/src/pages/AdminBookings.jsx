import { useEffect, useState } from 'react';
import { api } from '../api.js';
import BookingTable from '../components/BookingTable.jsx';
import DashboardLayout from '../components/DashboardLayout.jsx';

export default function AdminBookings() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    api.bookings('ADMIN').then(setBookings).catch((e) => setError(e.message));
  }, []);

  return (
    <DashboardLayout title="Bookings Overview">
      {error && <div className="alert error">{error}</div>}
      <div className="card">
        <BookingTable bookings={bookings} who={['customer', 'provider']} />
      </div>
    </DashboardLayout>
  );
}
