import { apiRequest } from '../api/client.js';

const unwrap = (response) => response?.data ?? response;

export async function createOrder({ tripId, amount, currency }) {
  return unwrap(await apiRequest('/payments/create-order', {
    method: 'POST',
    body: JSON.stringify({ tripId, amount, currency }),
  }));
}

export async function verifyPayment({ paymentId, orderId, razorpayPaymentId, razorpaySignature }) {
  return unwrap(await apiRequest('/payments/verify', {
    method: 'POST',
    body: JSON.stringify({ paymentId, orderId, razorpayPaymentId, razorpaySignature }),
  }));
}

export async function getMyPayments() {
  return unwrap(await apiRequest('/payments/my-payments')) || [];
}

export async function getReceiptMetadata(paymentId) {
  return unwrap(await apiRequest(`/payments/${encodeURIComponent(paymentId)}`));
}

export async function downloadReceipt(paymentId) {
  return apiRequest(`/payments/${encodeURIComponent(paymentId)}/receipt`, { responseType: 'blob' });
}
