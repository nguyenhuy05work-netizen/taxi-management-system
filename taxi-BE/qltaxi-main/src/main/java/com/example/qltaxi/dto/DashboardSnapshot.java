package com.example.qltaxi.dto;

import java.util.List;

public class DashboardSnapshot {
    private long driversOnline;
    private long vehiclesAvailable;
    private long activeTrips;
    private String revenueToday;
    private List<String> activities;
    private List<DashboardRecentTrip> recentTrips;
    private List<DashboardDriverRow> drivers;

    public long getDriversOnline() {
        return driversOnline;
    }

    public void setDriversOnline(long driversOnline) {
        this.driversOnline = driversOnline;
    }

    public long getVehiclesAvailable() {
        return vehiclesAvailable;
    }

    public void setVehiclesAvailable(long vehiclesAvailable) {
        this.vehiclesAvailable = vehiclesAvailable;
    }

    public long getActiveTrips() {
        return activeTrips;
    }

    public void setActiveTrips(long activeTrips) {
        this.activeTrips = activeTrips;
    }

    public String getRevenueToday() {
        return revenueToday;
    }

    public void setRevenueToday(String revenueToday) {
        this.revenueToday = revenueToday;
    }

    public List<String> getActivities() {
        return activities;
    }

    public void setActivities(List<String> activities) {
        this.activities = activities;
    }

    public List<DashboardRecentTrip> getRecentTrips() {
        return recentTrips;
    }

    public void setRecentTrips(List<DashboardRecentTrip> recentTrips) {
        this.recentTrips = recentTrips;
    }

    public List<DashboardDriverRow> getDrivers() {
        return drivers;
    }

    public void setDrivers(List<DashboardDriverRow> drivers) {
        this.drivers = drivers;
    }

    public static class DashboardRecentTrip {
        private Long id;
        private String user;
        private String status;

        public DashboardRecentTrip() {}

        public DashboardRecentTrip(Long id, String user, String status) {
            this.id = id;
            this.user = user;
            this.status = status;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUser() {
            return user;
        }

        public void setUser(String user) {
            this.user = user;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class DashboardDriverRow {
        private String name;
        private String status;

        public DashboardDriverRow() {}

        public DashboardDriverRow(String name, String status) {
            this.name = name;
            this.status = status;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
