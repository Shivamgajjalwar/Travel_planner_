const CLASS_RATE_PER_KM = { '1A': 3.25, '2A': 2, '3A': 1.4, '3E': 1.1, SL: 0.55, CC: 1.25, EC: 2.2, '2S': 0.35 };

const typeMultiplier = (type = '') => {
  const value = String(type).toLowerCase();
  if (/(vande|rajdhani|shatabdi|tejas)/.test(value)) return 1.35;
  if (/duronto/.test(value)) return 1.2;
  if (/(passenger|memu|demu)/.test(value)) return 0.65;
  if (/superfast/.test(value)) return 1.1;
  return 1;
};

const distanceInKm = (distance) => {
  const value = Number.parseFloat(String(distance ?? '').replace(/[^0-9.]/g, ''));
  return Number.isFinite(value) && value > 0 ? value : 450;
};

// The provider's fare endpoint can replace this function later without requiring UI changes.
export function estimateTrainFare({ travelClass, type, distance }) {
  const rate = CLASS_RATE_PER_KM[String(travelClass || 'SL').toUpperCase()] ?? CLASS_RATE_PER_KM.SL;
  const amount = (50 + distanceInKm(distance) * rate) * typeMultiplier(type);
  return Math.max(100, Math.round(amount / 10) * 10);
}
