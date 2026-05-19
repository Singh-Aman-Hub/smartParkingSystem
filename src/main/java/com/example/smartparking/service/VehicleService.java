package com.example.smartparking.service;

import com.example.smartparking.controller.VehicleController.VehicleRequest;
import com.example.smartparking.entity.Vehicle;

public interface VehicleService {

    Vehicle registerVehicle(VehicleRequest request);

    Vehicle findByVehicleNumber(String vehicleNumber);
}