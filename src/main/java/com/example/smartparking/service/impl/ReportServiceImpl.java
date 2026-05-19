package com.example.smartparking.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.repository.BillRepository;
import com.example.smartparking.repository.ParkingFloorRepository;
import com.example.smartparking.repository.ParkingSpotRepository;
import com.example.smartparking.service.ReportService;
import org.springframework.stereotype.Service;

@Service
public class ReportServiceImpl implements ReportService {

    private final ParkingFloorRepository parkingFloorRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final BillRepository billRepository;

    public ReportServiceImpl(ParkingFloorRepository parkingFloorRepository,
            ParkingSpotRepository parkingSpotRepository,
            BillRepository billRepository) {
        this.parkingFloorRepository = parkingFloorRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.billRepository = billRepository;
    }

    @Override
    public List<FloorOccupancyReport> mostOccupiedFloors() {
        return parkingFloorRepository.findAll().stream()
                .map(floor -> {
                    var spots = parkingSpotRepository.findAllByParkingFloorFloorNumber(floor.getFloorNumber());
                    long total = spots.size();
                    long occupied = spots.stream()
                            .filter(spot -> spot.getStatus() == SpotStatus.OCCUPIED)
                            .count();
                    BigDecimal occupancyRate = total == 0
                            ? BigDecimal.ZERO
                            : BigDecimal.valueOf(occupied)
                                    .multiply(BigDecimal.valueOf(100))
                                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
                    return new FloorOccupancyReport(floor.getFloorNumber(), occupied, total, occupancyRate);
                })
                .sorted(Comparator.comparing(FloorOccupancyReport::occupancyRate).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, BigDecimal> revenueByVehicleType() {
        return Map.of(
                VehicleType.BIKE.name(), normalizeRevenue(billRepository.sumRevenueByVehicleType(VehicleType.BIKE)),
                VehicleType.CAR.name(), normalizeRevenue(billRepository.sumRevenueByVehicleType(VehicleType.CAR)),
                VehicleType.TRUCK.name(), normalizeRevenue(billRepository.sumRevenueByVehicleType(VehicleType.TRUCK)));
    }

    private BigDecimal normalizeRevenue(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}