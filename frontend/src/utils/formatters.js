const indianCurrency = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 });
const tripDate = new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });

export const formatCurrency = (value) => value == null || value === '' ? 'Not set' : indianCurrency.format(Number(value));

export const formatDate = (value) => {
  if (!value) return 'Unavailable';
  const date = new Date(`${String(value).slice(0, 10)}T00:00:00`);
  return Number.isNaN(date.getTime()) ? 'Unavailable' : tripDate.format(date);
};

export const formatDateRange = (startDate, endDate) => `${formatDate(startDate)} → ${formatDate(endDate)}`;

export const tripStatus = (trip) => {
  if (trip?.status === 'CANCELLED') return 'Cancelled';
  const today = new Date(); today.setHours(0, 0, 0, 0);
  const start = new Date(`${trip.startDate}T00:00:00`);
  const end = new Date(`${trip.endDate}T00:00:00`);
  if (end < today) return 'Completed';
  if (start <= today) return 'Active';
  return 'Upcoming';
};
