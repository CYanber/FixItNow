export const SERVICES = {
  PLUMBING: 'Plumbing',
  ELECTRICAL: 'Electrical',
  AIRCON: 'Aircon',
  CLEANING: 'Cleaning',
};

// Hourly slots from 08:00 to 17:00, matching the backend rule.
export const TIMES = Array.from({ length: 10 }, (_, i) => `${String(i + 8).padStart(2, '0')}:00`);
