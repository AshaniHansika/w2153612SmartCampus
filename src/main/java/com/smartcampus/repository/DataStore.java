package com.smartcampus.repository;

import java.util.HashMap;
import java.util.Map;

/**
 * A simple in-memory data store using the Singleton pattern.
 * This simulates a database for the Smart Campus application.
 */
public class DataStore {
    private static DataStore instance = null;

    // We will use Object for now until we create the POJOs (Room, Sensor, SensorReading) in the upcoming days.
    private final Map<String, Object> rooms;
    private final Map<String, Object> sensors;
    private final Map<String, Object> readings;

    private DataStore() {
        rooms = new HashMap<>();
        sensors = new HashMap<>();
        readings = new HashMap<>();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public Map<String, Object> getRooms() { return rooms; }
    public Map<String, Object> getSensors() { return sensors; }
    public Map<String, Object> getReadings() { return readings; }
}
