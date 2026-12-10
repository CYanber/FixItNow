import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import DashboardLayout from '../components/DashboardLayout.jsx';
import { SUGGESTED_SERVICES, normalizeService, validService } from '../services.js';

export default function Profile() {
  const { user, setUser } = useAuth();
  const [form, setForm] = useState(null);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);
  const [newService, setNewService] = useState('');
  const [serviceError, setServiceError] = useState('');

  useEffect(() => {
    api
      .profile()
      .then((p) => setForm({ fullName: p.fullName, phone: p.phone || '', services: p.services || [], rate: p.rate || '' }))
      .catch((e) => setError(e.message));
  }, []);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const addService = (raw) => {
    const name = normalizeService(raw);
    setServiceError('');
    if (!validService(name)) return setServiceError("Service name must be 2-30 letters (spaces, & ' - allowed)");
    if (form.services.includes(name)) return setServiceError('You already offer this service');
    if (form.services.length >= 10) return setServiceError('You can offer at most 10 services');
    setForm({ ...form, services: [...form.services, name] });
    setNewService('');
  };

  const removeService = (name) => setForm({ ...form, services: form.services.filter((s) => s !== name) });

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    const v = {};
    if (!form.fullName.trim()) v.fullName = 'Full name is required';
    if (form.phone && !/^[0-9+()\-\s]{7,20}$/.test(form.phone)) v.phone = 'Enter a valid phone number';
    if (user.role === 'PROVIDER' && form.services.length === 0) v.services = 'Select at least one service you offer';
    if (user.role === 'PROVIDER' && !(Number(form.rate) >= 1 && Number(form.rate) <= 100000)) v.rate = 'Enter your rate per visit (1 to 100000)';
    setErrors(v);
    if (Object.keys(v).length) return;

    setSaving(true);
    try {
      setUser(await api.updateProfile({ ...form, rate: form.rate === '' ? null : Number(form.rate) }));
      setSuccess('Profile saved.');
    } catch (err) {
      setErrors(err.fieldErrors || {});
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout title="My Profile">
      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}
      {form && (
        <form className="card" onSubmit={onSubmit} noValidate>
          <p className="muted">
            {user.email} · {user.role}
          </p>
          <label>
            Full name
            <input type="text" name="fullName" value={form.fullName} onChange={onChange} />
            {errors.fullName && <span className="field-error">{errors.fullName}</span>}
          </label>
          <label>
            Phone (optional)
            <input type="tel" name="phone" value={form.phone} onChange={onChange} />
            {errors.phone && <span className="field-error">{errors.phone}</span>}
          </label>
          {user.role === 'PROVIDER' && (
            <fieldset>
              <legend>Services you offer</legend>
              <div className="chips">
                {form.services.length === 0 && <span className="muted small">None yet. Add at least one below.</span>}
                {form.services.map((s) => (
                  <span key={s} className="chip">
                    {s}
                    <button type="button" aria-label={`Remove ${s}`} onClick={() => removeService(s)}>×</button>
                  </span>
                ))}
              </div>
              <label>
                Add a service
                <input
                  type="text"
                  value={newService}
                  maxLength={30}
                  placeholder="For example: Carpentry"
                  onChange={(e) => setNewService(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      addService(newService);
                    }
                  }}
                />
              </label>
              <button type="button" className="btn small secondary" onClick={() => addService(newService)}>Add service</button>
              {serviceError && <span className="field-error">{serviceError}</span>}
              <div className="muted small">
                Quick add:{' '}
                {SUGGESTED_SERVICES.filter((s) => !form.services.includes(s)).map((s) => (
                  <button key={s} type="button" className="link" onClick={() => addService(s)}>{s}</button>
                ))}
              </div>
              {errors.services && <span className="field-error">{errors.services}</span>}
            </fieldset>
          )}
          {user.role === 'PROVIDER' && (
            <label>
              Rate per visit (₱)
              <input type="number" name="rate" min="1" max="100000" value={form.rate} onChange={onChange} />
              {errors.rate && <span className="field-error">{errors.rate}</span>}
            </label>
          )}
          <button className="btn" disabled={saving}>
            {saving ? 'Saving…' : 'Save changes'}
          </button>
        </form>
      )}
    </DashboardLayout>
  );
}
