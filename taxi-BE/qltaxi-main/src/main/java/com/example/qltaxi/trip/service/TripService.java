package com.example.qltaxi.trip.service;

import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.driver.DriverStatus;
import com.example.qltaxi.payment.Payment;
import com.example.qltaxi.payment.PaymentRepository;
import com.example.qltaxi.payment.PaymentStatus;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.customer.Customer;
import com.example.qltaxi.customer.CustomerRepository;
import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service("tripAppService")
public class TripService {

@Autowired
private TripRepository tripRepository;

@Autowired
private CustomerRepository customerRepository;

@Autowired
private UserRepository userRepository;

@Autowired
private DriverRepository driverRepository;

@Autowired
private PaymentRepository paymentRepository;

// ================= CREATE TRIP =================
public Trip createTrip(Trip trip) {

    String username = SecurityUtil.getCurrentUsername();

    User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User không tồn tại"));

    if (user.getRole() != Role.CUSTOMER) {
        throw new RuntimeException("Chỉ CUSTOMER mới được tạo trip");
    }

    Customer customer = customerRepository
            .findByUserUsername(user.getUsername())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy customer"));

    trip.setCustomer(customer);
    trip.setCreatedAt(LocalDateTime.now());
    trip.setStatus(TripStatus.PENDING);

    // 🔥 QUAN TRỌNG: KHÔNG assign driver
    trip.setDriver(null);

    return tripRepository.save(trip);
}

// ================= ACCEPT =================
public Trip acceptTrip(Long id) {

    String username = SecurityUtil.getCurrentUsername();

    Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Trip không tồn tại"));

    if (trip.getStatus() != TripStatus.PENDING) {
        throw new RuntimeException("Trip không còn khả dụng");
    }

    // 🔥 lấy driver hiện tại
    Driver driver = driverRepository.findByUserUsername(username)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

    // 🔥 chống 2 driver nhận cùng lúc
    if (trip.getDriver() != null) {
        throw new RuntimeException("Trip đã có tài xế");
    }

    // 🔥 check ONLINE
    if (driver.getStatus() != DriverStatus.ONLINE) {
        throw new RuntimeException("Driver phải ONLINE");
    }

    trip.setDriver(driver);
    trip.setStatus(TripStatus.ACCEPTED);

    return tripRepository.save(trip);
}

// ================= CUSTOMER VIEW =================
public List<Trip> getMyCustomerTrips() {

    String username = SecurityUtil.getCurrentUsername();

    return tripRepository.findByCustomerUserUsernameAndStatusIn(
            username,
            List.of(
                    TripStatus.PENDING,
                    TripStatus.ACCEPTED,
                    TripStatus.IN_PROGRESS
            )
    );
}

// ================= CUSTOMER CANCEL =================
public Trip cancelTrip(Long id) {

    Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Trip not found"));

    if (trip.getStatus() != TripStatus.PENDING) {
        throw new RuntimeException("Chỉ hủy được khi đang PENDING");
    }

    trip.setStatus(TripStatus.CANCELLED);

    return tripRepository.save(trip);
}

// ================= START =================
public Trip startTrip(Long id) {
    Trip trip = tripRepository.findById(id).orElseThrow();

    trip.setStatus(TripStatus.PICKUP); // 

    return tripRepository.save(trip);
}
//PICKUP: tài xế đã đến điểm đón, đang chờ khách lên xe
public Trip pickupTrip(Long id) {
    Trip trip = tripRepository.findById(id).orElseThrow();

    trip.setStatus(TripStatus.IN_PROGRESS);

    return tripRepository.save(trip);
}

// ================= COMPLETE =================
public Trip completeTrip(Long id) {

    Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Trip không tồn tại"));

    if (trip.getStatus() != TripStatus.IN_PROGRESS) {
        throw new RuntimeException("Trip chưa bắt đầu");
    }

    // Ensure DB has data needed for web statistics.
    // (Dashboard revenue reads from Trip.price and Trip.completedAt)
    double fare = calculateFare(trip);
    trip.setPrice(BigDecimal.valueOf(fare));
    trip.setStatus(TripStatus.COMPLETED);
    trip.setCompletedAt(LocalDateTime.now());

    Trip savedTrip = tripRepository.save(trip);

    // 🔥 tạo payment
    Payment payment = new Payment();
    payment.setTrip(savedTrip);
    payment.setAmount(fare);
    payment.setStatus(PaymentStatus.PENDING);
    payment.setMethod("CASH");
    payment.setCreatedAt(LocalDateTime.now());

    paymentRepository.save(payment);

    return savedTrip;
}

// ================= DRIVER VIEW =================
public List<Trip> getMyTrips() {

    String username = SecurityUtil.getCurrentUsername();

    return tripRepository.findByDriverUserUsernameAndStatusIn(
            username,
            List.of(
                    TripStatus.ACCEPTED,
                    TripStatus.IN_PROGRESS
            )
    );
}

private double calculateFare(Trip trip) {

    double lat1 = trip.getPickupLatitude();
    double lng1 = trip.getPickupLongitude();
    double lat2 = trip.getDropoffLatitude();
    double lng2 = trip.getDropoffLongitude();

    double distance = Math.sqrt(
            Math.pow(lat2 - lat1, 2) +
            Math.pow(lng2 - lng1, 2)
    );

    return distance * 100000;
}
public Trip rejectTrip(Long id) {

    String username = SecurityUtil.getCurrentUsername();

    Driver driver = driverRepository.findByUserUsername(username)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

    Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Trip không tồn tại"));

    if (trip.getStatus() != TripStatus.PENDING) {
        throw new RuntimeException("Chỉ reject khi PENDING");
    }

    // 🔥 xử lý list reject
    String rejected = trip.getRejectedDriverIds();

    if (rejected == null || rejected.isEmpty()) {
        trip.setRejectedDriverIds(driver.getId().toString());
    } else {
        // tránh trùng
        if (!rejected.contains(driver.getId().toString())) {
            trip.setRejectedDriverIds(rejected + "," + driver.getId());
        }
    }

    return tripRepository.save(trip);
}

}
