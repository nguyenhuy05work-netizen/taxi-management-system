package com.example.qltaxi.dto.Response;

import java.util.List;

public class PriceResponse {
    private double distance;
    private double duration; // thêm
    private String geometry; // thêm
    private List<VehicleOption> options;

    public static class VehicleOption {
        private String type;
        private double price;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public List<VehicleOption> getOptions() {
        return options;
    }

    public void setOptions(List<VehicleOption> options) {
        this.options = options;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public String getGeometry() {
        return geometry;
    }

    public void setGeometry(String geometry) {
        this.geometry = geometry;
    }

    
}
