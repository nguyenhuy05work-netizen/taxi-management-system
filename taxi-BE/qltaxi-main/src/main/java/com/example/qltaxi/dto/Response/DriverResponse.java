package com.example.qltaxi.dto.Response;

import com.example.qltaxi.driver.DriverStatus;

public class DriverResponse {
    private Long id;
    private Double latitude;
    private Double longitude;
    private DriverStatus status;

    private UserInfo user;
    private VehicleInfo vehicle;

    // ===== INNER CLASS =====
    public static class UserInfo {
        private String username;
        private String fullName;
        private String phone;

        // getter/setter
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class VehicleInfo {
        private String licensePlate;
        private String type;

        public String getLicensePlate() { return licensePlate; }
        public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    // ===== getter/setter =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public DriverStatus getStatus() { return status; }
    public void setStatus(DriverStatus status) { this.status = status; }

    public UserInfo getUser() { return user; }
    public void setUser(UserInfo user) { this.user = user; }

    public VehicleInfo getVehicle() { return vehicle; }
    public void setVehicle(VehicleInfo vehicle) { this.vehicle = vehicle; }
}
