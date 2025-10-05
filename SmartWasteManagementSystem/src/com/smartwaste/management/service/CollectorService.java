package com.smartwaste.management.service;

import com.smartwaste.management.model.*;
import com.smartwaste.management.storage.DataStorage;
import com.smartwaste.management.exception.*;

import java.util.List;

public class CollectorService implements Collectible {
    private final String collectorUsername;

    public CollectorService(String collectorUsername) {
        this.collectorUsername = validateText(collectorUsername, "Collector username", 20);
    }

    // ====================
    // View assigned bins
    // ====================
    public void viewAssignedBins() {
        System.out.println("Assigned Bins for " + collectorUsername + ":");
        List<Schedule> assigned = DataStorage.schedules.stream()
                .filter(s -> s.getCollectorUsername().equals(collectorUsername) && !s.isCollected())
                .toList();

        if (assigned.isEmpty()) { System.out.println("No assigned bins found."); return; }

        for (Schedule s : assigned) {
            Bin bin = DataStorage.binsById.get(s.getBinId());
            if (bin != null) {
                System.out.println("Bin{id='" + bin.getId() + "', location='" + bin.getLocation() +
                        "', type=" + bin.getType() + ", capacity=" + bin.getCapacity() +
                        ", assignedTruck='" + s.getTruckId() +
                        "', scheduleDate='" + s.getScheduleDate() +
                        "', collected=" + s.isCollected() + "}");
            }
        }
    }

    // ====================
    // Collect bin
    // ====================
    public void collectBin(String binId) throws BinOverflowException, InvalidWasteTypeException {
        String validatedBinId = validateText(binId, "Bin ID", 20);

        Schedule schedule = DataStorage.schedules.stream()
                .filter(s -> s.getBinId().equals(validatedBinId) && s.getCollectorUsername().equals(collectorUsername))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No such bin assigned to this collector."));

        Bin bin = DataStorage.binsById.get(validatedBinId);
        if (bin == null) throw new NotFoundException("Bin not found: " + validatedBinId);

        Truck truck = DataStorage.trucksById.get(schedule.getTruckId());
        if (truck == null) throw new NotFoundException("Truck not found: " + schedule.getTruckId());

        double currentLoad = truck.getAssignedBins().stream()
                .mapToDouble(Bin::getLoad)
                .sum();

        if (currentLoad + bin.getLoad() > truck.getCapacity()) {
            throw new BinOverflowException("Truck capacity exceeded. Cannot collect bin " + validatedBinId);
        }

        truck.getAssignedBins().add(bin);
        schedule.setCollected(true);
        System.out.println("✅ Bin " + validatedBinId + " collected successfully by " + collectorUsername);
    }

    public void submitFeedback(String message) {
        String validatedMessage = validateText(message, "Feedback message", 50);
        DataStorage.feedbacks.add(new Feedback(collectorUsername, validatedMessage));
        System.out.println("✅ Feedback submitted.");
    }

    public void submitMaintenanceRequest(String message) {
        String validatedMessage = validateText(message, "Maintenance request", 50);
        DataStorage.maintenanceRequests.add(new MaintenanceRequest(collectorUsername, validatedMessage));
        System.out.println("✅ Maintenance request submitted.");
    }

    private String validateText(String text, String fieldName, int maxLength) {
        if (text == null) throw new InvalidDataException(fieldName + " cannot be null.");
        text = text.trim();
        if (text.isEmpty()) throw new InvalidDataException(fieldName + " cannot be empty.");
        if (text.length() > maxLength) throw new InvalidDataException(fieldName + " too long, max " + maxLength + " chars.");
        if (!text.matches("\\p{Print}+")) throw new InvalidDataException(fieldName + " contains invalid characters.");
        return text;
    }
}
