package com.example.qltaxi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AssignTripRequest {
    @NotNull(message = "Thiếu driverId")
    @Positive(message = "driverId không hợp lệ")
    private Long driverId;

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }
}
