import api from "./api";

/**
 * CustomerController trên BE hiện trống — giữ các hàm placeholder theo REST thông thường.
 */

export const getCustomers = () => api.get("/customers");

export const getCustomerById = (id) => api.get(`/customers/${id}`);

export const createCustomer = (data) => api.post("/customers", data);

export const updateCustomer = (id, data) => api.put(`/customers/${id}`, data);

export const deleteCustomer = (id) => api.delete(`/customers/${id}`);
