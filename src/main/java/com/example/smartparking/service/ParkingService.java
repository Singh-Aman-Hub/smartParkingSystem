package com.example.smartparking.service;

import java.util.Optional;
import java.util.List;

import com.example.smartparking.controller.ParkingController.ParkingEntryRequest;
import com.example.smartparking.controller.ParkingController.ParkingExitRequest;
import com.example.smartparking.entity.AdminRecord;
import com.example.smartparking.entity.Bill;

public interface ParkingService {

    AdminRecord allocateSlot(ParkingEntryRequest request);

    Bill releaseVehicle(ParkingExitRequest request);
    
    Optional<AdminRecord> getActiveParkingRecord(String vehicleNumber);
    
    List<Bill> getBillsForVehicle(String vehicleNumber);
}