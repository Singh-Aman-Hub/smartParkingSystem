package com.example.smartparking.service.impl;

import java.time.LocalDateTime;

import com.example.smartparking.controller.VehicleController.VehicleRequest;
import com.example.smartparking.entity.Vehicle;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.exception.ResourceConflictException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.repository.VehicleRepository;
import com.example.smartparking.service.VehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public Vehicle registerVehicle(VehicleRequest request) {
        String vehicleNumber = request.vehicleNumber().trim().toUpperCase();
        vehicleRepository.findByVehicleNumber(vehicleNumber).ifPresent(vehicle -> {
            throw new ResourceConflictException("Vehicle already registered: " + vehicleNumber);
        });

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber(vehicleNumber);
        vehicle.setOwnerName(request.ownerName().trim());
        vehicle.setOwnerNumber(request.ownerNumber().trim());
        vehicle.setVehicleType(VehicleType.valueOf(request.vehicleType().trim().toUpperCase()));
        vehicle.setParked(false);
        vehicle.setUpdatedAt(LocalDateTime.now());
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Vehicle findByVehicleNumber(String vehicleNumber) {
        return vehicleRepository.findByVehicleNumber(vehicleNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + vehicleNumber));
    }
}