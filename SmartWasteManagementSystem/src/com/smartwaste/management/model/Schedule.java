package com.smartwaste.management.model;

public class Schedule {
    private String binId;
    private String collectorUsername;
    private String truckId;
    private String scheduleDate; // stored as YYYY-MM-DD
    private boolean collected;

    public Schedule(String binId, String collectorUsername, String truckId, String scheduleDate, boolean collected) {
        this.binId = binId;
        this.collectorUsername = collectorUsername;
        this.truckId = truckId;
        this.scheduleDate = scheduleDate;
        this.collected = collected;
    }

    // Getters and setters
    public String getBinId() {
        return binId;
    }
    public void setBinId(String binId) {
        this.binId = binId;
    }

    public String getCollectorUsername() {
        return collectorUsername;
    }
    public void setCollectorUsername(String collectorUsername) {
        this.collectorUsername = collectorUsername;
    }

    public String getTruckId() {
        return truckId;
    }
    public void setTruckId(String truckId) {
        this.truckId = truckId;
    }

    public String getScheduleDate() {
        return scheduleDate;
    }
    public void setScheduleDate(String scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public boolean isCollected() {
        return collected;
    }
    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    @Override
    public String toString() {
        return "Schedule{binId='" + binId + "', collector='" + collectorUsername +
                "', truck='" + truckId + "', date='" + scheduleDate +
                "', collected=" + collected + "}";
    }
}
