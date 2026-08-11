package com.example.qltaxi.dto;

import java.math.BigDecimal;
import java.util.List;

public class StatisticsSnapshot {
    private long totalDrivers;
    private long totalVehicles;
    private long tripsToday;
    private String totalRevenueFormatted;
    private List<WeeklyPoint> weeklyTrips;
    private DriverCountSnapshot driverStats;
    private VehicleCountSnapshot vehicleStats;
    private List<RecentTripRow> recentTrips;

    public long getTotalDrivers() {
        return totalDrivers;
    }

    public void setTotalDrivers(long totalDrivers) {
        this.totalDrivers = totalDrivers;
    }

    public long getTotalVehicles() {
        return totalVehicles;
    }

    public void setTotalVehicles(long totalVehicles) {
        this.totalVehicles = totalVehicles;
    }

    public long getTripsToday() {
        return tripsToday;
    }

    public void setTripsToday(long tripsToday) {
        this.tripsToday = tripsToday;
    }

    public String getTotalRevenueFormatted() {
        return totalRevenueFormatted;
    }

    public void setTotalRevenueFormatted(String totalRevenueFormatted) {
        this.totalRevenueFormatted = totalRevenueFormatted;
    }

    public List<WeeklyPoint> getWeeklyTrips() {
        return weeklyTrips;
    }

    public void setWeeklyTrips(List<WeeklyPoint> weeklyTrips) {
        this.weeklyTrips = weeklyTrips;
    }

    public DriverCountSnapshot getDriverStats() {
        return driverStats;
    }

    public void setDriverStats(DriverCountSnapshot driverStats) {
        this.driverStats = driverStats;
    }

    public VehicleCountSnapshot getVehicleStats() {
        return vehicleStats;
    }

    public void setVehicleStats(VehicleCountSnapshot vehicleStats) {
        this.vehicleStats = vehicleStats;
    }

    public List<RecentTripRow> getRecentTrips() {
        return recentTrips;
    }

    public void setRecentTrips(List<RecentTripRow> recentTrips) {
        this.recentTrips = recentTrips;
    }

    public static class WeeklyPoint {
        private String name;
        private long trips;
        private BigDecimal revenue;

        public WeeklyPoint() {}

        public WeeklyPoint(String name, long trips, BigDecimal revenue) {
            this.name = name;
            this.trips = trips;
            this.revenue = revenue;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public long getTrips() {
            return trips;
        }

        public void setTrips(long trips) {
            this.trips = trips;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }

        public void setRevenue(BigDecimal revenue) {
            this.revenue = revenue;
        }
    }

    public static class DriverCountSnapshot {
        private long online;
        private long offline;

        public long getOnline() {
            return online;
        }

        public void setOnline(long online) {
            this.online = online;
        }

        public long getOffline() {
            return offline;
        }

        public void setOffline(long offline) {
            this.offline = offline;
        }
    }

    public static class VehicleCountSnapshot {
        private long available;
        private long busy;

        public long getAvailable() {
            return available;
        }

        public void setAvailable(long available) {
            this.available = available;
        }

        public long getBusy() {
            return busy;
        }

        public void setBusy(long busy) {
            this.busy = busy;
        }
    }

    public static class RecentTripRow {
        private Long id;
        private String customer;
        private String driver;
        private String price;

        public RecentTripRow() {}

        public RecentTripRow(Long id, String customer, String driver, String price) {
            this.id = id;
            this.customer = customer;
            this.driver = driver;
            this.price = price;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCustomer() {
            return customer;
        }

        public void setCustomer(String customer) {
            this.customer = customer;
        }

        public String getDriver() {
            return driver;
        }

        public void setDriver(String driver) {
            this.driver = driver;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }
    }
}
