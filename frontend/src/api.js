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
  adminUsers: () => request('/admin/users'),
  verifyProvider: (id) => request(`/admin/providers/${id}/verify`, { method: 'PATCH' }),
};
