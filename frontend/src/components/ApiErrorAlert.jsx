import { getValidationMessages } from '../api/errors.js';

export default function ApiErrorAlert({ error, className = 'create-trip-save-error' }) {
  if (!error) return null;

  const validationMessages = getValidationMessages(error.validationErrors);
  const message = typeof error === 'string' ? error : error.message;
  if (validationMessages.length === 1) {
    return <p className={className}>{validationMessages[0]}</p>;
  }

  if (validationMessages.length > 1) {
    return <div className={className} role="alert"><ul>{validationMessages.map((message) => <li key={message}>{message}</li>)}</ul></div>;
  }

  return <p className={className}>{message || 'Something went wrong. Please try again.'}</p>;
}
