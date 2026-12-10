import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api.js';
import BookingTable from '../components/BookingTable.jsx';
import DashboardLayout from '../components/DashboardLayout.jsx';
import { TIMES, METHODS, stars } from '../services.js';

const EMPTY = { serviceType: '', providerId: '', date: '', time: '', address: '', description: '' };

// Local date as yyyy-mm-dd (toISOString would give the UTC date).
const isoDate = (d) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

function validate(f) {
  const e = {};
  if (!f.serviceType) e.serviceType = 'Choose a service';
  if (!f.providerId) e.providerId = 'Choose a provider';
  if (!f.date) e.date = 'Choose a date';
  if (!f.time) e.time = 'Choose a time';
  else if (f.date && new Date(`${f.date}T${f.time}`) <= new Date()) e.date = 'The booking must be in the future';
  if (f.address.trim().length < 5) e.address = 'Address must be 5-200 characters';
  if (f.description.trim().length < 10) e.description = 'Description must be 10-500 characters';
  return e;
}

export default function CustomerBookings() {
  const [bookings, setBookings] = useState([]);
  const [providers, setProviders] = useState([]);
  const [params] = useSearchParams();
  const [form, setForm] = useState({
    ...EMPTY,
    serviceType: params.get('service') || '',
    providerId: params.get('providerId') || '',
  });
  const [panel, setPanel] = useState(null); // { type: 'rate' | 'pay' | 'receipt', booking }
  const [rating, setRating] = useState({ rating: '', comment: '' });
  const [method, setMethod] = useState('GCASH');
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const load = () =>
    Promise.all([api.bookings('CUSTOMER'), api.providers()])
      .then(([b, p]) => {
        setBookings(b);
        setProviders(p);
      })
      .catch((e) => setError(e.message));

  useEffect(() => {
    load();
  }, []);

  const serviceNames = [...new Set(providers.flatMap((p) => p.services))].sort();
  const matching = providers.filter((p) => p.services.includes(form.serviceType));
  const maxDate = new Date();
  maxDate.setDate(maxDate.getDate() + 90);

  const onChange = (e) => {
    const { name, value } = e.target;
    // Changing the service clears the provider, who may not offer it.
    setForm({ ...form, [name]: value, ...(name === 'serviceType' ? { providerId: '' } : {}) });
  };

  const reset = () => {
    setForm(EMPTY);
    setEditingId(null);
    setErrors({});
  };

  const run = async (action, message) => {
    setError('');
    setSuccess('');
    try {
      await action();
      setSuccess(message);
      await load();
      return true;
    } catch (err) {
      setErrors(err.fieldErrors || {});
      setError(err.message);
      await load();
      return false;
    }
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    const v = validate(form);
    setErrors(v);
    if (Object.keys(v).length) return;
    setSaving(true);
    const ok = await run(
      () => (editingId ? api.updateBooking(editingId, form) : api.createBooking(form)),
      editingId ? 'Booking updated.' : 'Booking request sent.'
    );
    if (ok) reset();
    setSaving(false);
  };

  const edit = (b) => {
    const { serviceType, providerId, date, time, address, description } = b;
    setForm({ serviceType, providerId, date, time, address, description });
    setEditingId(b.id);
    setErrors({});
    setError('');
    setSuccess('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const cancel = (b) => {
    if (window.confirm('Cancel this booking?')) {
      if (editingId === b.id) reset();
      run(() => api.cancelBooking(b.id), 'Booking cancelled.');
    }
  };

  const remove = (b) => {
    if (window.confirm('Permanently delete this booking?')) {
      run(() => api.deleteBooking(b.id), 'Booking deleted.');
    }
  };

  const openPanel = (type, booking) => {
    setPanel({ type, booking });
    setRating({ rating: '', comment: '' });
    setError('');
    setSuccess('');
  };

  const submitRating = async (e) => {
    e.preventDefault();
    if (!rating.rating) return setError('Choose a rating from 1 to 5');
    const ok = await run(
      () => api.reviewBooking(panel.booking.id, { rating: Number(rating.rating), comment: rating.comment }),
      'Thank you! Your review was saved.'
    );
    if (ok) setPanel(null);
  };

  const submitPayment = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const paid = await api.payBooking(panel.booking.id, { method });
      setSuccess('Payment recorded.');
      setPanel({ type: 'receipt', booking: paid });
    } catch (err) {
      setError(err.message);
    }
    await load();
  };

  const fieldError = (name) => errors[name] && <span className="field-error">{errors[name]}</span>;

  return (
    <DashboardLayout title="My Bookings">
      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      <form className="card" onSubmit={onSubmit} noValidate>
        <h2>{editingId ? 'Edit booking' : 'Book a service'}</h2>
        <div className="form-grid">
          <label>
            Service
            <select name="serviceType" value={form.serviceType} onChange={onChange}>
              <option value="">Select…</option>
              {serviceNames.map((name) => (
                <option key={name} value={name}>{name}</option>
              ))}
            </select>
            {fieldError('serviceType')}
          </label>
          <label>
            Provider
            <select name="providerId" value={form.providerId} onChange={onChange} disabled={!form.serviceType}>
              <option value="">Select…</option>
              {matching.map((p) => (
                <option key={p.id} value={p.id}>{p.fullName} (₱{p.rate})</option>
              ))}
            </select>
            {form.serviceType && matching.length === 0 && (
              <span className="muted small">No verified provider offers this service yet.</span>
            )}
            {fieldError('providerId')}
          </label>
          <label>
            Date
            <input type="date" name="date" value={form.date} onChange={onChange} min={isoDate(new Date())} max={isoDate(maxDate)} />
            {fieldError('date')}
          </label>
          <label>
            Time
            <select name="time" value={form.time} onChange={onChange}>
              <option value="">Select…</option>
              {TIMES.map((t) => (
                <option key={t} value={t}>{t}</option>
              ))}
            </select>
            {fieldError('time')}
          </label>
        </div>
        <label>
          Address
          <input type="text" name="address" value={form.address} onChange={onChange} maxLength={200} />
          {fieldError('address')}
        </label>
        <label>
          Describe the problem
          <textarea name="description" rows={3} value={form.description} onChange={onChange} maxLength={500} />
          {fieldError('description')}
        </label>
        <button className="btn" disabled={saving}>
          {saving ? 'Saving…' : editingId ? 'Save changes' : 'Request booking'}
        </button>
        {editingId && (
          <button type="button" className="btn secondary" onClick={reset}>
            Stop editing
          </button>
        )}
      </form>

      {panel && (
        <div className="card receipt">
          {panel.type === 'rate' && (
            <form onSubmit={submitRating} noValidate>
              <h2>Rate {panel.booking.providerName}</h2>
              <label>
                Rating
                <select value={rating.rating} onChange={(e) => setRating({ ...rating, rating: e.target.value })}>
                  <option value="">Select…</option>
                  {[5, 4, 3, 2, 1].map((n) => (
                    <option key={n} value={n}>{stars(n)} ({n})</option>
                  ))}
                </select>
              </label>
              <label>
                Comment (optional)
                <textarea rows={3} maxLength={300} value={rating.comment} onChange={(e) => setRating({ ...rating, comment: e.target.value })} />
              </label>
              <button className="btn">Submit review</button>
              <button type="button" className="btn secondary" onClick={() => setPanel(null)}>Close</button>
            </form>
          )}
          {panel.type === 'pay' && (
            <form onSubmit={submitPayment}>
              <h2>Pay ₱{panel.booking.price}</h2>
              <p className="muted">
                {panel.booking.serviceType} by {panel.booking.providerName}. This is a demo payment: no real money is charged.
              </p>
              <label>
                Payment method
                <select value={method} onChange={(e) => setMethod(e.target.value)}>
                  {Object.entries(METHODS).map(([key, name]) => (
                    <option key={key} value={key}>{name}</option>
                  ))}
                </select>
              </label>
              <button className="btn">Pay now</button>
              <button type="button" className="btn secondary" onClick={() => setPanel(null)}>Close</button>
            </form>
          )}
          {panel.type === 'receipt' && (
            <div>
              <h2>Receipt {panel.booking.receiptNo}</h2>
              <p>Paid on {panel.booking.paidAt?.replace('T', ' ')}</p>
              <p>
                {panel.booking.serviceType} on {panel.booking.date} {panel.booking.time}<br />
                Customer: {panel.booking.customerName}<br />
                Provider: {panel.booking.providerName}<br />
                Method: {METHODS[panel.booking.paymentMethod]}<br />
                <strong>Amount paid: ₱{panel.booking.price}</strong>
              </p>
              <button className="btn" onClick={() => window.print()}>Print</button>
              <button type="button" className="btn secondary" onClick={() => setPanel(null)}>Close</button>
            </div>
          )}
        </div>
      )}

      <div className="card">
        <h2>Your bookings</h2>
        <BookingTable
          bookings={bookings}
          who={['provider']}
          actions={(b) => (
            <>
              {b.status === 'PENDING' && <button className="btn small" onClick={() => edit(b)}>Edit</button>}
              {(b.status === 'PENDING' || b.status === 'ACCEPTED') && (
                <button className="btn small secondary" onClick={() => cancel(b)}>Cancel</button>
              )}
              {b.status === 'COMPLETED' && !b.receiptNo && <button className="btn small" onClick={() => openPanel('pay', b)}>Pay</button>}
              {b.receiptNo && <button className="btn small secondary" onClick={() => openPanel('receipt', b)}>Receipt</button>}
              {b.status === 'COMPLETED' && !b.rating && <button className="btn small secondary" onClick={() => openPanel('rate', b)}>Rate</button>}
              {(b.status === 'CANCELLED' || b.status === 'DECLINED') && (
                <button className="btn small secondary" onClick={() => remove(b)}>Delete</button>
              )}
            </>
          )}
        />
      </div>
    </DashboardLayout>
  );
}
