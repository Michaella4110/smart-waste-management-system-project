package com.smartwaste.management.model;

public class Collector extends User {
    public Collector(String username, String password) {
        super(username, password);
    }

    @Override
    public String toString() {
        return "Collector: " + getUsername();
    }
}
