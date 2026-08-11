package com.example.qltaxi.dto;

public class VehicleResponse {
    private Long id;
    private String plate;
    private String model;
    private String status;
    private Long assignedDriverId;
    private String assignedDriverName;

    public VehicleResponse() {}

    public VehicleResponse(Long id, String plate, String model, String status, Long assignedDriverId,
            String assignedDriverName) {
        this.id = id;
        this.plate = plate;
        this.model = model;
        this.status = status;
        this.assignedDriverId = assignedDriverId;
        this.assignedDriverName = assignedDriverName;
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

    public Long getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(Long assignedDriverId) {
        this.assignedDriverId = assignedDriverId;
    }

    public String getAssignedDriverName() {
        return assignedDriverName;
    }

    public void setAssignedDriverName(String assignedDriverName) {
        this.assignedDriverName = assignedDriverName;
    }
}
