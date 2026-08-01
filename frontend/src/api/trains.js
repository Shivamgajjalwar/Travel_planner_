import { apiRequest } from './client.js';
const unwrap = (response) => response?.data ?? response;
export const searchStations = async (query) => {
  const path = `/trains/stations/autocomplete?query=${encodeURIComponent(query)}`;
  return unwrap(await apiRequest(path, { skipAuth: true })) || [];
};
export const searchTrains = async (from, to) => unwrap(await apiRequest(`/trains/between?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}`, { skipAuth: true })) || [];
export const getTrainDetails = async (trainNo, { from, to, travelClass } = {}) => unwrap(await apiRequest(`/trains/${encodeURIComponent(trainNo)}/details?from=${encodeURIComponent(from || '')}&to=${encodeURIComponent(to || '')}&class=${encodeURIComponent(travelClass || '')}`, { skipAuth: true }));
export const getLiveTrainStatus = async (trainNo) => unwrap(await apiRequest(`/trains/${encodeURIComponent(trainNo)}/live-status`));
export const getPnrStatus = async (pnr) => unwrap(await apiRequest(`/trains/pnr/${encodeURIComponent(pnr)}`));
