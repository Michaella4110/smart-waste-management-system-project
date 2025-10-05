package com.smartwaste.management.model;

import java.util.ArrayList;
import java.util.List;

public class Truck {
    private String id;
    private double capacity;
    private List<Bin> assignedBins = new ArrayList<>(); // ✅ Added list of assigned bins

    public Truck(String id, double capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    // Getters and setters
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public double getCapacity() {
        return capacity;
    }
    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    // ✅ Get all bins assigned to this truck
    public List<Bin> getAssignedBins() {
        return assignedBins;
    }

    // ✅ Assign a bin to the truck
    public void assignBin(Bin bin) {
        if (bin != null && !assignedBins.contains(bin)) {
            assignedBins.add(bin);
        }
    }

    // ✅ Calculate total load of assigned bins
    public double getTotalLoad() {
        return assignedBins.stream()
                .mapToDouble(Bin::getLoad)
                .sum();
    }

    @Override
    public String toString() {
        return "Truck{id='" + id + "', capacity=" + capacity +
                ", assignedBins=" + assignedBins.size() + "}";
    }
}
