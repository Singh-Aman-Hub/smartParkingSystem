package com.example.smartparking.controller;

import java.math.BigDecimal;


import com.example.smartparking.entity.AdminRecord;
import com.example.smartparking.entity.AllocationStrategy;
import com.example.smartparking.entity.Bill;
import com.example.smartparking.service.ParkingService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/enter")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminRecord enter(@Valid @RequestBody ParkingEntryRequest request) {
        return parkingService.allocateSlot(request);
    }

    @PostMapping("/exit")
    public Bill exit(@Valid @RequestBody ParkingExitRequest request) {
        return parkingService.releaseVehicle(request);
    }

    public record ParkingEntryRequest(
            @NotBlank String vehicleNumber,
            @NotBlank String strategy) {
        public AllocationStrategy allocationStrategy() {
            return AllocationStrategy.valueOf(strategy.toUpperCase());
        }
    }

    public record ParkingExitRequest(@NotBlank String vehicleNumber, BigDecimal hourlyRate) {
    }
}