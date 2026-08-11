import React, { useEffect, useState } from "react";
import Layout from "../components/Layout";
import { Users, Car, Map, DollarSign } from "lucide-react";
import {
  BarChart,
  Bar,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer
} from "recharts";
import { getFullStatistics } from "../services/statsService";
import { getApiErrorMessage } from "../services/api";
import Loading from "../components/Loading";

const StatCard = ({ title, value, Icon }) => {
  return (
    <div className="card">
      <div>
        <p className="card-title">{title}</p>
        <h2>{value}</h2>
      </div>
      <Icon className="card-icon" />
    </div>
  );
};

function Statistics() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const { data: d } = await getFullStatistics();
        if (!cancelled) {
          setData(d);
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

  const weekly =
    (data?.weeklyTrips || []).map((w) => ({
      name: w.name,
      trips: w.trips,
      revenue: w.revenue != null ? Number(w.revenue) : 0
    })) || [];

  const driverStats = data?.driverStats || { online: 0, offline: 0 };
  const vehicleStats = data?.vehicleStats || { available: 0, busy: 0 };
  const recentTrips = data?.recentTrips || [];

  return (
    <Layout>
      <div className="dashboard">
        <h1 className="title">Statistics dashboard</h1>

        <div className="grid">
          <StatCard
            title="Total Drivers"
            value={data?.totalDrivers ?? 0}
            Icon={Users}
          />
          <StatCard
            title="Total Vehicles"
            value={data?.totalVehicles ?? 0}
            Icon={Car}
          />
          <StatCard
            title="Trips Today"
            value={data?.tripsToday ?? 0}
            Icon={Map}
          />
          <StatCard
            title="Revenue (completed)"
            value={data?.totalRevenueFormatted ?? "$0"}
            Icon={DollarSign}
          />
        </div>

        <div className="chart-grid">
          <div className="chart-container">
            <h3>Weekly trips</h3>
            <ResponsiveContainer width="100%" height={250}>
              <BarChart data={weekly}>
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="trips" />
              </BarChart>
            </ResponsiveContainer>
          </div>

          <div className="chart-container">
            <h3>Revenue</h3>
            <ResponsiveContainer width="100%" height={250}>
              <LineChart data={weekly}>
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Line type="monotone" dataKey="revenue" />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="stats-grid">
          <div className="small-card">
            <h4>Drivers</h4>
            <p>Online: {driverStats.online}</p>
            <p>Offline: {driverStats.offline}</p>
          </div>

          <div className="small-card">
            <h4>Vehicles</h4>
            <p>Available: {vehicleStats.available}</p>
            <p>Busy: {vehicleStats.busy}</p>
          </div>
        </div>

        <div className="table-container">
          <h3>Recent trips</h3>

          <table className="modern-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Customer</th>
                <th>Driver</th>
                <th>Price</th>
              </tr>
            </thead>

            <tbody>
              {recentTrips.length === 0 ? (
                <tr>
                  <td colSpan="4" className="empty">
                    No data
                  </td>
                </tr>
              ) : (
                recentTrips.map((trip) => (
                  <tr key={trip.id}>
                    <td>{trip.id}</td>
                    <td>{trip.customer}</td>
                    <td>{trip.driver}</td>
                    <td>{trip.price}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </Layout>
  );
}

export default Statistics;
