package com.smartwaste.management.service;

public interface Assignable {
    void assignBin(String binId, String collectorUsername, String truckId, String date);
}
