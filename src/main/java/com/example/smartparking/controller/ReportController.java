package com.example.smartparking.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.example.smartparking.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/occupancy/floors")
    public List<ReportService.FloorOccupancyReport> mostOccupiedFloors() {
        return reportService.mostOccupiedFloors();
    }

    @GetMapping("/revenue/by-vehicle-type")
    public Map<String, BigDecimal> revenueByVehicleType() {
        return reportService.revenueByVehicleType();
    }
}