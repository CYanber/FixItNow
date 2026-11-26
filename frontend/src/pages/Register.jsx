import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api.js';

const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;
const EMAIL_RULE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function validate(f) {
  const e = {};
  if (!f.fullName.trim()) e.fullName = 'Full name is required';
  if (!f.email.trim()) e.email = 'Email is required';
  else if (!EMAIL_RULE.test(f.email)) e.email = 'Enter a valid email address';
  if (f.phone && !/^[0-9+()\-\s]{7,20}$/.test(f.phone)) e.phone = 'Enter a valid phone number';
  if (!f.password) e.password = 'Password is required';
  else if (!PASSWORD_RULE.test(f.password))
    e.password = 'Password must be 8-72 characters with at least one letter and one number';
  if (f.confirm !== f.password) e.confirm = 'Passwords do not match';
  return e;
}

export default function Register() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirm: '',
    role: 'CUSTOMER',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const onSubmit = async (e) => {
    e.preventDefault();
    setServerError('');
    const v = validate(form);
    setErrors(v);
    if (Object.keys(v).length) return;

    setSubmitting(true);
    try {
      await api.register({
        fullName: form.fullName,
        email: form.email,
        phone: form.phone,
        password: form.password,
        role: form.role,
      });
      navigate('/login', { replace: true, state: { registered: true } });
    } catch (err) {
      setErrors(err.fieldErrors || {});
      setServerError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const field = (name, label, type = 'text', extra = {}) => (
    <label>
      {label}
      <input type={type} name={name} value={form[name]} onChange={onChange} {...extra} />
      {errors[name] && <span className="field-error">{errors[name]}</span>}
    </label>
  );

  return (
    <div className="center-screen">
      <form className="card" onSubmit={onSubmit} noValidate>
        <div className="brand dark">FixItNow</div>
        <h2>Create an account</h2>
        {serverError && <div className="alert error">{serverError}</div>}

        <div className="role-toggle">
          <label className={form.role === 'CUSTOMER' ? 'selected' : ''}>
            <input type="radio" name="role" value="CUSTOMER" checked={form.role === 'CUSTOMER'} onChange={onChange} />
            I need a service (Customer)
          </label>
          <label className={form.role === 'PROVIDER' ? 'selected' : ''}>
            <input type="radio" name="role" value="PROVIDER" checked={form.role === 'PROVIDER'} onChange={onChange} />
            I offer services (Provider)
          </label>
        </div>

        {field('fullName', 'Full name', 'text', { autoComplete: 'name' })}
        {field('email', 'Email', 'email', { autoComplete: 'email' })}
        {field('phone', 'Phone (optional)', 'tel', { autoComplete: 'tel' })}
        {field('password', 'Password', 'password', { autoComplete: 'new-password' })}
        {field('confirm', 'Confirm password', 'password', { autoComplete: 'new-password' })}

        {form.role === 'PROVIDER' && (
          <p className="muted small">Provider accounts must be verified by an admin before they go live.</p>
        )}

        <button className="btn" disabled={submitting}>
          {submitting ? 'Creating account…' : 'Create account'}
        </button>
        <p className="muted">
          Already registered? <Link to="/login">Log in</Link>
        </p>
      </form>
    </div>
  );
}
