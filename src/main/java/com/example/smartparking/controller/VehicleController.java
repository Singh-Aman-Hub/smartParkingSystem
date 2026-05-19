package com.example.smartparking.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.smartparking.entity.Vehicle;
import com.example.smartparking.service.VehicleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle register(@Valid @RequestBody VehicleRequest request) {
        return vehicleService.registerVehicle(request);
    }

    @GetMapping("/{vehicleNumber}")
    public Vehicle findByVehicleNumber(@PathVariable String vehicleNumber) {
        return vehicleService.findByVehicleNumber(vehicleNumber);
    }

    public record VehicleRequest(
            @NotBlank String vehicleNumber,
            @NotBlank String ownerName,
            @NotBlank String ownerNumber,
            @NotBlank String vehicleType) {
    }
}