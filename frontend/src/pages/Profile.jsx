import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import DashboardLayout from '../components/DashboardLayout.jsx';
import { SERVICES } from '../services.js';

export default function Profile() {
  const { user, setUser } = useAuth();
  const [form, setForm] = useState(null);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    api
      .profile()
      .then((p) => setForm({ fullName: p.fullName, phone: p.phone || '', services: p.services || [] }))
      .catch((e) => setError(e.message));
  }, []);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const toggle = (key) =>
    setForm({
      ...form,
      services: form.services.includes(key) ? form.services.filter((s) => s !== key) : [...form.services, key],
    });

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    const v = {};
    if (!form.fullName.trim()) v.fullName = 'Full name is required';
    if (form.phone && !/^[0-9+()\-\s]{7,20}$/.test(form.phone)) v.phone = 'Enter a valid phone number';
    if (user.role === 'PROVIDER' && form.services.length === 0) v.services = 'Select at least one service you offer';
    setErrors(v);
    if (Object.keys(v).length) return;

    setSaving(true);
    try {
      setUser(await api.updateProfile(form));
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
              {Object.entries(SERVICES).map(([key, name]) => (
                <label key={key} className="check">
                  <input type="checkbox" checked={form.services.includes(key)} onChange={() => toggle(key)} /> {name}
                </label>
              ))}
              {errors.services && <span className="field-error">{errors.services}</span>}
            </fieldset>
          )}
          <button className="btn" disabled={saving}>
            {saving ? 'Saving…' : 'Save changes'}
          </button>
        </form>
      )}
    </DashboardLayout>
  );
}
