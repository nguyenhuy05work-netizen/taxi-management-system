package com.example.qltaxi.common.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.qltaxi.customer.Customer;
import com.example.qltaxi.customer.CustomerRepository;
import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.driver.DriverStatus;
import com.example.qltaxi.payment.Payment;
import com.example.qltaxi.payment.PaymentRepository;
import com.example.qltaxi.payment.PaymentStatus;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;
import com.example.qltaxi.vehicle.Vehicle;
import com.example.qltaxi.vehicle.VehicleRepository;
import com.example.qltaxi.vehicle.VehicleStatus;

@Component
@Profile("h2")
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        ensureAdminAccount();
        seedHanoiDemoData();
    }

    private void ensureAdminAccount() {
        if (userRepository.findByUsername("admin").isPresent()) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setPhone("0900000000");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }

    private void seedHanoiDemoData() {
        // Only seed once for H2 (in-memory DB will reset on restart anyway).
        if (tripRepository.count() > 0 || customerRepository.count() > 0 || driverRepository.count() > 0) {
            return;
        }

        // ===== Users + Customers (Hà Nội) =====
        Customer c1 = createCustomer("hn_khach_01", "0901000001", "Nguyễn Minh Anh", "minhanh.hn01@example.com");
        Customer c2 = createCustomer("hn_khach_02", "0901000002", "Trần Quang Huy", "quanghuy.hn02@example.com");
        Customer c3 = createCustomer("hn_khach_03", "0901000003", "Phạm Thu Trang", "thutrang.hn03@example.com");

        // ===== Users + Drivers (Hà Nội) =====
        Driver d1 = createDriver("hn_tx_01", "0902000001", DriverStatus.AVAILABLE, 21.028511, 105.804817); // Cầu Giấy
        Driver d2 = createDriver("hn_tx_02", "0902000002", DriverStatus.ONLINE, 21.033333, 105.850000);   // Hoàn Kiếm
        Driver d3 = createDriver("hn_tx_03", "0902000003", DriverStatus.BUSY, 21.036237, 105.790583);     // Tây Hồ

        // ===== Vehicles =====
        Vehicle v1 = createVehicle("30F-123.45", "Toyota Vios", VehicleStatus.AVAILABLE, d1);
        Vehicle v2 = createVehicle("29A-888.88", "Hyundai i10", VehicleStatus.AVAILABLE, d2);
        Vehicle v3 = createVehicle("30G-456.78", "Kia Morning", VehicleStatus.BUSY, d3);

        // ===== Trips (địa điểm nổi bật Hà Nội) =====
        Trip t1 = createTrip(
                c1, d2,
                "Hồ Gươm, Hoàn Kiếm, Hà Nội", 21.028511, 105.852020,
                "Văn Miếu - Quốc Tử Giám, Đống Đa, Hà Nội", 21.028762, 105.835454,
                TripStatus.COMPLETED, new BigDecimal("65000"), "08:20");
        t1.setCompletedAt(LocalDateTime.now().minusMinutes(25));

        Trip t2 = createTrip(
                c2, d1,
                "Keangnam Landmark 72, Nam Từ Liêm, Hà Nội", 21.016956, 105.784964,
                "Sân vận động Mỹ Đình, Nam Từ Liêm, Hà Nội", 21.023055, 105.764722,
                TripStatus.IN_PROGRESS, new BigDecimal("42000"), "17:10");

        Trip t3 = createTrip(
                c3, d3,
                "Hồ Tây (đường Thanh Niên), Ba Đình, Hà Nội", 21.046000, 105.835000,
                "Lăng Chủ tịch Hồ Chí Minh, Ba Đình, Hà Nội", 21.036700, 105.834200,
                TripStatus.ACCEPTED, new BigDecimal("38000"), "09:05");

        Trip t4 = createTrip(
                c1, null,
                "Bến xe Giáp Bát, Hoàng Mai, Hà Nội", 20.975600, 105.841400,
                "AEON Mall Long Biên, Long Biên, Hà Nội", 21.028900, 105.891600,
                TripStatus.PENDING, new BigDecimal("125000"), "19:45");
        t4.setRejectedDriverIds(d1.getId() + "," + d3.getId());

        Trip t5 = createTrip(
                c2, d2,
                "Ga Hà Nội, Hoàn Kiếm, Hà Nội", 21.025700, 105.841200,
                "Bệnh viện Bạch Mai, Đống Đa, Hà Nội", 21.000600, 105.841700,
                TripStatus.COMPLETED, new BigDecimal("55000"), "10:30");
        t5.setCompletedAt(LocalDateTime.now().minusMinutes(55));

        Trip t6 = createTrip(
                c3, d1,
                "Chợ Đồng Xuân, Hoàn Kiếm, Hà Nội", 21.037700, 105.851700,
                "Trung tâm Hội nghị Quốc gia, Nam Từ Liêm, Hà Nội", 21.006000, 105.793500,
                TripStatus.PICKUP, new BigDecimal("98000"), "14:15");

        Trip t7 = createTrip(
                c1, d3,
                "Royal City, Thanh Xuân, Hà Nội", 21.001900, 105.815200,
                "Times City, Hai Bà Trưng, Hà Nội", 20.995700, 105.868700,
                TripStatus.CANCELLED, new BigDecimal("0"), "21:05");

        Trip t8 = createTrip(
                c2, d2,
                "Sân bay Nội Bài, Sóc Sơn, Hà Nội", 21.218700, 105.804200,
                "Phố cổ Hà Nội, Hoàn Kiếm, Hà Nội", 21.035900, 105.853000,
                TripStatus.COMPLETED, new BigDecimal("285000"), "06:40");
        t8.setCompletedAt(LocalDateTime.now().minusHours(2));

        // ===== Payments (1-1 với Trip) =====
        createPayment(t1, 65000d, PaymentStatus.SUCCESS, "CASH");
        createPayment(t5, 55000d, PaymentStatus.SUCCESS, "MOMO");
        createPayment(t8, 285000d, PaymentStatus.SUCCESS, "VNPAY");

        // Make sure references are used (avoid unused warnings in some setups)
        List.of(v1, v2, v3);
        List.of(t1, t2, t3, t4, t5, t6, t7, t8);
    }

    private Customer createCustomer(String username, String phone, String fullName, String email) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode("password123"));
        u.setPhone(phone);
        u.setRole(Role.CUSTOMER);
        u = userRepository.save(u);

        Customer c = new Customer();
        c.setUser(u);
        c.setFullName(fullName);
        c.setEmail(email);
        return customerRepository.save(c);
    }

    private Driver createDriver(String username, String phone, DriverStatus status, double lat, double lng) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode("password123"));
        u.setPhone(phone);
        u.setRole(Role.DRIVER);
        u = userRepository.save(u);

        Driver d = new Driver();
        d.setUser(u);
        d.setStatus(status);
        d.setLatitude(lat);
        d.setLongitude(lng);
        return driverRepository.save(d);
    }

    private Vehicle createVehicle(String plate, String model, VehicleStatus status, Driver assignedDriver) {
        Vehicle v = new Vehicle();
        v.setPlate(plate);
        v.setModel(model);
        v.setStatus(status);
        v.setAssignedDriver(assignedDriver);
        return vehicleRepository.save(v);
    }

    private Trip createTrip(
            Customer customer,
            Driver driver,
            String pickupAddress, double pickupLat, double pickupLng,
            String dropoffAddress, double dropoffLat, double dropoffLng,
            TripStatus status,
            BigDecimal price,
            String tripTime) {
        Trip t = new Trip();
        t.setCustomer(customer);
        t.setDriver(driver);
        t.setPickupAddress(pickupAddress);
        t.setPickupLatitude(pickupLat);
        t.setPickupLongitude(pickupLng);
        t.setDropoffAddress(dropoffAddress);
        t.setDropoffLatitude(dropoffLat);
        t.setDropoffLongitude(dropoffLng);
        t.setStatus(status);
        t.setPrice(price);
        t.setTripTime(tripTime);
        return tripRepository.save(t);
    }

    private Payment createPayment(Trip trip, double amount, PaymentStatus status, String method) {
        Payment p = new Payment();
        p.setTrip(trip);
        p.setAmount(amount);
        p.setStatus(status);
        p.setMethod(method);
        p.setCreatedAt(LocalDateTime.now().minusMinutes(10));
        return paymentRepository.save(p);
    }

}
