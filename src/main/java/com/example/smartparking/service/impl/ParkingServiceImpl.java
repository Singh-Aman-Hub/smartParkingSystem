package com.example.smartparking.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;

import java.util.Optional;
import java.util.List;

import com.example.smartparking.controller.ParkingController.ParkingEntryRequest;
import com.example.smartparking.controller.ParkingController.ParkingExitRequest;
import com.example.smartparking.entity.AllocationStrategy;
import com.example.smartparking.entity.AdminRecord;
import com.example.smartparking.entity.Bill;
import com.example.smartparking.entity.ParkingSpot;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.Vehicle;
import com.example.smartparking.exception.ResourceConflictException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.repository.AdminRecordRepository;
import com.example.smartparking.repository.BillRepository;
import com.example.smartparking.repository.ParkingSpotRepository;
import com.example.smartparking.repository.VehicleRepository;
import com.example.smartparking.service.ParkingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingServiceImpl implements ParkingService {

    private static final BigDecimal DEFAULT_HOURLY_RATE = new BigDecimal("20.00");

    private final VehicleRepository vehicleRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final AdminRecordRepository adminRecordRepository;
    private final BillRepository billRepository;

    public ParkingServiceImpl(VehicleRepository vehicleRepository,
            ParkingSpotRepository parkingSpotRepository,
            AdminRecordRepository adminRecordRepository,
            BillRepository billRepository) {
        this.vehicleRepository = vehicleRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.adminRecordRepository = adminRecordRepository;
        this.billRepository = billRepository;
    }

    @Override
    @Transactional
    public AdminRecord allocateSlot(ParkingEntryRequest request) {
        Vehicle vehicle = vehicleRepository.findByVehicleNumber(request.vehicleNumber().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not registered: " + request.vehicleNumber()));

        if (vehicle.isParked()) {
            throw new ResourceConflictException("Vehicle is already parked: " + vehicle.getVehicleNumber());
        }

        ParkingSpot parkingSpot = selectParkingSpot(vehicle, request.allocationStrategy());

        parkingSpot.setStatus(SpotStatus.OCCUPIED);
        parkingSpotRepository.save(parkingSpot);

        vehicle.setParked(true);
        vehicle.setUpdatedAt(LocalDateTime.now());
        vehicleRepository.save(vehicle);

        AdminRecord adminRecord = new AdminRecord();
        adminRecord.setVehicle(vehicle);
        adminRecord.setParkingSpot(parkingSpot);
        adminRecord.setParkingId(parkingSpot.getParkingId());
        adminRecord.setInTimeStamp(LocalDateTime.now());
        adminRecord.setAllocationStrategy(request.allocationStrategy());
        adminRecord.setActive(true);
        return adminRecordRepository.save(adminRecord);
    }

    @Override
    @Transactional
    public Bill releaseVehicle(ParkingExitRequest request) {
        Vehicle vehicle = vehicleRepository.findByVehicleNumber(request.vehicleNumber().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not registered: " + request.vehicleNumber()));

        AdminRecord activeRecord = adminRecordRepository
                .findTopByVehicleVehicleNumberAndActiveTrueOrderByInTimeStampDesc(vehicle.getVehicleNumber())
                .orElseThrow(() -> new ResourceConflictException("No active parking record found for vehicle: " + vehicle.getVehicleNumber()));

        LocalDateTime exitTime = LocalDateTime.now();
        activeRecord.setOutTimeStamp(exitTime);
        activeRecord.setActive(false);
        adminRecordRepository.save(activeRecord);

        ParkingSpot parkingSpot = activeRecord.getParkingSpot();
        parkingSpot.setStatus(SpotStatus.AVAILABLE);
        parkingSpotRepository.save(parkingSpot);

        vehicle.setParked(false);
        vehicle.setUpdatedAt(exitTime);
        vehicleRepository.save(vehicle);

        long durationMinutes = Math.max(1L, Duration.between(activeRecord.getInTimeStamp(), exitTime).toMinutes());
        BigDecimal hourlyRate = request.hourlyRate() == null ? DEFAULT_HOURLY_RATE : request.hourlyRate();
        BigDecimal amount = hourlyRate
                .multiply(BigDecimal.valueOf(durationMinutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        Bill bill = new Bill();
        bill.setAdminRecord(activeRecord);
        bill.setVehicle(vehicle);
        bill.setParkingSpot(parkingSpot);
        bill.setEntryTime(activeRecord.getInTimeStamp());
        bill.setExitTime(exitTime);
        bill.setDurationMinutes(durationMinutes);
        bill.setAmount(amount);
        bill.setVehicleType(vehicle.getVehicleType());
        bill.setGeneratedAt(exitTime);
        return billRepository.save(bill);
    }

    private ParkingSpot selectParkingSpot(Vehicle vehicle, AllocationStrategy strategy) {
        if (strategy == AllocationStrategy.BEST_FIT) {
            return parkingSpotRepository.findAllByStatus(SpotStatus.AVAILABLE).stream()
                    .filter(spot -> spot.getSlotType() == vehicle.getVehicleType())
                    .min(Comparator.comparing((ParkingSpot spot) -> spot.getParkingFloor().getFloorNumber())
                            .thenComparing(ParkingSpot::getParkingId))
                    .orElseThrow(() -> new ResourceConflictException("No available slot for vehicle type: " + vehicle.getVehicleType()));
        }

        return parkingSpotRepository
                .findFirstBySlotTypeAndStatusOrderByParkingFloorFloorNumberAscParkingIdAsc(vehicle.getVehicleType(), SpotStatus.AVAILABLE)
                .orElseThrow(() -> new ResourceConflictException("No available slot for vehicle type: " + vehicle.getVehicleType()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AdminRecord> getActiveParkingRecord(String vehicleNumber) {
        return adminRecordRepository.findTopByVehicleVehicleNumberAndActiveTrueOrderByInTimeStampDesc(vehicleNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bill> getBillsForVehicle(String vehicleNumber) {
        return billRepository.findAllByVehicleVehicleNumber(vehicleNumber);
    }
}