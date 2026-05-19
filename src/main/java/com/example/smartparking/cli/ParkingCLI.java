package com.example.smartparking.cli;

import com.example.smartparking.controller.ParkingController.ParkingEntryRequest;
import com.example.smartparking.controller.ParkingController.ParkingExitRequest;
import com.example.smartparking.controller.VehicleController.VehicleRequest;
import com.example.smartparking.entity.AdminRecord;
import com.example.smartparking.entity.Bill;
import com.example.smartparking.entity.Vehicle;
import com.example.smartparking.service.ParkingService;
import com.example.smartparking.service.ReportService;
import com.example.smartparking.service.VehicleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import jakarta.annotation.PreDestroy;

import java.util.Scanner;

@Component
public class ParkingCLI implements CommandLineRunner {

    private final VehicleService vehicleService;
    private final ParkingService parkingService;
    private final ReportService reportService;
    private volatile boolean running = true;

    public ParkingCLI(VehicleService vehicleService, ParkingService parkingService, ReportService reportService) {
        this.vehicleService = vehicleService;
        this.parkingService = parkingService;
        this.reportService = reportService;
    }

    @PreDestroy
    public void onShutdown() {
        running = false;
    }

    @Override
    public void run(String... args) {
        // Run CLI in a separate thread to allow the Spring Boot web server to remain responsive.
        Thread cliThread = new Thread(() -> {
            try (Scanner scanner = new Scanner(System.in)) {
                
                System.out.println("\n=================================================");
                System.out.println("  Smart Parking System CLI Successfully Started  ");
                System.out.println("=================================================");

                while (running) {
                    try {
                        System.out.println("\n--- Parking Menu ---");
                        System.out.println("1. Register Vehicle");
                        System.out.println("2. Find Vehicle");
                        System.out.println("3. Park Vehicle (Enter)");
                        System.out.println("4. Release Vehicle (Exit)");
                        System.out.println("5. Most Occupied Floors Report");
                        System.out.println("6. Revenue by Vehicle Type Report");
                        System.out.println("7. View Parking Details");
                        System.out.println("8. View Past Bills");
                        System.out.println("0. Exit CLI (Leave server running)");
                        System.out.print("Enter your choice: ");

                        String input = scanner.nextLine();
                        int choice = Integer.parseInt(input);

                        switch (choice) {
                            case 1 -> registerVehicle(scanner);
                            case 2 -> findVehicle(scanner);
                            case 3 -> parkVehicle(scanner, null);
                            case 4 -> releaseVehicle(scanner);
                            case 5 -> reportFloors();
                            case 6 -> reportRevenue();
                            case 7 -> viewParkingDetails(scanner);
                            case 8 -> viewBills(scanner);
                            case 0 -> {
                                System.out.println("Exiting CLI loop. The application will continue running in the background.");
                                running = false;
                            }
                            default -> System.out.println("Invalid choice. Please enter a number between 0 and 8.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input! Please enter a valid number.");
                    } catch (Exception e) {
                        System.out.println("An unexpected error occurred. Please try again.");
                    }
                }
            }
        });

        cliThread.setName("interactive-cli-thread");
        cliThread.setDaemon(true); 
        cliThread.start();
    }

    private void registerVehicle(Scanner scanner) {
        System.out.print("Enter Vehicle Number: ");
        String num = scanner.nextLine();
        System.out.print("Enter Owner Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Owner Phone Number: ");
        String phone = scanner.nextLine();
        System.out.print("Enter Vehicle Type (BIKE, CAR, TRUCK): ");
        String type = scanner.nextLine();

        VehicleRequest req = new VehicleRequest(num, name, phone, type);
        Vehicle v = vehicleService.registerVehicle(req);
        System.out.println("Success! Registered Vehicle: " + v.getVehicleNumber());
        
        System.out.print("Do you want to park this vehicle now? (y/n): ");
        String parkNow = scanner.nextLine();
        if ("y".equalsIgnoreCase(parkNow)) {
            parkVehicle(scanner, v.getVehicleNumber());
        }
    }

    private void findVehicle(Scanner scanner) {
        System.out.print("Enter Vehicle Number: ");
        String num = scanner.nextLine();
        Vehicle v = vehicleService.findByVehicleNumber(num);
        System.out.println("Vehicle Found - Owner: " + v.getOwnerName() + ", Type: " + v.getVehicleType() + ", Parked: " + v.isParked());
    }

    private void parkVehicle(Scanner scanner, String autoVehicleNumber) {
        String num = autoVehicleNumber;
        if (num == null || num.trim().isEmpty()) {
            System.out.print("Enter Vehicle Number to Park: ");
            num = scanner.nextLine();
        } else {
            System.out.println("Parking vehicle: " + num);
        }
        System.out.print("Enter Allocation Strategy (FIRST_FIT, BEST_FIT): ");
        String strategy = scanner.nextLine();

        ParkingEntryRequest req = new ParkingEntryRequest(num, strategy);
        AdminRecord record = parkingService.allocateSlot(req);
        System.out.println("Parked Successfully!");
        System.out.println("--- Parking Details ---");
        System.out.println("Record ID: " + record.getId());
        System.out.println("Spot ID: " + record.getParkingId());
        System.out.println("Floor: " + record.getParkingSpot().getParkingFloor().getFloorNumber());
        System.out.println("Entry Time: " + record.getInTimeStamp());
    }

    private void releaseVehicle(Scanner scanner) {
        System.out.print("Enter Vehicle Number to Release: ");
        String num = scanner.nextLine();

        // null hourlyRate defaults to standard rate logic in ParkingServiceImpl
        ParkingExitRequest req = new ParkingExitRequest(num, null); 
        Bill bill = parkingService.releaseVehicle(req);
        
        System.out.println("\n==================================");
        System.out.println("          PARKING BILL            ");
        System.out.println("==================================");
        System.out.println("Bill ID:      " + bill.getId());
        System.out.println("Vehicle No:   " + bill.getVehicle().getVehicleNumber());
        System.out.println("Vehicle Type: " + bill.getVehicleType());
        System.out.println("Spot ID:      " + bill.getParkingSpot().getParkingId());
        System.out.println("Entry Time:   " + bill.getEntryTime());
        System.out.println("Exit Time:    " + bill.getExitTime());
        System.out.println("Duration:     " + bill.getDurationMinutes() + " mins");
        System.out.println("----------------------------------");
        System.out.println("TOTAL AMOUNT: $" + bill.getAmount());
        System.out.println("==================================\n");
    }

    private void reportFloors() {
        System.out.println("\nMost Occupied Floors:");
        reportService.mostOccupiedFloors().forEach(report -> {
            System.out.println("Floor " + report.floorNumber() + 
                               " | Occupied: " + report.occupiedSpots() + "/" + report.totalSpots() + 
                               " | Rate: " + report.occupancyRate() + "%");
        });
    }

    private void reportRevenue() {
        System.out.println("\nRevenue By Vehicle Type:");
        reportService.revenueByVehicleType().forEach((type, revenue) -> {
            System.out.println(type + ": $" + revenue);
        });
    }

    private void viewParkingDetails(Scanner scanner) {
        System.out.print("Enter Vehicle Number: ");
        String num = scanner.nextLine();
        parkingService.getActiveParkingRecord(num).ifPresentOrElse(
            record -> {
                System.out.println("\n--- Active Parking Details ---");
                System.out.println("Record ID: " + record.getId());
                System.out.println("Spot ID: " + record.getParkingId());
                System.out.println("Floor: " + record.getParkingSpot().getParkingFloor().getFloorNumber());
                System.out.println("Entry Time: " + record.getInTimeStamp());
            },
            () -> System.out.println("No active parking found for vehicle " + num)
        );
    }

    private void viewBills(Scanner scanner) {
        System.out.print("Enter Vehicle Number: ");
        String num = scanner.nextLine();
        java.util.List<Bill> bills = parkingService.getBillsForVehicle(num);
        if (bills.isEmpty()) {
            System.out.println("No bills found for vehicle " + num);
        } else {
            System.out.println("\n--- Past Bills ---");
            bills.forEach(bill -> {
                System.out.println("Bill ID: " + bill.getId() + " | Amount: $" + bill.getAmount() + " | Duration: " + bill.getDurationMinutes() + " mins | Exit Time: " + bill.getExitTime());
            });
        }
    }
}
