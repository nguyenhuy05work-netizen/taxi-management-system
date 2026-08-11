package com.example.qltaxi.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.customer.Customer;
import com.example.qltaxi.customer.CustomerRepository;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public Payment pay(Long tripId) {
        User currentUser = getCurrentUser();
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến xe"));
        validatePayPermission(currentUser, trip);
        if (trip.getStatus() != TripStatus.COMPLETED) {
            throw new RuntimeException("Chỉ thanh toán khi chuyến đã hoàn thành");
        }

        Payment payment = paymentRepository.findByTripId(tripId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy payment"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException("Đã thanh toán rồi");
        }

        payment.setStatus(PaymentStatus.SUCCESS);

        return paymentRepository.save(payment);
    }

    private User getCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }

    private void validatePayPermission(User currentUser, Trip trip) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (currentUser.getRole() != Role.CUSTOMER) {
            throw new RuntimeException("Chỉ khách hàng hoặc admin mới được thanh toán");
        }
        Customer customer = customerRepository.findByUserUsername(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
        if (trip.getCustomer() == null || !trip.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Bạn không có quyền thanh toán chuyến này");
        }
    }
}
