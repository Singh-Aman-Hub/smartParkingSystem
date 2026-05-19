package com.example.smartparking.repository;

import java.util.List;
import java.util.Optional;

import com.example.smartparking.entity.ParkingSpot;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    Optional<ParkingSpot> findByParkingId(String parkingId);

    Optional<ParkingSpot> findFirstBySlotTypeAndStatusOrderByParkingFloorFloorNumberAscParkingIdAsc(
            VehicleType slotType,
            SpotStatus status);

    List<ParkingSpot> findAllByStatus(SpotStatus status);

    List<ParkingSpot> findAllByParkingFloorFloorNumber(Integer floorNumber);
}