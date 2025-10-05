package com.smartwaste.management.service;

import com.smartwaste.management.model.*;
import com.smartwaste.management.storage.DataStorage;
import com.smartwaste.management.security.SecurityUtil;
import com.smartwaste.management.exception.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class AdminService implements Assignable, BinManager {

    private static final Pattern BIN_ID_PATTERN = Pattern.compile("^B\\d{3}$");
    private static final Pattern TRUCK_ID_PATTERN = Pattern.compile("^T\\d{2}$");
    private static final int MAX_USERNAME_LENGTH = 20;
    private static final int MAX_LOCATION_LENGTH = 50;

    // ====================
    // Bin management
    // ====================
    @Override
    public void addBin(Bin bin) {
        String binId = validateText(bin.getId(), "Bin ID", MAX_USERNAME_LENGTH);
        String location = validateText(bin.getLocation(), "Location", MAX_LOCATION_LENGTH);

        if (!BIN_ID_PATTERN.matcher(binId).matches()) {
            throw new InvalidInputException("Bin ID must be in format B### (e.g., B001)");
        }
        if (bin.getCapacity() <= 0) throw new InvalidInputException("Bin capacity must be positive.");

        bin.setId(binId);
        bin.setLocation(location);

        if (!DataStorage.addBin(bin)) throw new DuplicateEntityException("Bin with ID " + binId + " already exists.");

        System.out.println("✅ Bin " + binId + " added successfully.");
    }

    @Override
    public void assignBin(String binId, String collectorUsername, String truckId, String dateStr) {
        binId = validateText(binId, "Bin ID", MAX_USERNAME_LENGTH);
        collectorUsername = validateText(collectorUsername, "Collector username", MAX_USERNAME_LENGTH);
        truckId = validateText(truckId, "Truck ID", MAX_USERNAME_LENGTH);

        if (!TRUCK_ID_PATTERN.matcher(truckId).matches()) throw new InvalidInputException("Truck ID must be in format T##");

        if (!DataStorage.binsById.containsKey(binId)) throw new NotFoundException("Bin not found: " + binId);
        if (!DataStorage.userByUsername.containsKey(collectorUsername.toLowerCase())) throw new NotFoundException("Collector not found: " + collectorUsername);
        if (!DataStorage.trucksById.containsKey(truckId)) throw new NotFoundException("Truck not found: " + truckId);

        LocalDate date;
        try { date = LocalDate.parse(dateStr); }
        catch (DateTimeParseException e) { throw new InvalidInputException("Date must be in YYYY-MM-DD format"); }

        Schedule schedule = new Schedule(binId, collectorUsername, truckId, dateStr, false);
        DataStorage.schedules.add(schedule);

        System.out.println("✅ Collector " + collectorUsername + " assigned to Bin " + binId + " on " + date);
    }

    // ====================
    // View methods
    // ====================
    public void viewAllBins() { DataStorage.bins.forEach(System.out::println); }
    public void viewAllTrucks() { DataStorage.trucks.forEach(System.out::println); }
    public void viewAllCollectors() {
        DataStorage.users.stream()
                .filter(u -> u instanceof Collector)
                .forEach(u -> System.out.println(u.getUsername()));
    }
    public void viewAllSchedules() { DataStorage.schedules.forEach(System.out::println); }
    public void viewAllFeedbacks() { DataStorage.feedbacks.forEach(System.out::println); }
    public void viewAllMaintenanceRequests() { DataStorage.maintenanceRequests.forEach(System.out::println); }

    // ====================
    // User registration
    // ====================
    public void registerAdmin(String username, String plainPassword) {
        username = validateText(username, "Username", MAX_USERNAME_LENGTH);
        if (plainPassword == null || plainPassword.trim().isEmpty())
            throw new InvalidInputException("Password cannot be empty.");
        String hashed = SecurityUtil.hashPassword(plainPassword);

        Admin admin = new Admin(username, hashed);
        if (!DataStorage.addUser(admin)) throw new DuplicateEntityException("Username already exists: " + username);

        System.out.println("✅ Admin " + username + " registered successfully.");
    }

    public void registerCollector(String username, String plainPassword) {
        username = validateText(username, "Username", MAX_USERNAME_LENGTH);
        if (plainPassword == null || plainPassword.trim().isEmpty())
            throw new InvalidInputException("Password cannot be empty.");
        String hashed = SecurityUtil.hashPassword(plainPassword);

        Collector collector = new Collector(username, hashed);
        if (!DataStorage.addUser(collector)) throw new DuplicateEntityException("Username already exists: " + username);

        System.out.println("✅ Collector " + username + " registered successfully.");
    }

    private String validateText(String text, String fieldName, int maxLength) {
        if (text == null) throw new InvalidInputException(fieldName + " cannot be null.");
        text = text.trim();
        if (text.isEmpty()) throw new InvalidInputException(fieldName + " cannot be empty.");
        if (text.length() > maxLength) throw new InvalidInputException(fieldName + " too long, max " + maxLength + " chars.");
        if (!text.matches("[\\p{Print}]+")) throw new InvalidInputException(fieldName + " contains invalid characters.");
        return text;
    }
}
