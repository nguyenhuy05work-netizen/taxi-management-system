import React, { useState, useEffect, useCallback } from "react";
import Layout from "../components/Layout";
import { Link, useNavigate } from "react-router-dom";
import { Trash2 } from "lucide-react";
import {
  getDrivers,
  updateDriver,
  deleteDriver
} from "../services/driverService";
import { getApiErrorMessage } from "../services/api";
import Loading from "../components/Loading";

function DriverList() {
  const navigate = useNavigate();

  const [drivers, setDrivers] = useState([]);
  const [search, setSearch] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [editStatus, setEditStatus] = useState("offline");
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [actionError, setActionError] = useState("");

  const itemsPerPage = 5;

  const load = useCallback(async () => {
    setError("");
    try {
      const { data } = await getDrivers();
      setDrivers(data || []);
    } catch (e) {
      setError(getApiErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filteredDrivers = drivers.filter((d) =>
    d.username.toLowerCase().includes(search.toLowerCase())
  );

  const indexOfLast = currentPage * itemsPerPage;
  const indexOfFirst = indexOfLast - itemsPerPage;
  const currentDrivers = filteredDrivers.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(filteredDrivers.length / itemsPerPage);

  const handleDelete = async (id) => {
    if (!window.confirm("Xóa driver này?")) return;
    setActionError("");
    try {
      await deleteDriver(id);
      await load();
    } catch (e) {
      setActionError(getApiErrorMessage(e));
    }
  };

  const handleEdit = (driver) => {
    setEditingId(driver.id);
    setEditStatus(driver.status);
  };

  const handleSave = async (id) => {
    setActionError("");
    try {
      await updateDriver(id, {
        status: editStatus
      });
      setEditingId(null);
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
      <div className="driver-container">
        <div className="page-header">
          <h2>Driver Management</h2>
          <button type="button" className="add-btn" onClick={() => navigate("/add-driver")}>
            + Add Driver
          </button>
        </div>

        {actionError && <p className="auth-error">{actionError}</p>}

        <input
          type="text"
          placeholder="Search driver..."
          className="search-input"
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
        />

        <div className="table-container">
          <table className="modern-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Username</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {currentDrivers.length === 0 ? (
                <tr>
                  <td colSpan="5" className="empty">
                    No drivers found
                  </td>
                </tr>
              ) : (
                currentDrivers.map((driver) => (
                  <tr key={driver.id}>
                    <td>{driver.id}</td>

                    <td>
                      <Link to={`/drivers/${driver.id}`}>{driver.username}</Link>
                    </td>

                    <td>{driver.phone || "—"}</td>

                    <td>
                      {editingId === driver.id ? (
                        <select
                          className="edit-input"
                          value={editStatus}
                          onChange={(e) => setEditStatus(e.target.value)}
                        >
                          <option value="offline">offline</option>
                          <option value="online">online</option>
                          <option value="busy">busy</option>
                        </select>
                      ) : (
                        <span className={`status ${driver.status}`}>
                          ● {driver.status}
                        </span>
                      )}
                    </td>

                    <td className="actions">
                      {editingId === driver.id ? (
                        <>
                          <button
                            type="button"
                            className="save-btn"
                            onClick={() => handleSave(driver.id)}
                          >
                            Save
                          </button>
                          <button
                            type="button"
                            className="cancel-btn"
                            onClick={() => {
                              setEditingId(null);
                              setEditStatus("offline");
                            }}
                          >
                            Cancel
                          </button>
                        </>
                      ) : (
                        <>
                          <button type="button" className="save-btn" onClick={() => handleEdit(driver)}>
                            Status
                          </button>
                          <Link className="save-btn" to={`/drivers/${driver.id}`}>
                            Detail
                          </Link>
                          <Trash2
                            className="action-icon delete"
                            onClick={() => handleDelete(driver.id)}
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

        <div className="pagination">
          <button
            type="button"
            onClick={() => setCurrentPage(currentPage - 1)}
            disabled={currentPage === 1}
          >
            Prev
          </button>

          <span>
            Page {currentPage} / {totalPages || 1}
          </span>

          <button
            type="button"
            onClick={() => setCurrentPage(currentPage + 1)}
            disabled={currentPage === totalPages || totalPages === 0}
          >
            Next
          </button>
        </div>
      </div>
    </Layout>
  );
}

export default DriverList;
