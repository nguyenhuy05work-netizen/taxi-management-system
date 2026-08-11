package com.example.qltaxi.trip;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.customer.Customer;
import com.example.qltaxi.customer.CustomerRepository;
import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.dto.AssignTripRequest;
import com.example.qltaxi.dto.TripRequest;
import com.example.qltaxi.dto.TripResponse;
import com.example.qltaxi.payment.Payment;
import com.example.qltaxi.payment.PaymentRepository;
import com.example.qltaxi.payment.PaymentStatus;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;

@Service("mgmtTripService")
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public List<TripResponse> findAll() {
        User currentUser = getCurrentUser();
        List<Trip> trips = tripRepository.findAll();
        if (currentUser.getRole() == Role.CUSTOMER) {
            Customer customer = customerRepository.findByUserUsername(currentUser.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
            trips = trips.stream()
                    .filter(t -> t.getCustomer() != null && t.getCustomer().getId().equals(customer.getId()))
                    .toList();
        } else if (currentUser.getRole() == Role.DRIVER) {
            Driver driver = driverRepository.findByUserUsername(currentUser.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài xế"));
            trips = trips.stream()
                    .filter(t -> t.getDriver() != null && t.getDriver().getId().equals(driver.getId()))
                    .toList();
        }
        return trips.stream().map(this::toResponse).toList();
    }

    public TripResponse getById(Long id) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateTripReadPermission(t);
        return toResponse(t);
    }

    @Transactional
    public TripResponse create(TripRequest req) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.CUSTOMER) {
            throw new RuntimeException("Chỉ khách hàng mới được tạo chuyến");
        }
        validateTripAddresses(req);

        Trip t = new Trip();
        t.setPickup(req.getPickup().trim());
        t.setDestination(req.getDestination().trim());
        t.setTripTime(req.getTripTime() != null ? req.getTripTime().trim() : "09:00");
        t.setStatus(TripStatus.PENDING);
        t.setPrice(req.getPrice() != null ? req.getPrice() : BigDecimal.ZERO);

        Customer customer = customerRepository.findByUserUsername(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
        t.setCustomer(customer);

        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse update(Long id, TripRequest req) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateTripWritePermissionForCustomer(t);
        if (t.getStatus() != TripStatus.PENDING) {
            throw new RuntimeException("Chỉ cập nhật được chuyến đang chờ");
        }
        validateTripAddresses(req);
        t.setPickup(req.getPickup().trim());
        t.setDestination(req.getDestination().trim());
        if (req.getTripTime() != null && !req.getTripTime().isBlank()) {
            t.setTripTime(req.getTripTime().trim());
        }
        if (req.getPrice() != null) {
            t.setPrice(req.getPrice());
        }
        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse assign(Long id, AssignTripRequest req) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        if (t.getStatus() != TripStatus.PENDING) {
            throw new RuntimeException("Chỉ gán tài xế khi chuyến đang chờ");
        }
        Driver d = resolveAssignedDriver(req.getDriverId());
        t.setDriver(d);
        t.setStatus(TripStatus.ACCEPTED);
        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse start(Long id) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateDriverTripOwnership(t);
        if (t.getStatus() != TripStatus.ACCEPTED) {
            throw new RuntimeException("Chỉ bắt đầu khi chuyến đã được nhận");
        }
        t.setStatus(TripStatus.PICKUP);
        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse pickup(Long id) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateDriverTripOwnership(t);
        if (t.getStatus() != TripStatus.PICKUP) {
            throw new RuntimeException("Chỉ đón khách khi tài xế đã bắt đầu chuyến");
        }
        t.setStatus(TripStatus.IN_PROGRESS);
        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse cancel(Long id) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateTripWritePermissionForCustomer(t);
        if (t.getStatus() == TripStatus.CANCELLED) {
            return toResponse(t);
        }
        if (t.getStatus() != TripStatus.PENDING && t.getStatus() != TripStatus.ACCEPTED) {
            throw new RuntimeException("Chỉ hủy được chuyến đang chờ hoặc đã nhận");
        }
        t.setStatus(TripStatus.CANCELLED);
        return toResponse(tripRepository.save(t));
    }

    @Transactional
    public TripResponse complete(Long id) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến"));
        validateDriverTripOwnership(t);
        if (t.getStatus() != TripStatus.IN_PROGRESS) {
            throw new RuntimeException("Chỉ hoàn thành được chuyến đang chạy");
        }
        t.setStatus(TripStatus.COMPLETED);
        t.setCompletedAt(LocalDateTime.now());
        Trip savedTrip = tripRepository.save(t);

        paymentRepository.findByTripId(savedTrip.getId()).orElseGet(() -> {
            Payment payment = new Payment();
            payment.setTrip(savedTrip);
            payment.setAmount(savedTrip.getPrice() != null ? savedTrip.getPrice().doubleValue() : 0D);
            payment.setStatus(PaymentStatus.PENDING);
            payment.setMethod("CASH");
            payment.setCreatedAt(LocalDateTime.now());
            return paymentRepository.save(payment);
        });

        return toResponse(savedTrip);
    }

    public void delete(Long id) {
        if (!tripRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy chuyến");
        }
        tripRepository.deleteById(id);
    }

    private User getCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }

    private void validateTripReadPermission(Trip trip) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (currentUser.getRole() == Role.DRIVER) {
            Driver currentDriver = driverRepository.findByUserUsername(currentUser.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài xế"));
            if (trip.getDriver() == null || !trip.getDriver().getId().equals(currentDriver.getId())) {
                throw new RuntimeException("Bạn không có quyền xem chuyến này");
            }
            return;
        }
        if (currentUser.getRole() == Role.CUSTOMER) {
            Customer currentCustomer = customerRepository.findByUserUsername(currentUser.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
            if (trip.getCustomer() == null || !trip.getCustomer().getId().equals(currentCustomer.getId())) {
                throw new RuntimeException("Bạn không có quyền xem chuyến này");
            }
        }
    }

    private void validateTripWritePermissionForCustomer(Trip trip) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.CUSTOMER) {
            throw new RuntimeException("Chỉ khách hàng mới được thao tác");
        }
        Customer currentCustomer = customerRepository.findByUserUsername(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
        if (trip.getCustomer() == null || !trip.getCustomer().getId().equals(currentCustomer.getId())) {
            throw new RuntimeException("Bạn không có quyền thao tác chuyến này");
        }
    }

    private void validateDriverTripOwnership(Trip trip) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.DRIVER) {
            throw new RuntimeException("Chỉ tài xế mới được thao tác");
        }
        Driver currentDriver = driverRepository.findByUserUsername(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài xế"));
        if (trip.getDriver() == null || !trip.getDriver().getId().equals(currentDriver.getId())) {
            throw new RuntimeException("Chuyến chưa được gán cho tài xế hiện tại");
        }
    }

    private Driver resolveAssignedDriver(Long requestedDriverId) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.DRIVER) {
            throw new RuntimeException("Chỉ tài xế mới được nhận chuyến");
        }
        Driver currentDriver = driverRepository.findByUserUsername(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài xế"));
        if (requestedDriverId != null && !requestedDriverId.equals(currentDriver.getId())) {
            throw new RuntimeException("Tài xế chỉ được nhận chuyến cho chính mình");
        }
        return currentDriver;
    }

    private void validateTripAddresses(TripRequest req) {
        if (req.getPickup() == null || req.getPickup().isBlank()) {
            throw new RuntimeException("Điểm đón không được để trống");
        }
        if (req.getDestination() == null || req.getDestination().isBlank()) {
            throw new RuntimeException("Điểm đến không được để trống");
        }
    }

    private TripResponse toResponse(Trip t) {
        TripResponse r = new TripResponse();
        r.setId(t.getId());
        r.setPickup(t.getPickup());
        r.setDestination(t.getDestination());
        r.setTripTime(t.getTripTime());
        r.setStatus(t.getStatus() != null ? t.getStatus().name() : TripStatus.PENDING.name());
        if (t.getDriver() != null) {
            r.setDriverId(t.getDriver().getId());
            r.setDriverName(t.getDriver().getName());
        }
        if (t.getCustomer() != null) {
            r.setCustomerId(t.getCustomer().getId());
            r.setCustomerName(t.getCustomer().getName());
        }
        r.setPrice(t.getPrice());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
