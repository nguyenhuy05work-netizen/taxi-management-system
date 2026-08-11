import api from "./api";

/** Base REST path for web admin trip DTO API (aligned with taxi-BE). App/mobile uses `/trips` (entity API). */
const BASE = "/trip-mgmt";

const normalizeTrip = (trip) => {
  if (!trip || typeof trip !== "object") return trip;
  return {
    ...trip,
    pickup: trip.pickup ?? trip.pickupAddress ?? "",
    destination: trip.destination ?? trip.dropoffAddress ?? "",
    driverName: trip.driverName ?? trip.driver?.name ?? "",
    tripTime: trip.tripTime ?? trip.createdAt ?? ""
  };
};

const normalizeTripList = (list) => (Array.isArray(list) ? list.map(normalizeTrip) : []);

export const getTrips = async (params) => {
  const res = await api.get(BASE, { params });
  return { ...res, data: normalizeTripList(res.data) };
};

export const getTripById = (id) => api.get(`${BASE}/${id}`);

/** Body gợi ý: { pickup, destination, scheduledAt?, customerId?, ... } */
export const createTrip = (data) => api.post(BASE, data);

export const updateTrip = (id, data) => api.put(`${BASE}/${id}`, data);

export const assignTripDriver = (id, driverId) => api.patch(`${BASE}/${id}/assign`, { driverId });

export const startTrip = (id) => api.patch(`${BASE}/${id}/start`);

export const pickupTrip = (id) => api.patch(`${BASE}/${id}/pickup`);

export const cancelTrip = (id) => api.patch(`${BASE}/${id}/cancel`);

export const completeTrip = (id) => api.patch(`${BASE}/${id}/complete`);

export const deleteTrip = (id) => api.delete(`${BASE}/${id}`);
