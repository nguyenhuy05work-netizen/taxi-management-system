import React, { useState, useEffect, useCallback } from "react";
import Layout from "../components/Layout";
import { Pencil, Trash2 } from "lucide-react";
import { useNavigate } from "react-router-dom";
import {
  getVehicles,
  updateVehicle,
  deleteVehicle,
  fromApiVehicleStatus
} from "../services/vehicleService";
import { getDrivers } from "../services/driverService";
import { getApiErrorMessage } from "../services/api";
import Loading from "../components/Loading";

function VehicleList() {
  const navigate = useNavigate();

  const [vehicles, setVehicles] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [search, setSearch] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [editData, setEditData] = useState({ plate: "", model: "", assignedDriverId: "" });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [actionError, setActionError] = useState("");

  const load = useCallback(async () => {
    setError("");
    try {
      const [{ data: vehiclesData }, { data: driversData }] = await Promise.all([
        getVehicles(),
        getDrivers()
      ]);
      setVehicles(
        (vehiclesData || []).map((v) => ({
          ...v,
          status: fromApiVehicleStatus(v.status)
        }))
      );
      setDrivers(driversData || []);
    } catch (e) {
      setError(getApiErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filtered = vehicles.filter((v) =>
    v.plate.toLowerCase().includes(search.toLowerCase())
  );

  const handleDelete = async (id) => {
    if (!window.confirm("Xóa xe này?")) return;
    setActionError("");
    try {
      await deleteVehicle(id);
      await load();
    } catch (e) {
      setActionError(getApiErrorMessage(e));
    }
  };

  const handleEdit = (v) => {
    setEditingId(v.id);
    setEditData({
      plate: v.plate,
      model: v.model,
      assignedDriverId: v.assignedDriverId ?? ""
    });
  };

  const handleSave = async (id) => {
    if (!editData.plate || !editData.model) return;
    setActionError("");
    const row = vehicles.find((v) => v.id === id);
    if (!row) return;
    try {
      await updateVehicle(id, {
        plate: editData.plate,
        model: editData.model,
        status: row.status,
        assignedDriverId:
          editData.assignedDriverId === "" ? null : Number(editData.assignedDriverId)
      });
      setEditingId(null);
      setEditData({ plate: "", model: "", assignedDriverId: "" });
      await load();
    } catch (e) {
      setActionError(getApiErrorMessage(e));
    }
  };

  if (loading) {
    return (
      <Layout>
        <Loading />
      </Layout>
    );
  }

  if (error) {
    return (
      <Layout>
        <p className="auth-error">{error}</p>
      </Layout>
    );
  }

  return (
    <Layout>
      <div className="page-header">
        <h2>Vehicle Management</h2>

        <button type="button" className="add-btn" onClick={() => navigate("/add-vehicle")}>
          + Add Vehicle
        </button>
      </div>

      {actionError && <p className="auth-error">{actionError}</p>}

      <input
        type="text"
        placeholder="Search by plate..."
        className="search-input"
        onChange={(e) => setSearch(e.target.value)}
      />

      <div className="table-container">
        <table className="modern-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Plate</th>
              <th>Model</th>
              <th>Status</th>
              <th>Driver</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {filtered.length === 0 ? (
              <tr>
                <td colSpan="6" className="empty">
                  No vehicles found
                </td>
              </tr>
            ) : (
              filtered.map((v) => (
                <tr key={v.id}>
                  <td>{v.id}</td>

                  <td>
                    {editingId === v.id ? (
                      <input
                        className="edit-input"
                        value={editData.plate}
                        onChange={(e) =>
                          setEditData({
                            ...editData,
                            plate: e.target.value
                          })
                        }
                      />
                    ) : (
                      v.plate
                    )}
                  </td>

                  <td>
                    {editingId === v.id ? (
                      <input
                        className="edit-input"
                        value={editData.model}
                        onChange={(e) =>
                          setEditData({
                            ...editData,
                            model: e.target.value
                          })
                        }
                      />
                    ) : (
                      v.model
                    )}
                  </td>

                  <td>
                    <span className={`status ${v.status}`}>
                      ● {v.status}
                    </span>
                  </td>

                  <td>
                    {editingId === v.id ? (
                      <select
                        className="edit-input"
                        value={editData.assignedDriverId ?? ""}
                        onChange={(e) =>
                          setEditData({
                            ...editData,
                            assignedDriverId: e.target.value
                          })
                        }
                      >
                        <option value="">— Unassigned —</option>
                        {drivers.map((d) => (
                          <option key={d.id} value={String(d.id)}>
                            {d.username} (#{d.id})
                          </option>
                        ))}
                      </select>
                    ) : (
                      <span>{v.assignedDriverName || "—"}</span>
                    )}
                  </td>

                  <td>
                    {editingId === v.id ? (
                      <>
                        <button
                          type="button"
                          className="save-btn"
                          onClick={() => handleSave(v.id)}
                        >
                          Save
                        </button>
                        <button
                          type="button"
                          className="cancel-btn"
                          onClick={() => {
                            setEditingId(null);
                            setEditData({ plate: "", model: "", assignedDriverId: "" });
                          }}
                        >
                          Cancel
                        </button>
                      </>
                    ) : (
                      <>
                        <Pencil
                          className="action-icon edit"
                          onClick={() => handleEdit(v)}
                        />
                        <Trash2
                          className="action-icon delete"
                          onClick={() => handleDelete(v.id)}
                        />
                      </>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </Layout>
  );
}

export default VehicleList;
