package com.example.qltaxi.dto;

public class DriverDetailResponse {
    private Long id;
    private String username;
    private String phone;
    private String status;
    private Double latitude;
    private Double longitude;
    private VehicleSummary assignedVehicle;

    public static class VehicleSummary {
        private Long id;
        private String plate;
        private String model;
        private String status;

        public VehicleSummary() {}

        public VehicleSummary(Long id, String plate, String model, String status) {
            this.id = id;
            this.plate = plate;
            this.model = model;
            this.status = status;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getPlate() {
            return plate;
        }

        public void setPlate(String plate) {
            this.plate = plate;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public DriverDetailResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public VehicleSummary getAssignedVehicle() {
        return assignedVehicle;
    }

    public void setAssignedVehicle(VehicleSummary assignedVehicle) {
        this.assignedVehicle = assignedVehicle;
    }
}

