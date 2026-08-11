import api from "./api";

/** UI: available | busy → BE */
export const toApiVehicleStatus = (ui) => {
  const m = { available: "AVAILABLE", busy: "BUSY" };
  return m[ui] ?? (typeof ui === "string" ? ui.toUpperCase() : "AVAILABLE");
};

/** BE → UI */
export const fromApiVehicleStatus = (api) => {
  const m = { AVAILABLE: "available", BUSY: "busy" };
  return m[api] ?? "available";
};

export const getVehicles = () => api.get("/vehicles");

export const getVehicleById = (id) => api.get(`/vehicles/${id}`);

/** Body: { plate, model, status, assignedDriverId? } */
export const createVehicle = (data) => {
  const body =
    data.status != null
      ? { ...data, status: toApiVehicleStatus(data.status) }
      : data;
  return api.post("/vehicles", body);
};

export const updateVehicle = (id, data) => {
  const body =
    data.status != null
      ? { ...data, status: toApiVehicleStatus(data.status) }
      : data;
  return api.put(`/vehicles/${id}`, body);
};

export const deleteVehicle = (id) => api.delete(`/vehicles/${id}`);
