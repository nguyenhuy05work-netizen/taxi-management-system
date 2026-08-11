package com.example.qltaxi.driver;

import com.example.qltaxi.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    private Long id;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    private DriverStatus status;

    private LocalDateTime createdAt;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Transient
    private String name;

    @Transient
    private String phone;

    @Transient
    private String licenseNumber;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = DriverStatus.OFFLINE;
        }
    }

    // ===== Getter / Setter =====
    public Long getId() {
        return id;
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

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getName() {
        if (name != null && !name.isBlank()) {
            return name;
        }
        try {
            return user != null ? user.getUsername() : null;
        } catch (RuntimeException ex) {
            return "Driver #" + (id != null ? id : "");
        }
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        if (phone != null && !phone.isBlank()) {
            return phone;
        }
        try {
            return user != null ? user.getPhone() : null;
        } catch (RuntimeException ex) {
            return "";
        }
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }


}