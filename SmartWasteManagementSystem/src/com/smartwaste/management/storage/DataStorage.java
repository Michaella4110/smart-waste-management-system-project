package com.smartwaste.management.storage;

import com.smartwaste.management.model.*;
import com.smartwaste.management.security.SecurityUtil;
import java.util.*;

public class DataStorage {

    // ====================================
    // Main storage lists (for iteration)
    // ====================================
    public static List<User> users = new ArrayList<>();
    public static List<Bin> bins = new ArrayList<>();
    public static List<Truck> trucks = new ArrayList<>();
    public static List<Schedule> schedules = new ArrayList<>();
    public static List<Feedback> feedbacks = new ArrayList<>();
    public static List<MaintenanceRequest> maintenanceRequests = new ArrayList<>();

    // ====================================
    // Fast lookup maps (uniqueness enforced)
    // ====================================
    public static Map<String, User> userByUsername = new HashMap<>();
    public static Map<String, Bin> binsById = new HashMap<>();
    public static Map<String, Truck> trucksById = new HashMap<>();

    // ====================================
    // Helper methods for safe insertion
    // ====================================

    public static boolean addUser(User u) {
        String key = u.getUsername().toLowerCase();
        if (userByUsername.containsKey(key)) {
            return false; // duplicate username
        }
        userByUsername.put(key, u);
        users.add(u);
        return true;
    }

    public static boolean addBin(Bin b) {
        if (binsById.containsKey(b.getId())) {
            return false; // duplicate bin ID
        }
        binsById.put(b.getId(), b);
        bins.add(b);
        return true;
    }

    public static boolean addTruck(Truck t) {
        if (trucksById.containsKey(t.getId())) {
            return false; // duplicate truck ID
        }
        trucksById.put(t.getId(), t);
        trucks.add(t);
        return true;
    }

    // ====================================
    // Data initialization
    // ====================================
    public static void loadAll() {
        // Clear all data
        users.clear();
        bins.clear();
        trucks.clear();
        schedules.clear();
        feedbacks.clear();
        maintenanceRequests.clear();

        userByUsername.clear();
        binsById.clear();
        trucksById.clear();

        // Load sample users
        addUser(new Admin("Abebe", SecurityUtil.hashPassword("Ab123")));
        addUser(new Admin("Tigist", SecurityUtil.hashPassword("Ti123")));
        addUser(new Admin("Melaku", SecurityUtil.hashPassword("Me123")));
        addUser(new Collector("Getachew", SecurityUtil.hashPassword("Ge123")));
        addUser(new Collector("Meron", SecurityUtil.hashPassword("Me123")));
        addUser(new Collector("Daniel", SecurityUtil.hashPassword("Da123")));

        // Load sample trucks
        addTruck(new Truck("T01", 500));
        addTruck(new Truck("T02", 450));
        addTruck(new Truck("T03", 600));

        // Load sample bins
        addBin(new Bin("B001", "Addis Ababa - Bole", WasteType.ORGANIC, 120));
        addBin(new Bin("B002", "Addis Ababa - Piassa", WasteType.RECYCLABLE, 100));
        addBin(new Bin("B003", "Adama - Bus Station", WasteType.HAZARDOUS, 80));

        // Load schedules
        schedules.add(new Schedule("B001", "Getachew", "T01", "2025-05-15", false));
        schedules.add(new Schedule("B002", "Meron", "T02", "2025-05-16", false));
        schedules.add(new Schedule("B003", "Daniel", "T03", "2025-05-17", false));
    }

    // ====================================
    // In-memory persistence placeholder
    // ====================================
    public static void saveAll() {
        // In-memory: no file persistence yet
    }
}
