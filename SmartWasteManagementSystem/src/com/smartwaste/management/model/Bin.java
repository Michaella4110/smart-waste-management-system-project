package com.smartwaste.management.model;

import com.smartwaste.management.exception.InvalidDataException;

public class Bin {
    private String id;
    private String location;
    private WasteType type;
    private double capacity;
    private double load; // ✅ current waste load in kg or liters

    private static final int MAX_ID_LENGTH = 20;
    private static final int MAX_LOCATION_LENGTH = 50;

    public Bin(String id, String location, WasteType type, double capacity) {
        this.id = validateText(id, "Bin ID", MAX_ID_LENGTH);
        this.location = validateText(location, "Location", MAX_LOCATION_LENGTH);

        if (capacity <= 0) throw new InvalidDataException("Bin capacity must be positive.");
        this.capacity = capacity;

        if (type == null) throw new InvalidDataException("Waste type cannot be null.");
        this.type = type;

        this.load = 0; // default: empty bin
    }

    // Getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = validateText(id, "Bin ID", MAX_ID_LENGTH); }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = validateText(location, "Location", MAX_LOCATION_LENGTH); }

    public WasteType getType() { return type; }
    public void setType(WasteType type) {
        if (type == null) throw new InvalidDataException("Waste type cannot be null.");
        this.type = type;
    }

    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) {
        if (capacity <= 0) throw new InvalidDataException("Bin capacity must be positive.");
        this.capacity = capacity;
    }

    // ✅ Waste load methods
    public double getLoad() { return load; }

    public void setLoad(double load) {
        if (load < 0) throw new InvalidDataException("Bin load cannot be negative.");
        if (load > capacity) throw new InvalidDataException("Bin load cannot exceed capacity.");
        this.load = load;
    }

    // ✅ Percentage fill
    public double getFillPercentage() {
        return (load / capacity) * 100;
    }

    @Override
    public String toString() {
        return "Bin{id='" + id + "', location='" + location + "', type=" + type +
                ", capacity=" + capacity + ", load=" + load + "}";
    }

    // Utility: validate text fields
    private String validateText(String text, String fieldName, int maxLength) {
        if (text == null) throw new InvalidDataException(fieldName + " cannot be null.");
        text = text.trim();
        if (text.isEmpty()) throw new InvalidDataException(fieldName + " cannot be empty.");
        if (text.length() > maxLength) throw new InvalidDataException(fieldName + " too long, max " + maxLength + " chars.");
        if (!text.matches("[\\p{Print}]+")) throw new InvalidDataException(fieldName + " contains invalid characters.");
        return text;
    }
}
