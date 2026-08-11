import api from "./api";

/** @returns {Promise<import("axios").AxiosResponse>} — danh sách user (ADMIN) */
export const getUsers = () => api.get("/users");

/** Body: { username, password } — khớp CreateUserRequest */
export const createUser = (data) => api.post("/users", data);

/** Body: { username?, password? } — khớp UpdateUserRequest */
export const updateUser = (id, data) => api.put(`/users/${id}`, data);

export const deleteUser = (id) => api.delete(`/users/${id}`);
