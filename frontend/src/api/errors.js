export const FALLBACK_ERROR_MESSAGE = 'Something went wrong. Please try again.';

const isRecord = (value) => value !== null && typeof value === 'object' && !Array.isArray(value);

export function formatFieldName(field) {
  return String(field)
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/[_-]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .replace(/^./, (letter) => letter.toUpperCase());
}

export function getValidationMessages(validationErrors) {
  if (!isRecord(validationErrors)) return [];

  return Object.entries(validationErrors).flatMap(([field, value]) => {
    const messages = Array.isArray(value) ? value : [value];
    return messages
      .filter((message) => typeof message === 'string' && message.trim())
      .map((message) => `${formatFieldName(field)} ${message.trim()}`);
  });
}

export function parseApiError(responseData, status = null) {
  const fallbackMessage = status === 401 ? 'Unauthorized. Please sign in again.'
    : status === 403 ? 'You do not have permission to perform this action.'
      : status === 404 ? 'The requested resource was not found.'
        : status >= 500 ? 'The service is temporarily unavailable. Please try again.'
          : FALLBACK_ERROR_MESSAGE;
  if (typeof responseData === 'string') {
    return { message: responseData || fallbackMessage, validationErrors: null, error: null };
  }

  const validationErrors = isRecord(responseData?.data) ? responseData.data : null;
  const message = typeof responseData?.message === 'string' ? responseData.message : null;
  const error = typeof responseData?.error === 'string' ? responseData.error : null;

  return {
    message: message || error || fallbackMessage,
    validationErrors,
    error,
  };
}

export class ApiError extends Error {
  constructor(responseData, status = null) {
    const { message, validationErrors, error } = parseApiError(responseData, status);
    super(message);
    this.name = 'ApiError';
    this.responseData = responseData;
    this.status = status;
    this.validationErrors = validationErrors;
    this.apiError = error;
  }
}
