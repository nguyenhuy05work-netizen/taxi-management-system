import api from "./api";

/**
 * Backend hiện chưa có DriverController — các path dưới đây là quy ước REST
 * để khi BE triển khai (ví dụ /drivers) thì FE chỉ cần gọi sẵn.
 *
 * DriverStatus (BE): AVAILABLE | BUSY | OFFLINE
 */

/** Map UI: online | offline | busy → enum backend */
export const toApiDriverStatus = (ui) => {
  const m = { online: "AVAILABLE", offline: "OFFLINE", busy: "BUSY" };
  return m[ui] ?? (typeof ui === "string" ? ui.toUpperCase() : "OFFLINE");
};

/** Map enum backend → hiển thị UI */
export const fromApiDriverStatus = (apiStatus) => {
  const m = { AVAILABLE: "online", OFFLINE: "offline", BUSY: "busy" };
  return m[apiStatus] ?? "offline";
};

const normalizeDriver = (driver) => {
  if (!driver || typeof driver !== "object") return driver;
  const user = driver.user || {};
  const status = fromApiDriverStatus(driver.status);
  return {
    id: driver.id,
    username: user.username || `driver_${driver.id ?? ""}`.trim(),
    phone: user.phone || "",
    status
  };
};

const normalizeDriverList = (list) => (Array.isArray(list) ? list.map(normalizeDriver) : []);

const mapAdminCreatePayload = (data) => ({
  username: data?.username?.trim(),
  password: data?.password,
  phone: data?.phone?.trim() || null,
  vehicleId: data?.vehicleId ?? null
});

export const getDrivers = async () => {
  try {
    const res = await api.get("/admin/drivers");
    return { ...res, data: normalizeDriverList(res.data) };
  } catch {
    const res = await api.get("/drivers");
    return { ...res, data: normalizeDriverList(res.data) };
  }
};

const normalizeDriverDetail = (d) => {
  if (!d || typeof d !== "object") return d;
  return {
    id: d.id,
    username: d.username || `driver_${d.id ?? ""}`.trim(),
    phone: d.phone || "",
    status: fromApiDriverStatus(d.status),
    latitude: d.latitude ?? null,
    longitude: d.longitude ?? null,
    assignedVehicle: d.assignedVehicle
      ? {
          id: d.assignedVehicle.id,
          plate: d.assignedVehicle.plate,
          model: d.assignedVehicle.model,
          status: d.assignedVehicle.status
        }
      : null
  };
};

export const getDriverById = async (id) => {
  try {
    const res = await api.get(`/admin/drivers/${id}`);
    return { ...res, data: normalizeDriverDetail(res.data) };
  } catch {
    const res = await api.get(`/admin/drivers`);
    const normalized = normalizeDriverList(res.data);
    const item = normalized.find((d) => String(d.id) === String(id));
    return { ...res, data: item || null };
  }
};

/** Body gợi ý: { name, phone, status, licenseNumber?, ... } — tùy BE */
export const createDriver = (data) => {
  const body = mapAdminCreatePayload(data);
  return api.post("/admin/drivers", body).then(async (res) => {
    if (data?.status && toApiDriverStatus(data.status) !== "OFFLINE") {
      await api.put(`/admin/drivers/${res.data?.id ?? ""}/status`, null, {
        params: { status: toApiDriverStatus(data.status) }
      });
    }
    return res;
  });
};

export const assignDriverVehicle = (driverId, vehicleId) =>
  api.put(`/admin/drivers/${driverId}/vehicle`, null, { params: { vehicleId } });

export const updateDriver = (id, data) => {
  if (data?.status == null) {
    return Promise.reject(new Error("Backend chỉ hỗ trợ cập nhật trạng thái tài xế."));
  }
  return api.put(`/admin/drivers/${id}/status`, null, {
    params: { status: toApiDriverStatus(data.status) }
  });
};

export const patchDriverStatus = (id, status) =>
  api.put(`/admin/drivers/${id}/status`, null, {
    params: { status: toApiDriverStatus(status) }
  });

export const deleteDriver = (id) => api.delete(`/admin/drivers/${id}`);
