package com.example.qltaxi.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.driver.DriverStatus;
import com.example.qltaxi.dto.DashboardSnapshot;
import com.example.qltaxi.dto.DashboardSnapshot.DashboardDriverRow;
import com.example.qltaxi.dto.DashboardSnapshot.DashboardRecentTrip;
import com.example.qltaxi.dto.StatisticsSnapshot;
import com.example.qltaxi.dto.StatisticsSnapshot.DriverCountSnapshot;
import com.example.qltaxi.dto.StatisticsSnapshot.RecentTripRow;
import com.example.qltaxi.dto.StatisticsSnapshot.VehicleCountSnapshot;
import com.example.qltaxi.dto.StatisticsSnapshot.WeeklyPoint;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.vehicle.Vehicle;
import com.example.qltaxi.vehicle.VehicleRepository;
import com.example.qltaxi.vehicle.VehicleStatus;

@Service
public class StatsService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private TripRepository tripRepository;

    public DashboardSnapshot dashboard() {
        DashboardSnapshot d = new DashboardSnapshot();
        long onlineDrivers = driverRepository.findAll().stream()
                .filter(dr -> dr.getStatus() == DriverStatus.AVAILABLE
                        || dr.getStatus() == DriverStatus.ONLINE
                        || dr.getStatus() == DriverStatus.BUSY)
                .count();
        d.setDriversOnline(onlineDrivers);
        long availV = vehicleRepository.findAll().stream()
                .filter(v -> v.getStatus() == VehicleStatus.AVAILABLE)
                .count();
        d.setVehiclesAvailable(availV);
        long active = tripRepository.countByStatusIn(List.of(TripStatus.PENDING, TripStatus.ACCEPTED));
        d.setActiveTrips(active);

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        BigDecimal revenue = tripRepository.findAll().stream()
                .filter(t -> t.getStatus() == TripStatus.COMPLETED)
                .filter(t -> t.getCompletedAt() != null
                        && !t.getCompletedAt().isBefore(start)
                        && t.getCompletedAt().isBefore(end))
                .map(t -> safePrice(t.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        d.setRevenueToday(formatMoney(revenue));

        List<Trip> recent = tripRepository.findTop10ByOrderByCreatedAtDesc();
        List<String> activities = new ArrayList<>();
        for (Trip t : recent.stream().limit(6).toList()) {
            String cust = safeCustomerName(t);
            activities.add(String.format(
                    Locale.ENGLISH,
                    "Trip #%d: %s → %s (%s) — %s",
                    t.getId(),
                    t.getPickup(),
                    t.getDestination(),
                    cust,
                    labelTrip(t.getStatus())));
        }
        d.setActivities(activities.isEmpty() ? List.of("Chưa có hoạt động gần đây.") : activities);

        List<DashboardRecentTrip> recentTrips = tripRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(t -> {
                    String user = safeCustomerName(t);
                    return new DashboardRecentTrip(t.getId(), user, dashboardStatusLabel(t.getStatus()));
                })
                .toList();
        d.setRecentTrips(recentTrips);

        List<DashboardDriverRow> rows = driverRepository.findAll().stream()
                .sorted(Comparator.comparing(Driver::getId).reversed())
                .limit(8)
                .map(dr -> new DashboardDriverRow(dr.getName(), uiDriverStatus(dr.getStatus())))
                .toList();
        d.setDrivers(rows);

        return d;
    }

    public StatisticsSnapshot fullStatistics() {
        StatisticsSnapshot s = new StatisticsSnapshot();
        List<Driver> allDrivers = driverRepository.findAll();
        s.setTotalDrivers(allDrivers.size());
        s.setTotalVehicles(vehicleRepository.count());

        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = today.plusDays(1).atStartOfDay();
        long tripsToday = tripRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(dayStart, dayEnd);
        s.setTripsToday(tripsToday);

        BigDecimal totalRev = tripRepository.findAll().stream()
                .filter(t -> t.getStatus() == TripStatus.COMPLETED)
                .map(t -> safePrice(t.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        s.setTotalRevenueFormatted(formatMoney(totalRev));

        DriverCountSnapshot ds = new DriverCountSnapshot();
        ds.setOnline(allDrivers.stream()
                .filter(dr -> dr.getStatus() == DriverStatus.AVAILABLE
                        || dr.getStatus() == DriverStatus.ONLINE
                        || dr.getStatus() == DriverStatus.BUSY)
                .count());
        ds.setOffline(allDrivers.stream().filter(dr -> dr.getStatus() == DriverStatus.OFFLINE).count());
        s.setDriverStats(ds);

        List<Vehicle> veh = vehicleRepository.findAll();
        VehicleCountSnapshot vs = new VehicleCountSnapshot();
        vs.setAvailable(veh.stream().filter(v -> v.getStatus() == VehicleStatus.AVAILABLE).count());
        vs.setBusy(veh.stream().filter(v -> v.getStatus() == VehicleStatus.BUSY).count());
        s.setVehicleStats(vs);

        List<WeeklyPoint> weekly = buildWeeklyPoints();
        s.setWeeklyTrips(weekly);

        List<RecentTripRow> recent = tripRepository.findAll().stream()
                .sorted(Comparator.comparing(Trip::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .limit(12)
                .map(t -> new RecentTripRow(
                        t.getId(),
                        safeCustomerName(t),
                        safeDriverName(t),
                        formatMoney(safePrice(t.getPrice()))))
                .toList();
        s.setRecentTrips(recent);

        return s;
    }

    private List<WeeklyPoint> buildWeeklyPoints() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);
        List<Trip> trips = tripRepository.findAll().stream()
                .filter(t -> t.getCreatedAt() != null)
                .filter(t -> !t.getCreatedAt().toLocalDate().isBefore(start)
                        && !t.getCreatedAt().toLocalDate().isAfter(end))
                .toList();

        Map<LocalDate, List<Trip>> byDay = trips.stream()
                .collect(Collectors.groupingBy(t -> t.getCreatedAt().toLocalDate()));

        List<WeeklyPoint> points = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            List<Trip> dayTrips = byDay.getOrDefault(d, List.of());
            long count = dayTrips.size();
            BigDecimal rev = dayTrips.stream()
                    .filter(t -> t.getStatus() == TripStatus.COMPLETED)
                    .map(t -> safePrice(t.getPrice()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            String label = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(new WeeklyPoint(label, count, rev));
        }
        return points;
    }

    private static String uiDriverStatus(DriverStatus st) {
        if (st == null) {
            return "offline";
        }
        return switch (st) {
            case AVAILABLE -> "online";
            case ONLINE -> "online";
            case BUSY -> "busy";
            case OFFLINE -> "offline";
        };
    }

    private static String dashboardStatusLabel(TripStatus st) {
        if (st == null) {
            return "Pending";
        }
        return switch (st) {
            case PENDING -> "Pending";
            case ACCEPTED -> "Accepted";
            case PICKUP -> "Pickup";
            case IN_PROGRESS -> "In progress";
            case CANCELLED -> "Cancelled";
            case COMPLETED -> "Done";
        };
    }

    private static String labelTrip(TripStatus st) {
        return dashboardStatusLabel(st);
    }

    private static String formatMoney(BigDecimal v) {
        if (v == null) {
            return "$0";
        }
        return "$" + v.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    private static BigDecimal safePrice(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static String safeCustomerName(Trip t) {
        try {
            if (t != null && t.getCustomer() != null) {
                String name = t.getCustomer().getName();
                if (name != null && !name.isBlank()) {
                    return name;
                }
            }
        } catch (RuntimeException ignored) {
            // Keep dashboard/statistics alive even if DB has orphan records.
        }
        return "Khách lẻ";
    }

    private static String safeDriverName(Trip t) {
        try {
            if (t != null && t.getDriver() != null) {
                String name = t.getDriver().getName();
                if (name != null && !name.isBlank()) {
                    return name;
                }
            }
        } catch (RuntimeException ignored) {
            // Keep dashboard/statistics alive even if DB has orphan records.
        }
        return "—";
    }
}
