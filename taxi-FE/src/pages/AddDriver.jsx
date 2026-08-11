import React, { useEffect, useState } from "react";
import Layout from "../components/Layout";
import { useNavigate } from "react-router-dom";
import { createDriver } from "../services/driverService";
import { getApiErrorMessage } from "../services/api";
import { getVehicles, fromApiVehicleStatus } from "../services/vehicleService";

function AddDriver() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    username: "",
    password: "",
    phone: "",
    status: "offline",
    vehicleId: ""
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [vehicles, setVehicles] = useState([]);
  const [vehiclesLoading, setVehiclesLoading] = useState(false);

  useEffect(() => {
    let mounted = true;
    (async () => {
      setVehiclesLoading(true);
      try {
        const { data } = await getVehicles();
        if (!mounted) return;
        setVehicles(
          (data || []).map((v) => ({
            ...v,
            status: fromApiVehicleStatus(v.status)
          }))
        );
      } catch (e) {
        // silent: nếu không load được xe thì vẫn tạo driver được (null vehicleId)
      } finally {
        if (mounted) setVehiclesLoading(false);
      }
    })();
    return () => {
      mounted = false;
    };
  }, []);

  const availableVehicles = vehicles.filter(
    (v) => v.status === "available" && (v.assignedDriverId == null || v.assignedDriverId === "")
  );

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!form.username || !form.password) {
      setError("Vui lòng nhập đầy đủ thông tin!");
      return;
    }

    if (form.password.length < 6) {
      setError("Mật khẩu phải từ 6 ký tự.");
      return;
    }

    if (form.phone && !/^[0-9]{9,11}$/.test(form.phone)) {
      setError("Số điện thoại không hợp lệ!");
      return;
    }

    setError("");
    setLoading(true);

    try {
      await createDriver({
        username: form.username.trim(),
        password: form.password,
        phone: form.phone.trim(),
        status: form.status,
        vehicleId:
          form.vehicleId === "" || form.vehicleId == null
            ? null
            : Number(form.vehicleId)
      });

      setForm({
        username: "",
        password: "",
        phone: "",
        status: "offline"
      });
      navigate("/drivers");
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Layout>
      <div className="form-container">
        <h2>Add New Driver</h2>
        <p className="auth-hint">
          Tạo tài khoản tài xế từ backend admin. Hệ thống hiện hỗ trợ sửa trạng thái sau khi tạo.
        </p>

        {error && <p className="error">{error}</p>}

        <form onSubmit={handleSubmit}>
          <input
            type="text"
            name="username"
            placeholder="Username"
            className="form-input"
            value={form.username}
            onChange={handleChange}
          />

          <input
            type="password"
            name="password"
            placeholder="Password"
            className="form-input"
            value={form.password}
            onChange={handleChange}
          />

          <input
            type="text"
            name="phone"
            placeholder="Phone Number (optional)"
            className="form-input"
            value={form.phone}
            onChange={handleChange}
          />

          <select
            name="status"
            className="form-input"
            value={form.status}
            onChange={handleChange}
          >
            <option value="offline">Offline</option>
            <option value="online">Online</option>
          </select>

          <select
            name="vehicleId"
            className="form-input"
            value={form.vehicleId}
            onChange={handleChange}
            disabled={vehiclesLoading || availableVehicles.length === 0}
          >
            <option value="">
              {vehiclesLoading ? "Đang tải xe..." : "— Không gán xe —"}
            </option>
            {availableVehicles.map((v) => (
              <option key={v.id} value={String(v.id)}>
                {v.plate} (#{v.id})
              </option>
            ))}
          </select>

          <div className="form-actions">
            <button
              type="submit"
              className="save-btn"
              disabled={
                loading || !form.username || !form.password
              }
            >
              {loading ? "Saving..." : "Save"}
            </button>

            <button
              type="button"
              className="cancel-btn"
              onClick={() => navigate("/drivers")}
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}

export default AddDriver;
