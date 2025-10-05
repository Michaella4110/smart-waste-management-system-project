package com.smartwaste.management.ui;

import com.smartwaste.management.model.*;
import com.smartwaste.management.service.*;
import com.smartwaste.management.storage.DataStorage;
import com.smartwaste.management.security.SecurityUtil;
import com.smartwaste.management.exception.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {

    // store failed attempts keyed by lowercase username for case-insensitive locking
    private static final Map<String, Integer> failedAttempts = new HashMap<>();
    private static final int MAX_ATTEMPTS = 3;

    public static void main(String[] args) {
        // Load in-memory data at startup
        DataStorage.loadAll();

        Scanner sc = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("\n=== Smart Waste Management System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. Collector Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    Admin admin = attemptLogin(sc, Admin.class);
                    if (admin == null) break;

                    AdminService adminService = new AdminService();
                    System.out.println("\nWelcome, " + admin.getUsername());
                    adminMenu(sc, adminService);
                    break;

                case "2":
                    Collector collector = attemptLogin(sc, Collector.class);
                    if (collector == null) break;

                    CollectorService collectorService = new CollectorService(collector.getUsername());
                    System.out.println("\nWelcome, " + collector.getUsername());
                    collectorMenu(sc, collectorService);
                    break;

                case "3":
                    exit = true;
                    break;

                default:
                    System.out.println("⚠ Invalid option.\n");
            }
        }

        System.out.println("Exiting Smart Waste Management System. Goodbye!");
        sc.close();
    }

    // ===========================
    // Login method with protection
    // ===========================
    private static <T extends User> T attemptLogin(Scanner sc, Class<T> roleClass) {
        while (true) {
            System.out.print("Username: ");
            String usernameInput = sc.nextLine();
            if (usernameInput == null) usernameInput = "";
            String username = usernameInput.trim();
            if (username.isEmpty()) {
                System.out.println("⚠ Username cannot be empty.");
                continue;
            }

            String usernameKey = username.toLowerCase();

            // Check if user is locked
            if (failedAttempts.getOrDefault(usernameKey, 0) >= MAX_ATTEMPTS) {
                System.out.println("❌ User " + username + " is locked due to too many failed attempts.");
                return null;
            }

            System.out.print("Password: ");
            String passwordInput = sc.nextLine();
            if (passwordInput == null) passwordInput = "";
            String password = passwordInput.trim();
            String enteredHash = SecurityUtil.hashPassword(password);

            boolean found = false;
            for (User u : DataStorage.users) {
                if (!roleClass.isInstance(u)) continue;
                if (u.getUsername().equalsIgnoreCase(username) && enteredHash.equals(u.getPassword())) {
                    // success
                    failedAttempts.put(usernameKey, 0); // reset on success
                    @SuppressWarnings("unchecked")
                    T casted = (T) u;
                    return casted;
                }
                if (u.getUsername().equalsIgnoreCase(username)) {
                    // username exists but password mismatch
                    found = true;
                }
            }

            // failed login
            int newCount = failedAttempts.getOrDefault(usernameKey, 0) + 1;
            failedAttempts.put(usernameKey, newCount);
            int remaining = MAX_ATTEMPTS - newCount;

            if (found) {
                System.out.println("⚠ Invalid credentials. Attempts left: " + Math.max(remaining, 0));
            } else {
                System.out.println("⚠ User not found. Attempts left: " + Math.max(remaining, 0));
            }

            if (remaining <= 0) {
                System.out.println("❌ User " + username + " is now locked.\n");
                return null;
            }
        }
    }

    // ===========================
    // Admin menu
    // ===========================
    private static void adminMenu(Scanner sc, AdminService adminService) {
        boolean adminLogout = false;
        while (!adminLogout) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add New Bin");
            System.out.println("2. Assign Collector and Truck to Bin");
            System.out.println("3. View All Bins");
            System.out.println("4. View All Trucks");
            System.out.println("5. View All Collectors");
            System.out.println("6. View All Schedules");
            System.out.println("7. View All Feedbacks");
            System.out.println("8. View All Maintenance Requests");
            System.out.println("9. Register New User");
            System.out.println("10. Logout");
            System.out.print("Enter choice: ");
            String adminChoice = sc.nextLine().trim();

            switch (adminChoice) {
                case "1": addBinFlow(sc, adminService); break;
                case "2": assignBinFlow(sc, adminService); break;
                case "3": adminService.viewAllBins(); break;
                case "4": adminService.viewAllTrucks(); break;
                case "5": adminService.viewAllCollectors(); break;
                case "6": adminService.viewAllSchedules(); break;
                case "7": adminService.viewAllFeedbacks(); break;
                case "8": adminService.viewAllMaintenanceRequests(); break;
                case "9": registerUserFlow(sc, adminService); break;
                case "10": adminLogout = true; break;
                default: System.out.println("⚠ Invalid option.\n");
            }
        }
    }

    // ===========================
    // Collector menu
    // ===========================
    private static void collectorMenu(Scanner sc, CollectorService collectorService) {
        boolean collectorLogout = false;
        while (!collectorLogout) {
            System.out.println("\n--- Collector Menu ---");
            System.out.println("1. View Assigned Bins");
            System.out.println("2. Collect Bin");
            System.out.println("3. Submit Feedback");
            System.out.println("4. Submit Maintenance Request");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            String collectorChoice = sc.nextLine().trim();

            switch (collectorChoice) {
                case "1": collectorService.viewAssignedBins(); break;
                case "2":
                    System.out.print("Enter Bin ID to collect: ");
                    String collectBinId = sc.nextLine().trim();
                    try {
                        collectorService.collectBin(collectBinId);
                        System.out.println("✅ Bin " + collectBinId + " collected.\n");
                    } catch (BinOverflowException e) {
                        System.out.println("⚠ Cannot collect: Truck capacity would be exceeded. " + e.getMessage());
                    } catch (NotFoundException e) {
                        System.out.println("⚠ Not found: " + e.getMessage());
                    } catch (InvalidWasteTypeException e) {
                        System.out.println("⚠ Invalid waste type: " + e.getMessage());
                    } catch (InvalidDataException | InvalidInputException e) {
                        System.out.println("⚠ Invalid input: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("⚠ Error: " + e.getMessage());
                    }
                    break;
                case "3":
                    System.out.print("Enter feedback: ");
                    String feedbackMsg = sc.nextLine().trim();
                    if (!feedbackMsg.isEmpty()) {
                        try {
                            collectorService.submitFeedback(feedbackMsg);
                            System.out.println("✅ Feedback submitted.\n");
                        } catch (InvalidDataException e) {
                            System.out.println("⚠ Invalid feedback: " + e.getMessage());
                        }
                    } else System.out.println("⚠ Feedback cannot be empty.");
                    break;
                case "4":
                    System.out.print("Enter maintenance message: ");
                    String maintenanceMsg = sc.nextLine().trim();
                    if (!maintenanceMsg.isEmpty()) {
                        try {
                            collectorService.submitMaintenanceRequest(maintenanceMsg);
                            System.out.println("✅ Maintenance request submitted.\n");
                        } catch (InvalidDataException e) {
                            System.out.println("⚠ Invalid maintenance message: " + e.getMessage());
                        }
                    } else System.out.println("⚠ Maintenance message cannot be empty.");
                    break;
                case "5": collectorLogout = true; break;
                default: System.out.println("⚠ Invalid option.\n");
            }
        }
    }

    // ===========================
    // Admin helper flows
    // ===========================
    private static void addBinFlow(Scanner sc, AdminService adminService) {
        System.out.print("Bin ID: ");
        String binId = sc.nextLine().trim();
        System.out.print("Location: ");
        String location = sc.nextLine().trim();

        System.out.print("Type (ORGANIC, RECYCLABLE, HAZARDOUS): ");
        WasteType type;
        try {
            type = WasteType.valueOf(sc.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("⚠ Invalid waste type.");
            return;
        }

        System.out.print("Capacity: ");
        double capacity;
        try {
            capacity = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("⚠ Capacity must be a number.");
            return;
        }

        if (capacity <= 0) {
            System.out.println("⚠ Capacity must be a positive number.");
            return;
        }

        Bin newBin = new Bin(binId, location, type, capacity);

        try {
            adminService.addBin(newBin);
            System.out.println("✅ Bin added.\n");
        } catch (DuplicateEntityException e) {
            System.out.println("⚠ Bin already exists!");
        } catch (InvalidInputException | InvalidDataException e) {
            System.out.println("⚠ Invalid input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("⚠ Something went wrong. Please try again.");
        }
    }

    private static void assignBinFlow(Scanner sc, AdminService adminService) {
        System.out.print("Enter Bin ID to assign: ");
        String assignBinId = sc.nextLine().trim();

        System.out.println("Available collectors:");
        for (User u : DataStorage.users) {
            if (u instanceof Collector) System.out.println(" - " + u.getUsername());
        }

        System.out.print("Enter Collector Username: ");
        String collectorUsername = sc.nextLine().trim();
        System.out.print("Enter Truck ID (e.g., T01): ");
        String truckId = sc.nextLine().trim();
        System.out.print("Enter Schedule Date (YYYY-MM-DD): ");
        String schedDate = sc.nextLine().trim();

        try {
            adminService.assignBin(assignBinId, collectorUsername, truckId, schedDate);
            System.out.println("✅ Collector and Truck assigned.\n");
        } catch (NotFoundException e) {
            System.out.println("⚠ Not found: " + e.getMessage());
        } catch (InvalidInputException | InvalidDataException e) {
            System.out.println("⚠ Invalid input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("⚠ Something went wrong. Please try again.");
        }
    }

    private static void registerUserFlow(Scanner sc, AdminService adminService) {
        System.out.print("Enter User Role (ADMIN/COLLECTOR): ");
        String role = sc.nextLine().trim().toUpperCase();
        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();

        try {
            if (role.equals("ADMIN")) {
                adminService.registerAdmin(username, password);
            } else if (role.equals("COLLECTOR")) {
                adminService.registerCollector(username, password);
            } else {
                System.out.println("⚠ Invalid role. Must be ADMIN or COLLECTOR.");
            }
        } catch (DuplicateEntityException e) {
            System.out.println("⚠ Username already exists!");
        } catch (InvalidInputException | InvalidDataException e) {
            System.out.println("⚠ Invalid input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("⚠ Something went wrong. Please try again.");
        }
    }
}