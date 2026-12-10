import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import DashboardLayout from '../components/DashboardLayout.jsx';
import { stars } from '../services.js';

export default function FindProviders() {
  const navigate = useNavigate();
  const [filters, setFilters] = useState({ service: '', minRating: '', maxPrice: '' });
  const [providers, setProviders] = useState(null);
  const [serviceNames, setServiceNames] = useState([]);
  const [error, setError] = useState('');
  const [priceError, setPriceError] = useState('');

  const onChange = (e) => setFilters({ ...filters, [e.target.name]: e.target.value });

  useEffect(() => {
    api.services().then(setServiceNames).catch((e) => setError(e.message));
  }, []);

  useEffect(() => {
    if (filters.maxPrice !== '' && !(Number(filters.maxPrice) >= 1)) {
      setPriceError('Enter a price of 1 or more');
      return;
    }
    setPriceError('');
    setError('');
    api.providers(filters).then(setProviders).catch((e) => setError(e.message));
  }, [filters]);

  const book = (p) => {
    const service = filters.service || p.services[0];
    navigate(`/customer/bookings?service=${service}&providerId=${p.id}`);
  };

  return (
    <DashboardLayout title="Find Providers">
      {error && <div className="alert error">{error}</div>}
      <div className="card">
        <div className="form-grid">
          <label>
            Service
            <select name="service" value={filters.service} onChange={onChange}>
              <option value="">Any</option>
              {serviceNames.map((name) => (
                <option key={name} value={name}>{name}</option>
              ))}
            </select>
          </label>
          <label>
            Minimum rating
            <select name="minRating" value={filters.minRating} onChange={onChange}>
              <option value="">Any</option>
              <option value="3">3 stars and up</option>
              <option value="4">4 stars and up</option>
              <option value="4.5">4.5 stars and up</option>
            </select>
          </label>
          <label>
            Maximum price (₱)
            <input type="number" name="maxPrice" min="1" value={filters.maxPrice} onChange={onChange} />
            {priceError && <span className="field-error">{priceError}</span>}
          </label>
        </div>
      </div>

      <div className="card">
        <h2>Providers</h2>
        {providers && providers.length === 0 && <p className="muted">No provider matches these filters.</p>}
        {providers && providers.length > 0 && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Provider</th><th>Services</th><th>Rate per visit</th><th>Rating</th><th></th></tr>
              </thead>
              <tbody>
                {providers.map((p) => (
                  <tr key={p.id}>
                    <td>{p.fullName}</td>
                    <td>{p.services.join(', ')}</td>
                    <td>₱{p.rate}</td>
                    <td>
                      {p.averageRating == null ? (
                        <span className="muted small">No reviews yet</span>
                      ) : (
                        <>
                          {stars(Math.round(p.averageRating))} {p.averageRating}
                          <div className="muted small">{p.reviewCount} review{p.reviewCount === 1 ? '' : 's'}</div>
                        </>
                      )}
                    </td>
                    <td className="actions"><button className="btn small" onClick={() => book(p)}>Book</button></td>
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
