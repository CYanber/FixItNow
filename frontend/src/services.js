// Quick-add suggestions on the provider profile. Providers can also type any service name.
export const SUGGESTED_SERVICES = ['Plumbing', 'Electrical', 'Aircon', 'Cleaning'];

// Same cleanup as the server: " air  CON " becomes "Air Con".
export const normalizeService = (raw) =>
  raw
    .trim()
    .split(/\s+/)
    .filter(Boolean)
    .map((w) => w[0].toUpperCase() + w.slice(1).toLowerCase())
    .join(' ');

export const validService = (name) => /^[A-Za-z][A-Za-z &'-]{1,29}$/.test(name);

export const METHODS = { GCASH: 'GCash (demo)', CARD: 'Card (demo)', CASH: 'Cash (demo)' };

export const stars = (n) => '★'.repeat(n) + '☆'.repeat(5 - n);

// Hourly slots from 08:00 to 17:00, matching the backend rule.
export const TIMES = Array.from({ length: 10 }, (_, i) => `${String(i + 8).padStart(2, '0')}:00`);
