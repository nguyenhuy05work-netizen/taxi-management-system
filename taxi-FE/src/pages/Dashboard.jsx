import React, { useEffect, useState } from "react";
import Layout from "../components/Layout";
import { useNavigate } from "react-router-dom";
import { Users, Car, Map, DollarSign } from "lucide-react";
import { getDashboardSnapshot } from "../services/statsService";
import { getApiErrorMessage } from "../services/api";
import Loading from "../components/Loading";

const StatCard = ({ title, value, Icon }) => {
  return (
    <div className="card hover">
      <div>
        <p className="card-title">{title}</p>
        <h2>{value}</h2>
      </div>
      <Icon className="card-icon" />
    </div>
  );
};

function Dashboard() {
  const navigate = useNavigate();
  const [snap, setSnap] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const { data } = await getDashboardSnapshot();
        if (!cancelled) {
          setSnap(data);
        }
      } catch (e) {
        if (!cancelled) {
          setError(getApiErrorMessage(e));
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    })();
    return () => {
      cancelled = true;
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
      </Layout>
    );
  }

  const recentTrips = snap?.recentTrips ?? [];
  const drivers = snap?.drivers ?? [];
  const activities = snap?.activities ?? [];

  return (
    <Layout>
      <div className="dashboard">
        <p className="page-lead">Live snapshot of your fleet today.</p>

        <div className="grid">
          <StatCard
            title="Drivers Online"
            value={snap?.driversOnline ?? 0}
            Icon={Users}
          />
          <StatCard
            title="Vehicles Available"
            value={snap?.vehiclesAvailable ?? 0}
            Icon={Car}
          />
          <StatCard
            title="Active Trips"
            value={snap?.activeTrips ?? 0}
            Icon={Map}
          />
          <StatCard
            title="Revenue Today"
            value={snap?.revenueToday ?? "$0"}
            Icon={DollarSign}
          />
        </div>

        <div className="dashboard-grid">
          <div className="left">
            <div className="card">
              <h2>Live Activity</h2>
              <div className="activity-list">
                {activities.length === 0 ? (
                  <p className="activity-item">No activity yet.</p>
                ) : (
                  activities.map((a, i) => (
                    <p key={i} className="activity-item">
                      {a}
                    </p>
                  ))
                )}
              </div>
            </div>

            <div className="card">
              <h2>Quick actions</h2>
              <div className="quick-actions">
                <button type="button" onClick={() => navigate("/add-driver")}>
                  + Add Driver
                </button>
                <button type="button" onClick={() => navigate("/add-vehicle")}>
                  + Add Vehicle
                </button>
                <button type="button" onClick={() => navigate("/statistics")}>
                  View Statistics
                </button>
              </div>
            </div>
          </div>

          <div className="right">
            <div className="card">
              <h2>Recent Trips</h2>
              <ul className="trip-list">
                {recentTrips.length === 0 ? (
                  <li>No trips yet</li>
                ) : (
                  recentTrips.map((trip) => (
                    <li key={trip.id}>
                      {trip.user} —
                      <span
                        className={`status ${String(trip.status || "")
                          .toLowerCase()
                          .replace(/\s+/g, "-")}`}
                      >
                        {trip.status}
                      </span>
                    </li>
                  ))
                )}
              </ul>
            </div>

            <div className="card">
              <h2>Drivers</h2>
              <ul className="driver-list">
                {drivers.length === 0 ? (
                  <li>No drivers</li>
                ) : (
                  drivers.map((d, i) => (
                    <li key={i}>
                      {d.name} —
                      <span className={`status ${d.status}`}>{d.status}</span>
                    </li>
                  ))
                )}
              </ul>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
}

export default Dashboard;
