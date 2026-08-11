import api from "./api";

export const getDashboardSnapshot = () => api.get("/stats/dashboard");

export const getFullStatistics = () => api.get("/stats/full");
