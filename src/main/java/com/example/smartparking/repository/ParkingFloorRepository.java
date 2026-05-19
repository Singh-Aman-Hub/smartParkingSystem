package com.example.smartparking.repository;

import java.util.Optional;

import com.example.smartparking.entity.ParkingFloor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingFloorRepository extends JpaRepository<ParkingFloor, Long> {

    Optional<ParkingFloor> findByFloorNumber(Integer floorNumber);
}