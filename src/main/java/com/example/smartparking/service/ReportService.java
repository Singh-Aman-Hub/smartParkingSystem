package com.example.smartparking.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ReportService {

    List<FloorOccupancyReport> mostOccupiedFloors();

    Map<String, BigDecimal> revenueByVehicleType();

    record FloorOccupancyReport(Integer floorNumber, long occupiedSpots, long totalSpots, BigDecimal occupancyRate) {
    }
}