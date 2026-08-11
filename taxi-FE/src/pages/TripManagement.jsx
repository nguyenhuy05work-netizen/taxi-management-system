import React, { useState, useEffect, useCallback } from "react";
import Layout from "../components/Layout";
import { getTrips } from "../services/tripService";
import { getApiErrorMessage } from "../services/api";
import Loading from "../components/Loading";

const STATUS_LABEL = {
  PENDING: "Pending",
  ACCEPTED: "Accepted",
  PICKUP: "Pickup",
  IN_PROGRESS: "In progress",
  CANCELLED: "Cancelled",
  COMPLETED: "Completed"
};

const STATUS_CLASS = {
  PENDING: "pending",
  ACCEPTED: "accepted",
  PICKUP: "ongoing",
  IN_PROGRESS: "ongoing",
  CANCELLED: "cancelled",
  COMPLETED: "completed"
};

function TripManagement() {
  const [trips, setTrips] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    setError("");
    try {
      const tripsRes = await getTrips();
      setTrips(tripsRes.data || []);
    } catch (e) {
      setError(getApiErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filteredTrips = trips.filter(
    (trip) =>
      (trip.pickup || "").toLowerCase().includes(search.toLowerCase()) ||
      (trip.destination || "").toLowerCase().includes(search.toLowerCase())
  );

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
      <div className="trip-page">
        <div className="page-header">
          <h2>Trip management</h2>
          <input
            type="text"
            placeholder="Search pickup / destination..."
            className="search-input"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>

        <div className="table-container">
          <table className="modern-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Pickup</th>
                <th>Destination</th>
                <th>Time</th>
                <th>Driver</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {filteredTrips.map((trip) => (
                <tr key={trip.id}>
                  <td>#{trip.id}</td>
                  <td>{trip.pickup}</td>
                  <td>{trip.destination}</td>
                  <td>{trip.tripTime}</td>

                  <td>
                    {trip.driverName ? (
                      <strong>{trip.driverName}</strong>
                    ) : (
                      <span className="empty-driver">Chưa gán</span>
                    )}
                  </td>

                  <td>
                    <span
                      className={`trip-status ${
                        STATUS_CLASS[trip.status] || "pending"
                      }`}
                    >
                      {STATUS_LABEL[trip.status] || trip.status}
                    </span>
                  </td>
                </tr>
              ))}

              {filteredTrips.length === 0 && (
                <tr>
                  <td colSpan="6" className="empty">
                    No trips found
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </Layout>
  );
}

export default TripManagement;
