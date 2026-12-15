
import { Capacitor } from '@capacitor/core';

// Website uses Vite's proxy.
// Android emulator connects to the computer running Spring Boot.
const IS_NATIVE = Capacitor.isNativePlatform();

const API_BASE = IS_NATIVE
  ? 'http://10.0.2.2:8080/api'
  : '/api';

const TOKEN_KEY = 'fixitnow_auth_token';

async function request(path, options = {}) {
  const token = IS_NATIVE
    ? localStorage.getItem(TOKEN_KEY)
    : null;

  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  // Android authenticates using a JWT Bearer token.
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
    credentials: IS_NATIVE ? 'omit' : 'include',
  });

  let data = null;

  try {
    data = await res.json();
  } catch {
    // Empty or non-JSON response.
  }

  if (!res.ok) {
    const err = new Error(
      data?.message || `Request failed (${res.status})`
    );

    err.status = res.status;
    err.fieldErrors = data?.errors || {};

    throw err;
  }

  return data;
}

export const api = {
  register: (body) =>
    request('/auth/register', {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  login: async (body) => {
    const user = await request('/auth/login', {
      method: 'POST',
      body: JSON.stringify(body),
    });

    if (!user || !user.role) {
      throw new Error(
        'Login response did not contain user information.'
      );
    }

    if (IS_NATIVE) {
      if (!user.token) {
        throw new Error(
          'Login succeeded but no authentication token was returned.'
        );
      }

      localStorage.setItem(TOKEN_KEY, user.token);
    }

    return user;
  },

  logout: async () => {
    try {
      return await request('/auth/logout', {
        method: 'POST',
      });
    } finally {
      if (IS_NATIVE) {
        localStorage.removeItem(TOKEN_KEY);
      }
    }
  },

  me: () => request('/auth/me'),

  dashboard: (role) =>
    request(`/${role.toLowerCase()}/dashboard`),

  profile: () => request('/profile'),

  updateProfile: (body) =>
    request('/profile', {
      method: 'PUT',
      body: JSON.stringify(body),
    }),

  services: () => request('/customer/services'),

  providers: (q = {}) => {
    const s = new URLSearchParams(
      Object.entries(q).filter(
        ([, v]) => v !== '' && v != null
      )
    ).toString();

    return request(
      '/customer/providers' + (s ? `?${s}` : '')
    );
  },

  reviewBooking: (id, body) =>
    request(`/customer/bookings/${id}/review`, {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  payBooking: (id, body) =>
    request(`/customer/bookings/${id}/pay`, {
      method: 'PATCH',
      body: JSON.stringify(body),
    }),

  bookings: (role) =>
    request(`/${role.toLowerCase()}/bookings`),

  createBooking: (body) =>
    request('/customer/bookings', {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  updateBooking: (id, body) =>
    request(`/customer/bookings/${id}`, {
      method: 'PUT',
      body: JSON.stringify(body),
    }),

  cancelBooking: (id) =>
    request(`/customer/bookings/${id}/cancel`, {
      method: 'PATCH',
    }),

  deleteBooking: (id) =>
    request(`/customer/bookings/${id}`, {
      method: 'DELETE',
    }),

  respondBooking: (id, action) =>
    request(`/provider/bookings/${id}/${action}`, {
      method: 'PATCH',
    }),

  earnings: () =>
    request('/provider/earnings'),

  revenue: () =>
    request('/admin/revenue'),

  adminUsers: () =>
    request('/admin/users'),

  verifyProvider: (id) =>
    request(`/admin/providers/${id}/verify`, {
      method: 'PATCH',
    }),
};
