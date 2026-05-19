package com.example.smartparking.repository;

import java.util.Optional;

import com.example.smartparking.entity.AdminRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRecordRepository extends JpaRepository<AdminRecord, Long> {

    Optional<AdminRecord> findTopByVehicleVehicleNumberAndActiveTrueOrderByInTimeStampDesc(String vehicleNumber);
}