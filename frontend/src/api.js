// Thin wrapper over fetch. The session is an HttpOnly cookie, so we only need credentials: 'include'.
async function request(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });

  let data = null;
  try {
    data = await res.json();
  } catch {
    // empty body (e.g. 204)
  }

  if (!res.ok) {
    const err = new Error(data?.message || 'Something went wrong. Please try again.');
    err.status = res.status;
    err.fieldErrors = data?.errors || {};
    throw err;
  }
  return data;
}

export const api = {
  register: (body) => request('/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  login: (body) => request('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  logout: () => request('/auth/logout', { method: 'POST' }),
  me: () => request('/auth/me'),
  dashboard: (role) => request(`/${role.toLowerCase()}/dashboard`),
  profile: () => request('/profile'),
  updateProfile: (body) => request('/profile', { method: 'PUT', body: JSON.stringify(body) }),
  services: () => request('/customer/services'),
  providers: (q = {}) => {
    const s = new URLSearchParams(Object.entries(q).filter(([, v]) => v !== '' && v != null)).toString();
    return request('/customer/providers' + (s ? `?${s}` : ''));
  },
  reviewBooking: (id, body) => request(`/customer/bookings/${id}/review`, { method: 'POST', body: JSON.stringify(body) }),
  payBooking: (id, body) => request(`/customer/bookings/${id}/pay`, { method: 'PATCH', body: JSON.stringify(body) }),
  // role is CUSTOMER, PROVIDER or ADMIN; each reads its own list
  bookings: (role) => request(`/${role.toLowerCase()}/bookings`),
  createBooking: (body) => request('/customer/bookings', { method: 'POST', body: JSON.stringify(body) }),
  updateBooking: (id, body) => request(`/customer/bookings/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  cancelBooking: (id) => request(`/customer/bookings/${id}/cancel`, { method: 'PATCH' }),
  deleteBooking: (id) => request(`/customer/bookings/${id}`, { method: 'DELETE' }),
  respondBooking: (id, action) => request(`/provider/bookings/${id}/${action}`, { method: 'PATCH' }),
  earnings: () => request('/provider/earnings'),
  revenue: () => request('/admin/revenue'),
  adminUsers: () => request('/admin/users'),
  verifyProvider: (id) => request(`/admin/providers/${id}/verify`, { method: 'PATCH' }),
};
