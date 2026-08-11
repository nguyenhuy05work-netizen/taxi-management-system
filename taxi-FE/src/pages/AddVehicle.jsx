import React, { useState } from "react";
import Layout from "../components/Layout";
import { useNavigate } from "react-router-dom";
import { createVehicle } from "../services/vehicleService";
import { getApiErrorMessage } from "../services/api";

function AddVehicle() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    plate: "",
    model: "",
    status: "available"
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!form.plate || !form.model) {
      setError("Vui lòng nhập đầy đủ thông tin!");
      return;
    }

    if (form.plate.length < 6) {
      setError("Biển số không hợp lệ!");
      return;
    }

    setError("");
    setLoading(true);

    try {
      await createVehicle({
        plate: form.plate.trim(),
        model: form.model.trim(),
        status: form.status
      });
      setForm({
        plate: "",
        model: "",
        status: "available"
      });
      navigate("/vehicles");
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Layout>
      <div className="form-container">
        <h2>Add New Vehicle</h2>

        {error && <p className="error">{error}</p>}

        <form onSubmit={handleSubmit}>
          <input
            type="text"
            name="plate"
            placeholder="License Plate"
            className="form-input"
            value={form.plate}
            onChange={handleChange}
          />

          <input
            type="text"
            name="model"
            placeholder="Vehicle Model"
            className="form-input"
            value={form.model}
            onChange={handleChange}
          />

          <select
            name="status"
            className="form-input"
            value={form.status}
            onChange={handleChange}
          >
            <option value="available">Available</option>
            <option value="busy">Busy</option>
          </select>

          <div className="form-actions">
            <button
              type="submit"
              className="save-btn"
              disabled={!form.plate || !form.model || loading}
            >
              {loading ? "Saving..." : "Save"}
            </button>

            <button
              type="button"
              className="cancel-btn"
              onClick={() => navigate("/vehicles")}
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}

export default AddVehicle;
