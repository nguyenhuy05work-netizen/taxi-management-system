package com.example.qltaxi.stats;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qltaxi.dto.DashboardSnapshot;
import com.example.qltaxi.dto.StatisticsSnapshot;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    public DashboardSnapshot dashboard() {
        return statsService.dashboard();
    }

    @GetMapping("/full")
    public StatisticsSnapshot full() {
        return statsService.fullStatistics();
    }
}
