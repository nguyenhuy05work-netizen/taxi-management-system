import React, { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import Layout from "../components/Layout";
import Loading from "../components/Loading";
import { getDriverById, assignDriverVehicle } from "../services/driverService";
import { getApiErrorMessage } from "../services/api";
import { getVehicles, fromApiVehicleStatus } from "../services/vehicleService";

function DriverDetail() {
  const { id } = useParams();
  const [driver, setDriver] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [vehicles, setVehicles] = useState([]);
  const [vehiclesLoading, setVehiclesLoading] = useState(false);
  const [vehicleId, setVehicleId] = useState("");
  const [assignLoading, setAssignLoading] = useState(false);

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    setError("");
    getDriverById(id)
      .then(({ data }) => {
        if (!mounted) return;
        setDriver(data);
        setVehicleId(data?.assignedVehicle?.id ? String(data.assignedVehicle.id) : "");
      })
      .catch((e) => {
        if (!mounted) return;
        setError(getApiErrorMessage(e));
      })
      .finally(() => {
        if (!mounted) return;
        setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, [id]);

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
        if (!mounted) return;
        // ignore: keep UI usable
      } finally {
        if (mounted) setVehiclesLoading(false);
      }
    })();
    return () => {
      mounted = false;
    };
  }, []);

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
        <p className="auth-link">
          <Link to="/drivers">← Back to drivers</Link>
        </p>
      </Layout>
    );
  }

  if (!driver) {
    return (
      <Layout>
        <p className="auth-error">Không tìm thấy tài xế.</p>
        <p className="auth-link">
          <Link to="/drivers">← Back to drivers</Link>
        </p>
      </Layout>
    );
  }

  return (
    <Layout>
      <div className="page-header">
        <h2>Driver Detail</h2>
        <Link className="add-btn" to="/drivers">
          ← Back
        </Link>
      </div>

      <div className="table-container">
        <table className="modern-table">
          <tbody>
            <tr>
              <th style={{ width: 220 }}>ID</th>
              <td>{driver.id}</td>
            </tr>
            <tr>
              <th>Username</th>
              <td>{driver.username}</td>
            </tr>
            <tr>
              <th>Phone</th>
              <td>{driver.phone || "—"}</td>
            </tr>
            <tr>
              <th>Status</th>
              <td>
                <span className={`status ${driver.status}`}>● {driver.status}</span>
              </td>
            </tr>
            <tr>
              <th>Assigned vehicle</th>
              <td>
                {driver.assignedVehicle ? (
                  <span>
                    {driver.assignedVehicle.plate} — {driver.assignedVehicle.model} (#
                    {driver.assignedVehicle.id})
                  </span>
                ) : (
                  "—"
                )}
              </td>
            </tr>
          </tbody>
        </table>

        <div className="form-container" style={{ marginTop: 16 }}>
          <h3 style={{ marginBottom: 8 }}>Change assigned vehicle</h3>
          <div style={{ display: "flex", gap: 12, alignItems: "center" }}>
            <select
              className="form-input"
              value={vehicleId}
              onChange={(e) => setVehicleId(e.target.value)}
              disabled={vehiclesLoading}
            >
              <option value="">— Select a vehicle —</option>
              {vehicles
                .filter(
                  (v) =>
                    v.status === "available" &&
                    (v.assignedDriverId == null ||
                      String(v.assignedDriverId) === String(driver?.id))
                )
                .map((v) => (
                  <option key={v.id} value={String(v.id)}>
                    {v.plate} (#{v.id})
                  </option>
                ))}
            </select>
            <button
              className="save-btn"
              type="button"
              disabled={assignLoading || !vehicleId}
              onClick={async () => {
                setAssignLoading(true);
                setError("");
                try {
                  await assignDriverVehicle(driver.id, Number(vehicleId));
                  const res = await getDriverById(id);
                  setDriver(res.data);
                } catch (e) {
                  setError(getApiErrorMessage(e));
                } finally {
                  setAssignLoading(false);
                }
              }}
            >
              {assignLoading ? "Updating..." : "Update"}
            </button>
          </div>
          {error && <p className="auth-error" style={{ marginTop: 10 }}>{error}</p>}
        </div>
      </div>
    </Layout>
  );
}

export default DriverDetail;

