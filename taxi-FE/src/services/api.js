import axios from "axios";

/** Base URL Spring Boot (không có /api). Đổi trong .env: REACT_APP_API_BASE_URL */
const baseURL =
  process.env.REACT_APP_API_BASE_URL?.replace(/\/$/, "") ||
  "http://localhost:8080";

const api = axios.create({
  baseURL,
  headers: {
    "Content-Type": "application/json"
  }
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

/**
 * Trích message lỗi từ response Spring / axios (dùng chung cho các trang).
 */
export function getApiErrorMessage(err) {
  const d = err?.response?.data;
  if (d == null) return err?.message || "Lỗi không xác định";
  if (typeof d === "string") return d;
  if (typeof d.message === "string") return d.message;
  if (Array.isArray(d.errors) && d.errors[0]) return String(d.errors[0]);
  return err.message || "Lỗi không xác định";
}

api.interceptors.response.use(
  (res) => res,
  (err) => {
    const st = err.response?.status;
    if (st === 401) {
      localStorage.removeItem("token");
      localStorage.removeItem("role");
      const path = window.location.pathname;
      if (path !== "/" && path !== "/register") {
        window.location.assign("/");
      }
    }
    return Promise.reject(err);
  }
);

export default api;
