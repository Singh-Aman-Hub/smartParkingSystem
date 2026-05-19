package com.example.smartparking.repository;

import java.math.BigDecimal;
import java.util.List;

import com.example.smartparking.entity.Bill;
import com.example.smartparking.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BillRepository extends JpaRepository<Bill, Long> {

    @Query("select sum(b.amount) from Bill b where b.vehicleType = :vehicleType")
    BigDecimal sumRevenueByVehicleType(@Param("vehicleType") VehicleType vehicleType);

    List<Bill> findAllByVehicleVehicleNumber(String vehicleNumber);
}