import api from "./api";

/** Body: { username, password } — khớp `LoginRequest` backend */
export const login = (data) => api.post("/auth/login", data);

/** Body: { username, password } — khớp `RegisterRequest` backend */
export const register = (data) => api.post("/auth/register", data);

export const logout = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("role");
};
