package com.smartwaste.management.model;

import com.smartwaste.management.exception.InvalidDataException;

public class Waste {
    private WasteType type;
    private double weight;

    public Waste(WasteType type, double weight) {
        if (type == null) throw new InvalidDataException("Waste type cannot be null.");
        if (weight <= 0) throw new InvalidDataException("Waste weight must be positive.");

        this.type = type;
        this.weight = weight;
    }

    public WasteType getType() { return type; }
    public void setType(WasteType type) {
        if (type == null) throw new InvalidDataException("Waste type cannot be null.");
        this.type = type;
    }

    public double getWeight() { return weight; }
    public void setWeight(double weight) {
        if (weight <= 0) throw new InvalidDataException("Waste weight must be positive.");
        this.weight = weight;
    }

    @Override
    public String toString() {
        return "Waste{type=" + type + ", weight=" + weight + "}";
    }
}
