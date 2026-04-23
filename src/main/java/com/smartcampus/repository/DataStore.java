package com.smartcampus.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

/**
 * A simple in-memory data store using the Singleton pattern.
 * This simulates a database for the Smart Campus application.
 */
public class DataStore {
    private static DataStore instance = null;

    private final Map<String, Room> rooms;
    private final Map<String, Sensor> sensors;
    private final Map<String, List<SensorReading>> readings;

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

    public Map<String, Room> getRooms() { return rooms; }
    public Map<String, Sensor> getSensors() { return sensors; }
    public Map<String, List<SensorReading>> getReadings() { return readings; }
}
